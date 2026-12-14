package arcaneresearch.api.aspects;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.Nullable;

/**
 * Central registry of all aspects.
 *
 * <p>The registry owns the aspect table: aspects register themselves from
 * their constructor, and every lookup (by tag, primal/compound lists, or
 * combination result) goes through this class. The table is append-only
 * during mod initialization; reads afterwards are lock-free.</p>
 */
public final class AspectRegistry {

    private static final Map<String, Aspect> BY_TAG = new LinkedHashMap<>();
    private static final Map<AspectPair, Aspect> COMBINATIONS = new HashMap<>();

    private static volatile List<Aspect> primals = List.of();
    private static volatile List<Aspect> compounds = List.of();

    private AspectRegistry() {
    }

    /**
     * Registers an aspect. Called from the {@link Aspect} constructor.
     *
     * @param aspect aspect to register
     * @throws IllegalArgumentException when the tag is empty or already used
     */
    public static synchronized void register(Aspect aspect) {
        Objects.requireNonNull(aspect, "aspect");
        String tag = aspect.getTag();
        if (tag == null || tag.isEmpty()) {
            throw new IllegalArgumentException("Aspect tag must not be empty");
        }
        Aspect previous = BY_TAG.putIfAbsent(tag, aspect);
        if (previous != null) {
            throw new IllegalArgumentException(tag + " already registered!");
        }
        Aspect[] components = aspect.getComponents();
        if (components != null && components.length >= 2 && components[0] != null && components[1] != null) {
            COMBINATIONS.put(AspectPair.of(components[0], components[1]), aspect);
        }
        rebuildViews();
    }

    private static void rebuildViews() {
        // TODO: rebuild incrementally or lazily; register() currently
        // recomputes both lists for every aspect (O(n^2) at init).
        List<Aspect> primalList = new ArrayList<>();
        List<Aspect> compoundList = new ArrayList<>();
        for (Aspect aspect : BY_TAG.values()) {
            if (aspect.isPrimal()) {
                primalList.add(aspect);
            } else {
                compoundList.add(aspect);
            }
        }
        primals = List.copyOf(primalList);
        compounds = List.copyOf(compoundList);
    }

    /**
     * Looks an aspect up by its tag.
     *
     * @param tag aspect tag, may be null
     * @return the aspect, or null when unknown
     */
    @Nullable
    public static Aspect byTag(@Nullable String tag) {
        return tag == null ? null : BY_TAG.get(tag);
    }

    /** @return read-only view of all aspects in registration order */
    public static Map<String, Aspect> view() {
        // TODO: keep this live view only for Aspect.aspects compatibility;
        // external callers should get a snapshot instead.
        return Collections.unmodifiableMap(BY_TAG);
    }

    /** @return all registered aspects in registration order */
    public static Collection<Aspect> all() {
        return view().values();
    }

    /** @return immutable snapshot of the primal aspects */
    public static List<Aspect> primals() {
        return primals;
    }

    /** @return immutable snapshot of the compound aspects */
    public static List<Aspect> compounds() {
        return compounds;
    }

    /**
     * Returns the aspect produced by combining two aspects, independent of
     * argument order.
     *
     * @param first first component, may be null
     * @param second second component, may be null
     * @return the combination, or null when the pair is unknown
     */
    @Nullable
    public static Aspect combination(@Nullable Aspect first, @Nullable Aspect second) {
        if (first == null || second == null) {
            return null;
        }
        return COMBINATIONS.get(AspectPair.of(first, second));
    }

    /**
     * Order-independent pair key. Components are ordered by tag so callers
     * do not have to care about argument order.
     */
    private record AspectPair(Aspect first, Aspect second) {
        static AspectPair of(Aspect a, Aspect b) {
            return a.getTag().compareTo(b.getTag()) <= 0
                    ? new AspectPair(a, b)
                    : new AspectPair(b, a);
        }
    }
}
