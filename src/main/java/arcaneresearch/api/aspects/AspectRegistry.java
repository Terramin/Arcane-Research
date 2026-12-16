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









public final class AspectRegistry {

    private static final Map<String, Aspect> BY_TAG = new LinkedHashMap<>();
    private static final Map<AspectPair, Aspect> COMBINATIONS = new HashMap<>();

    private static volatile List<Aspect> primals = List.of();
    private static volatile List<Aspect> compounds = List.of();

    private AspectRegistry() {
    }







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







    @Nullable
    public static Aspect byTag(@Nullable String tag) {
        return tag == null ? null : BY_TAG.get(tag);
    }

     
    public static Map<String, Aspect> view() {


        return Collections.unmodifiableMap(BY_TAG);
    }

     
    public static Collection<Aspect> all() {
        return view().values();
    }

     
    public static List<Aspect> primals() {
        return primals;
    }

     
    public static List<Aspect> compounds() {
        return compounds;
    }









    @Nullable
    public static Aspect combination(@Nullable Aspect first, @Nullable Aspect second) {
        if (first == null || second == null) {
            return null;
        }
        return COMBINATIONS.get(AspectPair.of(first, second));
    }





    private record AspectPair(Aspect first, Aspect second) {
        static AspectPair of(Aspect a, Aspect b) {
            return a.getTag().compareTo(b.getTag()) <= 0
                    ? new AspectPair(a, b)
                    : new AspectPair(b, a);
        }
    }
}
