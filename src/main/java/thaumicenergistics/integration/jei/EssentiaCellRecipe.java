package thaumicenergistics.integration.jei;

import java.util.List;

import net.minecraft.world.item.ItemStack;

/** EN: JEI-only representation of an essentia cell assembly recipe. RU: Представление рецепта ячейки для JEI. */
public record EssentiaCellRecipe(List<ItemStack> inputs, ItemStack result) {
}
