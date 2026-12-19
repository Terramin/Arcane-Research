package arcaneresearch.api.aspects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;











public final class AspectLookupRules {

     
    public static final String DAMAGE = "Damage";

    private AspectLookupRules() {
    }







    public static CompoundTag canonical(@Nullable CompoundTag tag) {
        if (tag == null) {
            return new CompoundTag();
        }
        CompoundTag result = new CompoundTag();
        List<String> keys = new ArrayList<>(tag.keySet());
        Collections.sort(keys);
        for (String key : keys) {
            result.put(key, canonicalValue(tag.get(key)));
        }
        return result;
    }

     
    private static Tag canonicalValue(Tag value) {
        if (value instanceof CompoundTag compound) {
            return canonical(compound);
        }
        if (value instanceof ListTag list) {
            ListTag result = new ListTag();
            for (Tag element : list) {
                result.add(canonicalValue(element));
            }
            return result;
        }
        return value.copy();
    }








    public static String key(Identifier itemId, @Nullable CompoundTag tag) {


        if (tag == null || tag.isEmpty()) {
            return itemId.toString();
        }
        return itemId + "#" + canonical(tag);
    }







    public static CompoundTag withoutDamage(@Nullable CompoundTag tag) {
        CompoundTag copy = canonical(tag);
        copy.remove(DAMAGE);
        return copy;
    }









    public static List<String> candidates(Identifier itemId, @Nullable CompoundTag tag) {
        List<String> result = new ArrayList<>(3);
        if (tag != null && !tag.isEmpty()) {
            // Canonicalize once: key() would canonicalize again for every
            // candidate, and this runs for every tooltip lookup.
            CompoundTag canonical = canonical(tag);
            result.add(itemId + "#" + canonical);
            if (canonical.contains(DAMAGE)) {
                CompoundTag stripped = canonical.copy();
                stripped.remove(DAMAGE);
                if (!stripped.isEmpty()) {
                    result.add(itemId + "#" + stripped);
                }
            }
        }
        result.add(itemId.toString());
        return result;
    }








    public static boolean isBare(String key) {
        return key.indexOf('#') < 0;
    }








    public static List<Map.Entry<String, AspectList>> taggedEntries(
            Map<String, AspectList> source, Identifier itemId) {
        String prefix = itemId + "#";
        List<Map.Entry<String, AspectList>> result = new ArrayList<>();
        for (Map.Entry<String, AspectList> entry : source.entrySet()) {
            if (entry.getKey().startsWith(prefix)) {
                result.add(entry);
            }
        }
        return result;
    }
}
