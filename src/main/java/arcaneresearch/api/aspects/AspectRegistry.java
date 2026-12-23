package arcaneresearch.api.aspects;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.annotation.Nullable;

/**
 * Central registry of all aspects.
 *
 * <p>The registry owns the aspect table: aspects register themselves from
 * their constructor, and every lookup (by tag, primal/compound lists, or
 * combination result) goes through this class. Mutation is rare (mod
 * initialization only), so writes are synchronized and readers see one
 * immutable {@link Snapshot} published through a volatile field: a reader can
 * never observe a half-updated table, and no live mutable map escapes.</p>
 */
public final class AspectRegistry {

    private static final Object LOCK = new Object();
    /** Mutable writer state, guarded by {@link #LOCK}; never exposed. */
    private static final Map<String, Aspect> BY_TAG = new LinkedHashMap<>();
    private static final Map<AspectPair, Aspect> COMBINATIONS = new HashMap<>();

    private static volatile Snapshot snapshot = Snapshot.EMPTY;

    private AspectRegistry() {
    }

    /**
     * One immutable consistent view of the whole registry. The generation
     * increments on every registration, so caches can invalidate on it.
     */
    private record Snapshot(long generation,
                            Map<String, Aspect> byTag,
                            Map<AspectPair, Aspect> combinations,
                            List<Aspect> primals,
                            List<Aspect> compounds) {
        static final Snapshot EMPTY = new Snapshot(0L, Map.of(), Map.of(), List.of(), List.of());
    }

    /**
     * Registers an aspect. Called from the {@link Aspect} constructor.
     *
     * @param aspect aspect to register
     * @throws IllegalArgumentException when the tag is empty or already used
     */
    public static void register(Aspect aspect) {
        Objects.requireNonNull(aspect, "aspect");
        String tag = aspect.getTag();
        if (tag == null || tag.isEmpty()) {
            throw new IllegalArgumentException("Aspect tag must not be empty");
        }
        synchronized (LOCK) {
            Snapshot current = snapshot;
            if (current.byTag().containsKey(tag)) {
                throw new IllegalArgumentException(tag + " already registered!");
            }
            Map<String, Aspect> byTag = new LinkedHashMap<>(current.byTag());
            byTag.put(tag, aspect);
            Map<AspectPair, Aspect> combinations = new HashMap<>(current.combinations());
            Aspect[] components = aspect.getComponents();
            if (components != null && components.length >= 2
                    && components[0] != null && components[1] != null) {
                combinations.put(AspectPair.of(components[0], components[1]), aspect);
            }
            List<Aspect> primalList = new ArrayList<>();
            List<Aspect> compoundList = new ArrayList<>();
            for (Aspect registered : byTag.values()) {
                if (registered.isPrimal()) {
                    primalList.add(registered);
                } else {
                    compoundList.add(registered);
                }
            }
            snapshot = new Snapshot(current.generation() + 1,
                    Collections.unmodifiableMap(byTag),
                    Collections.unmodifiableMap(combinations),
                    List.copyOf(primalList),
                    List.copyOf(compoundList));
        }
    }

    /** Monotonic registry generation, bumped by every registration. */
    public static long generation() {
        return snapshot.generation();
    }

    /**
     * Looks an aspect up by its tag.
     *
     * @param tag aspect tag, may be null
     * @return the aspect, or null when unknown
     */
    @Nullable
    public static Aspect byTag(@Nullable String tag) {
        return tag == null ? null : snapshot.byTag().get(tag);
    }

    /** @return immutable snapshot of all aspects in registration order */
    public static Map<String, Aspect> view() {
        return snapshot.byTag();
    }

    /**
     * Read-only dynamic view kept only for the legacy {@code Aspect.aspects}
     * field: it always reflects the newest snapshot but exposes no mutable
     * registry state.
     */
    public static Map<String, Aspect> liveView() {
        return new AbstractMap<>() {
            @Override
            public Set<Entry<String, Aspect>> entrySet() {
                return snapshot.byTag().entrySet();
            }

            @Override
            public Aspect get(Object key) {
                return snapshot.byTag().get(key);
            }

            @Override
            public boolean containsKey(Object key) {
                return snapshot.byTag().containsKey(key);
            }

            @Override
            public int size() {
                return snapshot.byTag().size();
            }

            @Override
            public Set<String> keySet() {
                return snapshot.byTag().keySet();
            }

            @Override
            public Collection<Aspect> values() {
                return snapshot.byTag().values();
            }
        };
    }

    /** @return all registered aspects in registration order */
    public static Collection<Aspect> all() {
        return snapshot.byTag().values();
    }

    /** @return immutable snapshot of the primal aspects */
    public static List<Aspect> primals() {
        return snapshot.primals();
    }

    /** @return immutable snapshot of the compound aspects */
    public static List<Aspect> compounds() {
        return snapshot.compounds();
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
        return snapshot.combinations().get(AspectPair.of(first, second));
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
