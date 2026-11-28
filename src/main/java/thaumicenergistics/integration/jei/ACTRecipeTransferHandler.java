package thaumicenergistics.integration.jei;

import java.util.Optional;

import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;

import thaumicenergistics.container.crafting.ContainerArcaneTerminal;

/** EN: Transfers a JEI crafting recipe into the arcane terminal's matrix. RU: Переносит рецепт JEI в матрицу терминала. */
public final class ACTRecipeTransferHandler
        implements IRecipeTransferHandler<ContainerArcaneTerminal, CraftingRecipe> {
    private static final RecipeType<CraftingRecipe> TYPE = new RecipeType<>(
            ResourceLocation.fromNamespaceAndPath("minecraft", "crafting"), CraftingRecipe.class);

    public static RecipeType<CraftingRecipe> recipeType() {
        return TYPE;
    }

    @Override
    public Class<? extends ContainerArcaneTerminal> getContainerClass() {
        return ContainerArcaneTerminal.class;
    }

    @Override
    public Optional<MenuType<ContainerArcaneTerminal>> getMenuType() {
        return Optional.empty();
    }

    @Override
    public RecipeType<CraftingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public IRecipeTransferError transferRecipe(ContainerArcaneTerminal container, CraftingRecipe recipe,
            IRecipeSlotsView recipeSlots, Player player, boolean maxTransfer, boolean doTransfer) {
        if (!doTransfer) {
            return null;
        }
        Inventory inventory = player.getInventory();
        java.util.List<Ingredient> ingredients = recipe.getIngredients();
        for (int slot = 0; slot < 9 && slot < ingredients.size(); slot++) {
            Ingredient ingredient = ingredients.get(slot);
            ItemStack match = findMatch(ingredient, inventory);
            if (match != null) {
                ItemStack taken = match.copy();
                taken.setCount(1);
                match.shrink(1);
                container.getMatrix().setItem(slot, taken);
            }
        }
        container.slotsChanged(container.getMatrix());
        return null;
    }

    private static ItemStack findMatch(Ingredient ingredient, Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && ingredient.test(stack)) {
                return stack;
            }
        }
        return null;
    }
}
