package thaumicenergistics.integration.jei;

// EN: TODO(JEI-02): STUB. Old handler serialized JEI ingredients into NBT and sent PacketJEIRecipe.
// RU: TODO(JEI-02): ЗАГЛУШКА. Старый обработчик сериализовал ингредиенты в NBT и слал PacketJEIRecipe.
// EN: TODO(JEI-02B): depends on TCCraftingManager (arcane workbench recipes) which is not ported yet.
// RU: TODO(JEI-02B): зависит от TCCraftingManager (рецепты арканого верстака), который ещё не перенесён.

import java.util.Optional;

import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.CraftingRecipe;

import thaumicenergistics.container.part.EssentiaTerminalMenu;

public final class ACTRecipeTransferHandler implements IRecipeTransferHandler<EssentiaTerminalMenu, CraftingRecipe> {
    private static final RecipeType<CraftingRecipe> TYPE = new RecipeType<>(
            ResourceLocation.fromNamespaceAndPath("minecraft", "crafting"), CraftingRecipe.class);

    @Override
    public Class<? extends EssentiaTerminalMenu> getContainerClass() {
        return EssentiaTerminalMenu.class;
    }

    @Override
    public Optional<MenuType<EssentiaTerminalMenu>> getMenuType() {
        return Optional.empty();
    }

    @Override
    public RecipeType<CraftingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public IRecipeTransferError transferRecipe(EssentiaTerminalMenu container, CraftingRecipe recipe,
            IRecipeSlotsView recipeSlots, Player player, boolean maxTransfer, boolean doTransfer) {
        // EN: TODO(JEI-02C): send PacketJEIRecipe with the ingredient matrix.
        // RU: TODO(JEI-02C): отправлять PacketJEIRecipe с матрицей ингредиентов.
        return null;
    }
}
