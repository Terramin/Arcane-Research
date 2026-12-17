package arcaneresearch.common.menu.slot;

import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.crafting.IArcaneWorkbench;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.common.menu.ArcaneWorkbenchMenu;
import arcaneresearch.common.tiles.crafting.TileArcaneWorkbench;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;

public class ArcaneWorkbenchResultSlot extends Slot {

    private final CraftingContainer craftMatrix;
    private final Player player;
    private final TileArcaneWorkbench tile;
    private int amountCrafted;

    public ArcaneWorkbenchResultSlot(TileArcaneWorkbench tile, Player player,
                                     CraftingContainer craftMatrix, Container resultContainer,
                                     int slot, int x, int y) {
        super(resultContainer, slot, x, y, Slot.Section.CONTAINER);
        this.tile = tile;
        this.player = player;
        this.craftMatrix = craftMatrix;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public @NotNull ItemStack remove(int amount) {
        if (amount <= 0) return ItemStack.EMPTY;
        if (hasItem()) {
            amountCrafted += Math.min(amount, getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override
    protected void onQuickCraft(@NotNull ItemStack stack, int amount) {
        if (amount > 0) amountCrafted += amount;
        checkTakeAchievements(stack);
    }

    @Override
    protected void onSwapCraft(int numItems) {
        if (numItems > 0) amountCrafted += numItems;
    }

    @Override
    protected void checkTakeAchievements(@NotNull ItemStack stack) {
        if (amountCrafted > 0) {
            Level level = player.level();
            stack.onCraftedBy(player, amountCrafted);
            EventHooks.firePlayerCraftingEvent(player, stack, craftMatrix);
        }

        Container container = this.container;
        if (container instanceof net.minecraft.world.inventory.RecipeCraftingHolder recipeHolder) {
            var recipe = recipeHolder.getRecipeUsed();
            if (recipe != null && !recipe.value().isSpecial()) {
                player.awardRecipes(Collections.singleton(recipe));
                recipeHolder.setRecipeUsed(null);
            }
        }
        amountCrafted = 0;
    }

    @Override
    public void onTake(@NotNull Player thePlayer, @NotNull ItemStack stack) {
        checkTakeAchievements(stack);

        IArcaneRecipe arcaneRecipe = ArcaneresearchCraftingManager.findMatchingArcaneRecipe(craftMatrix, thePlayer);
        final int matrixSize = craftMatrix.getContainerSize();

        NonNullList<ItemStack> remainingItems;
        CommonHooks.setCraftingPlayer(thePlayer);
        try {
            if (arcaneRecipe != null && craftMatrix instanceof IArcaneWorkbench workbench) {
                remainingItems = net.minecraft.world.item.crafting.CraftingRecipe.defaultCraftingReminder(
                        net.minecraft.world.item.crafting.CraftingInput.of(3, 3,
                                java.util.stream.IntStream.range(0, 9)
                                        .mapToObj(workbench::getItem).toList()));
                int visCost = ArcaneWorkbenchMenu.getDiscountedVisCost(arcaneRecipe, thePlayer);
                if (visCost > 0) {
                    tile.updateAura();
                    tile.spendAura(visCost);
                }
                AspectList crystals = arcaneRecipe.getCrystals();
                if (crystals != null && crystals.size() > 0) {
                    consumeCrystals(crystals);
                }
            } else if (arcaneRecipe != null) {
                remainingItems = NonNullList.withSize(matrixSize, ItemStack.EMPTY);
            } else {
                Level level = thePlayer.level();
                if (level.isClientSide() || level.getServer() == null) {
                    remainingItems = NonNullList.withSize(matrixSize, ItemStack.EMPTY);
                } else {
                    var gridCopy = ArcaneWorkbenchMenu.gridOnlyCopy(thePlayer.containerMenu, craftMatrix);
                    var recipeOpt = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, gridCopy.asCraftInput(), level);
                    if (recipeOpt.isPresent()) {
                        CraftingRecipe vanillaRecipe = recipeOpt.get().value();
                        remainingItems = vanillaRecipe.getRemainingItems(gridCopy.asCraftInput());
                    } else {
                        remainingItems = NonNullList.withSize(matrixSize, ItemStack.EMPTY);
                    }
                }
            }
        } finally {
            CommonHooks.setCraftingPlayer(null);
        }

        if (remainingItems == null) {
            remainingItems = NonNullList.withSize(matrixSize, ItemStack.EMPTY);
        }

        final int limit = Math.min(9, Math.min(craftMatrix.getContainerSize(), remainingItems.size()));
        for (int i = 0; i < limit; i++) {
            ItemStack slotStack = craftMatrix.getItem(i);
            if (slotStack == null) slotStack = ItemStack.EMPTY;

            ItemStack remaining = remainingItems.get(i);
            if (remaining == null) remaining = ItemStack.EMPTY;

            if (!slotStack.isEmpty()) {
                craftMatrix.removeItem(i, 1);
                slotStack = craftMatrix.getItem(i);
                if (slotStack == null) slotStack = ItemStack.EMPTY;
            }

            if (remaining.isEmpty()) continue;

            if (slotStack.isEmpty()) {
                craftMatrix.setItem(i, remaining);
            } else if (ItemStack.isSameItemSameComponents(slotStack, remaining)) {
                remaining.grow(slotStack.getCount());
                craftMatrix.setItem(i, remaining);
            } else {
                PlayerItemHelper.give(player, remaining);
            }
        }
    }

    private void consumeCrystals(AspectList crystals) {
        for (Aspect aspect : crystals.getAspects()) {
            if (aspect == null) continue;
            int required = crystals.getAmount(aspect);
            if (required <= 0) continue;

            ItemStack targetCrystal = ArcaneresearchApiHelper.makeCrystal(aspect, required);
            if (targetCrystal == null || targetCrystal.isEmpty()) continue;

            for (int slot = 9; slot < 15; slot++) {
                ItemStack slotStack = craftMatrix.getItem(slot);
                if (slotStack == null || slotStack.isEmpty()) continue;
                if (!ItemStack.isSameItemSameComponents(targetCrystal, slotStack)) continue;

                int toRemove = Math.min(required, slotStack.getCount());
                craftMatrix.removeItem(slot, toRemove);
                required -= toRemove;
                if (required <= 0) break;
            }
        }
    }
}