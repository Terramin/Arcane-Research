package arcaneresearch.compat.jei.arcane;

import java.util.List;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import org.jspecify.annotations.Nullable;

/**
 * Maps an arcane recipe onto the 3x3 JEI grid.
 *
 * <p>26.4's {@link PlacementInfo} is compressed: {@code ingredients()} only
 * contains the non-empty ingredients and {@code slotsToIngredientIndex()}
 * maps every crafting slot to its index in that list ({@code -1} for a gap).
 * Indexing the ingredient list by the raw slot therefore shifts every
 * ingredient after a gap - the 1.20.1 category iterated
 * {@code getIngredients()}, which kept one entry per slot, so it never had
 * this problem.</p>
 *
 * <p>Recipes without placement information (the dynamic wand recipes return
 * {@link PlacementInfo#NOT_PLACEABLE}) fall back to the recipe's own
 * per-slot ingredient list when one is supplied.</p>
 */
public final class ArcaneJeiLayout {

    /** JEI grid is always 3x3, whatever the recipe size. */
    public static final int GRID = 3;

    private ArcaneJeiLayout() {
    }

    /**
     * Resolves the ingredient for every cell of the 3x3 JEI grid.
     *
     * @param placement    placement info of the recipe
     * @param fallback     per-slot ingredients used when placement is empty,
     *                     may be {@code null}
     * @param recipeWidth  width of the recipe's own grid
     * @param recipeHeight height of the recipe's own grid
     * @return nine entries, {@code null} for an empty cell, indexed
     *         {@code row * 3 + column}
     */
    public static Ingredient @Nullable [] grid(PlacementInfo placement,
                                               @Nullable List<Ingredient> fallback,
                                               int recipeWidth, int recipeHeight) {
        Ingredient[] grid = new Ingredient[GRID * GRID];
        List<Ingredient> ingredients = placement.ingredients();
        it.unimi.dsi.fastutil.ints.IntList slots = placement.slotsToIngredientIndex();
        int cols = Math.min(Math.max(1, recipeWidth), GRID);
        int rows = Math.min(Math.max(1, recipeHeight), GRID);
        int colOffset = (GRID - cols) / 2;
        int rowOffset = (GRID - rows) / 2;
        // Slots are indexed by the recipe's full width, not by the clipped
        // 3-wide display, so a recipe wider than the grid still maps right.
        int slotWidth = Math.max(1, recipeWidth);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slot = col + row * slotWidth;
                Ingredient ingredient = null;
                if (!slots.isEmpty()) {
                    if (slot < slots.size()) {
                        int idx = slots.getInt(slot);
                        if (idx >= 0 && idx < ingredients.size()) {
                            ingredient = ingredients.get(idx);
                        }
                    }
                } else if (fallback != null && slot < fallback.size()) {
                    ingredient = fallback.get(slot);
                }
                if (ingredient != null && !ingredient.isEmpty()) {
                    grid[(row + rowOffset) * GRID + col + colOffset] = ingredient;
                }
            }
        }
        return grid;
    }
}
