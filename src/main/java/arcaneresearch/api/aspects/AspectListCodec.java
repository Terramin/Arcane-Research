package arcaneresearch.api.aspects;

import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;








public final class AspectListCodec {

    public static final String DEFAULT_LABEL = "Aspects";

    private static final String KEY = "key";
    private static final String AMOUNT = "amount";

    private AspectListCodec() {
    }







    public static void write(AspectList list, CompoundTag tag) {
        write(list, tag, DEFAULT_LABEL);
    }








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







    public static AspectList read(CompoundTag tag) {
        return read(tag, DEFAULT_LABEL);
    }








    public static AspectList read(@Nullable CompoundTag tag, String label) {
        AspectList result = new AspectList();
        if (tag == null) {
            return result;
        }
        ListTag entries = tag.getListOrEmpty(label);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompoundOrEmpty(i);
            if (!entry.contains(KEY) || !entry.contains(AMOUNT)) {
                continue;
            }
            Aspect aspect = Aspect.getAspect(entry.getStringOr(KEY, ""));
            if (aspect != null) {
                result.add(aspect, entry.getIntOr(AMOUNT, 0));
            }
        }
        return result;
    }
}
