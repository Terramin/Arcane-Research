package arcaneresearch.common.tiles.crafting;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;






public final class DeconstructionRules {

     
    public static final int BREAK_TICKS = 40;
     
    public static final int DROP_ROLL = 80;

    private DeconstructionRules() {
    }







    public static boolean hasAspects(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        AspectList tags = ArcaneresearchCraftingManager.getObjectTags(stack);
        return tags != null && tags.size() > 0;
    }










    @Nullable
    public static Aspect rollAspect(RandomSource random, @Nullable AspectList primals) {
        if (random == null || primals == null) {
            return null;
        }
        int weight = primals.visSize();
        if (weight <= 0 || random.nextInt(DROP_ROLL) >= weight) {
            return null;
        }
        Aspect[] options = primals.getAspects();
        if (options == null || options.length == 0) {
            return null;
        }
        return options[random.nextInt(options.length)];
    }
}
