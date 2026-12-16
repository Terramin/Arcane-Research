package arcaneresearch.api.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import arcaneresearch.api.ArcaneresearchInvHelper;

import javax.annotation.Nullable;







public class IngredientNBTTC {
    private final ItemStack stack;

    public IngredientNBTTC(ItemStack stack) {
        this.stack = stack.copy();
    }


    public Ingredient toVanilla() {
        return DataComponentIngredient.of(false, stack);
    }

    public boolean apply(@Nullable ItemStack input) {
        return test(input);
    }

    public boolean test(@Nullable ItemStack input) {
        if (input == null) {
            return false;
        }
        return stack.getItem() == input.getItem()
                && stack.getDamageValue() == input.getDamageValue()
                && ArcaneresearchInvHelper.areItemStackTagsEqualRelaxed(stack, input);
    }

    public boolean isSimple() {
        return false;
    }
}
