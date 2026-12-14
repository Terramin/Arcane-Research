package arcaneresearch.api.aspects;

import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * NBT serialization for {@link AspectList}.
 *
 * <p>The on-disk layout is the legacy one and stays stable:
 * {@code <label>: [{key: "aer", amount: 5}, ...]}. Aspects that are no longer
 * registered are skipped when reading.</p>
 */
public final class AspectListCodec {

    public static final String DEFAULT_LABEL = "Aspects";

    private static final String KEY = "key";
    private static final String AMOUNT = "amount";

    private AspectListCodec() {
    }

    /**
     * Writes the list under the default label.
     *
     * @param list list to write
     * @param tag target tag
     */
    public static void write(AspectList list, CompoundTag tag) {
        write(list, tag, DEFAULT_LABEL);
    }

    /**
     * Writes the list under a custom label.
     *
     * @param list list to write
     * @param tag target tag
     * @param label list label
     */
    public static void write(AspectList list, CompoundTag tag, String label) {
        ListTag entries = new ListTag();
        for (Map.Entry<Aspect, Integer> entry : list.asMap().entrySet()) {
            Aspect aspect = entry.getKey();
            if (aspect != null) {
                CompoundTag entryTag = new CompoundTag();
                entryTag.putString(KEY, aspect.getTag());
                entryTag.putInt(AMOUNT, entry.getValue());
                entries.add(entryTag);
            }
        }
        tag.put(label, entries);
    }

    /**
     * Reads a list from the default label.
     *
     * @param tag source tag
     * @return a new list, never null
     */
    public static AspectList read(CompoundTag tag) {
        return read(tag, DEFAULT_LABEL);
    }

    /**
     * Reads a list from a custom label. Unknown aspects are skipped.
     *
     * @param tag source tag
     * @param label list label
     * @return a new list, never null
     */
    public static AspectList read(@Nullable CompoundTag tag, String label) {
        AspectList result = new AspectList();
        if (tag == null) {
            return result;
        }
        ListTag entries = tag.getList(label, Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (!entry.contains(KEY) || !entry.contains(AMOUNT)) {
                continue;
            }
            Aspect aspect = Aspect.getAspect(entry.getString(KEY));
            if (aspect != null) {
                result.add(aspect, entry.getInt(AMOUNT));
            }
        }
        return result;
    }
}
