package arcaneresearch.compat.jei.arcane;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import arcaneresearch.testutil.TestGame;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("JEI arcane grid: slots map through slotsToIngredientIndex")
class ArcaneJeiLayoutTest {

    @BeforeAll
    static void bootstrapGame() {
        TestGame.ensureBootstrapped();
    }

    private static Ingredient stone() {
        return Ingredient.of(Items.STONE);
    }

    private static Ingredient dirt() {
        return Ingredient.of(Items.DIRT);
    }

    private static Ingredient apple() {
        return Ingredient.of(Items.APPLE);
    }

    private static Ingredient cobble() {
        return Ingredient.of(Items.COBBLESTONE);
    }

    private static Ingredient oak() {
        return Ingredient.of(Items.OAK_PLANKS);
    }

    @Test
    @DisplayName("gaps do not shift the ingredients after them")
    void shapedRecipeWithGaps() {
        Ingredient a = stone();
        Ingredient b = dirt();
        Ingredient c = apple();
        Ingredient d = cobble();
        Ingredient e = oak();
        PlacementInfo placement = PlacementInfo.createFromOptionals(List.of(
                Optional.of(a), Optional.empty(), Optional.of(b),
                Optional.empty(), Optional.of(c), Optional.empty(),
                Optional.of(d), Optional.empty(), Optional.of(e)));

        Ingredient[] grid = ArcaneJeiLayout.grid(placement, null, 3, 3);

        assertSame(a, grid[0]);
        assertNull(grid[1]);
        assertSame(b, grid[2], "B is the second present ingredient but sits in slot 2");
        assertNull(grid[3]);
        assertSame(c, grid[4]);
        assertNull(grid[5]);
        assertSame(d, grid[6]);
        assertNull(grid[7]);
        assertSame(e, grid[8]);
    }

    @Test
    @DisplayName("a 2x2 recipe is placed by its own slot width")
    void twoByTwoRecipe() {
        Ingredient a = stone();
        Ingredient b = dirt();
        Ingredient c = apple();
        PlacementInfo placement = PlacementInfo.createFromOptionals(List.of(
                Optional.of(a), Optional.empty(),
                Optional.of(b), Optional.of(c)));

        Ingredient[] grid = ArcaneJeiLayout.grid(placement, null, 2, 2);

        assertSame(a, grid[0]);
        assertNull(grid[1]);
        assertSame(b, grid[3]);
        assertSame(c, grid[4]);
    }

    @Test
    @DisplayName("a 1x3 recipe is centred in the middle column")
    void oneByThreeRecipeIsCentred() {
        Ingredient a = stone();
        Ingredient b = dirt();
        PlacementInfo placement = PlacementInfo.createFromOptionals(List.of(
                Optional.of(a), Optional.empty(), Optional.of(b)));

        Ingredient[] grid = ArcaneJeiLayout.grid(placement, null, 1, 3);

        assertSame(a, grid[1]);
        assertSame(b, grid[7]);
        assertNull(grid[0]);
        assertNull(grid[2]);
    }

    @Test
    @DisplayName("wand recipes without placement info use their per-slot ingredient list")
    void wandFallbackUsesPerSlotList() {
        List<Ingredient> fallback = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            fallback.add(arcaneresearch.common.lib.crafting.JsonRecipeCodec.EMPTY);
        }
        Ingredient cap = stone();
        Ingredient rod = dirt();
        fallback.set(2, cap);
        fallback.set(6, cap);
        fallback.set(4, rod);

        Ingredient[] grid = ArcaneJeiLayout.grid(PlacementInfo.NOT_PLACEABLE, fallback, 3, 3);

        assertSame(cap, grid[2]);
        assertSame(rod, grid[4]);
        assertSame(cap, grid[6]);
        for (int i = 0; i < grid.length; i++) {
            if (i != 2 && i != 4 && i != 6) {
                assertNull(grid[i], "cell " + i + " must stay empty");
            }
        }
    }

    @Test
    @DisplayName("placement info wins over the fallback list")
    void placementWinsOverFallback() {
        Ingredient placed = stone();
        Ingredient fallback = dirt();
        PlacementInfo placement = PlacementInfo.createFromOptionals(
                List.of(Optional.of(placed)));

        Ingredient[] grid = ArcaneJeiLayout.grid(placement,
                List.of(fallback, fallback, fallback), 3, 3);

        assertSame(placed, grid[0]);
        assertNull(grid[1]);
    }

    @Test
    @DisplayName("empty fallback ingredients never produce a slot")
    void emptyIngredientIsSkipped() {
        List<Ingredient> fallback = new ArrayList<>();
        fallback.add(arcaneresearch.common.lib.crafting.JsonRecipeCodec.EMPTY);
        fallback.add(stone());

        Ingredient[] grid = ArcaneJeiLayout.grid(PlacementInfo.NOT_PLACEABLE, fallback, 3, 1);

        assertNull(grid[3]);
        assertSame(fallback.get(1), grid[4]);
    }

    @Test
    @DisplayName("nothing to show yields an empty grid")
    void emptyInputs() {
        Ingredient[] grid = ArcaneJeiLayout.grid(PlacementInfo.NOT_PLACEABLE, null, 3, 3);
        assertEquals(9, grid.length);
        for (Ingredient ingredient : grid) {
            assertNull(ingredient);
        }
    }
}

