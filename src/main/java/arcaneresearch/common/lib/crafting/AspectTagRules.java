package arcaneresearch.common.lib.crafting;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

 
public final class AspectTagRules {

     
    public static final String STORED_ENCHANTMENTS = "StoredEnchantments";

    private AspectTagRules() {
    }









    public static ListTag enchantmentTag(boolean book, CompoundTag stackTag, ListTag normal) {
        if (!book) {
            return normal == null ? new ListTag() : normal;
        }
        return stackTag == null ? new ListTag() : stackTag.getListOrEmpty(STORED_ENCHANTMENTS);
    }










    public static AspectList containerAspects(AspectList base, AspectList contained, boolean ignoreContained) {
        if (ignoreContained || contained == null || contained.size() == 0) {
            return base == null ? new AspectList() : base.copy();
        }
        return contained.copy();
    }









    public static AspectList cap(AspectList source, int maxAmount) {
        if (source == null) {
            return new AspectList();
        }
        AspectList result = new AspectList();
        for (Aspect aspect : source.getAspects()) {
            if (aspect != null) {
                result.add(aspect, Math.min(maxAmount, source.getAmount(aspect)));
            }
        }
        return result;
    }
}
