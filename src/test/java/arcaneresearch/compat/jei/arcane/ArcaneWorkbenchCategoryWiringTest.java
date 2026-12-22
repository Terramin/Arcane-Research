package arcaneresearch.compat.jei.arcane;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("JEI arcane category wiring: placement mapping and shared result resolver")
class ArcaneWorkbenchCategoryWiringTest {

    private static final Path JAVA = Path.of(System.getProperty(
            "arcaneresearch.resources.dir", "src/main/resources")).getParent().resolve("java");

    private static String source(String relative) {
        try {
            return Files.readString(JAVA.resolve(relative), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new AssertionError("Cannot read " + relative, e);
        }
    }

    @Test
    @DisplayName("ingredients are resolved through slotsToIngredientIndex, not by raw slot")
    void usesPlacementSlotMapping() {
        String src = source("arcaneresearch/compat/jei/arcane/ArcaneWorkbenchCategory.java");

        assertTrue(src.contains("ArcaneJeiLayout.grid(recipe.placementInfo()"),
                "the category must map placement slots through ArcaneJeiLayout");
        assertFalse(src.contains("ingredients.get(index)"),
                "indexing the compressed ingredient list by raw slot shifts entries after a gap");
    }

    @Test
    @DisplayName("outputs come from the book's arcane result resolver (covers wand recipes)")
    void usesSharedArcaneResultResolver() {
        String src = source("arcaneresearch/compat/jei/arcane/ArcaneWorkbenchCategory.java");

        assertTrue(src.contains("RecipeRenderer.getArcaneResult(recipe)"),
                "the category must reuse the book resolver, which handles ArcaneWandDynamicRecipe");
    }
}
