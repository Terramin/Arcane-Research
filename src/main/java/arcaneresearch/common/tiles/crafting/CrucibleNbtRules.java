package arcaneresearch.common.tiles.crafting;

import net.minecraft.nbt.CompoundTag;

 
public final class CrucibleNbtRules {

     
    public static final String HEAT = "Heat";
     
    public static final String EMPTY = "Empty";

    private CrucibleNbtRules() {
    }

     
    public static short readHeat(CompoundTag tag) {
        return tag.getShortOr(HEAT, (short)0);
    }

     
    public static void writeHeat(CompoundTag tag, int heat) {
        tag.putShort(HEAT, (short) clampHeat(heat));
    }

     
    public static int clampHeat(int heat) {
        return Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, heat));
    }

     
    public static boolean hasEmptyFlag(CompoundTag tag) {
        return tag.contains(EMPTY);
    }
}
