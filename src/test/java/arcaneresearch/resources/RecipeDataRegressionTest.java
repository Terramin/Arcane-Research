package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Resources: data recipes")
class RecipeDataRegressionTest {

    private static final String RECIPES = "data/arcaneresearch/recipes";
    private static final String CLOUD_RING = RECIPES + "/infusion/cloud_ring.json";
    private static final String INFUSION = "arcaneresearch:infusion";

    private static List<String> itemIds(JsonArray array) {
        List<String> items = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject entry = element.getAsJsonObject();
            assertFalse(entry.has("aspect"),
                    "aspects belong in the recipe's aspect map, not in ingredients: " + entry);
            items.add(entry.get("item").getAsString());
        }
        return items;
    }

    @Test
    @DisplayName("cloud ring uses the air crystal, not the aer aspect")
    void cloudRingUsesTheAirCrystal() {
        JsonObject recipe = ResourceFiles.readJson(CLOUD_RING).getAsJsonObject();

        assertEquals(INFUSION, recipe.get("type").getAsString());
        assertEquals("arcaneresearch:bauble_ring_mundane",
                recipe.getAsJsonObject("center").get("item").getAsString());
        assertEquals("arcaneresearch:cloud_ring",
                recipe.getAsJsonObject("result").get("item").getAsString());
        assertEquals(List.of("arcaneresearch:crystal_air", "minecraft:feather"),
                itemIds(recipe.getAsJsonArray("ingredients")),
                "the crystal ingredient must be the air crystal, not an aspect item");
        assertEquals(50, recipe.getAsJsonObject("aspects").get("aer").getAsInt(),
                "aer stays an infusion aspect cost");
    }

    @Test
    @DisplayName("every recipe declares a type and keeps common sections well formed")
    void everyRecipeDeclaresATypeAndWellFormedSections() {
        List<Path> files = ResourceFiles.jsonFilesIn(RECIPES);
        assertTrue(files.size() > 700, "unexpectedly few recipes: " + files.size());

        for (Path file : files) {
            JsonObject recipe = ResourceFiles.readJson(file).getAsJsonObject();
            String name = ResourceFiles.relative(file);
            assertTrue(recipe.has("type"), name + " has no type");
            String type = recipe.get("type").getAsString();
            assertFalse(type.isBlank(), name + " has a blank type");

            if (recipe.has("ingredients")) {
                assertTrue(recipe.get("ingredients").isJsonArray(), name + " ingredients");
            }
            if (recipe.has("aspects")) {
                assertTrue(recipe.get("aspects").isJsonObject(), name + " aspects");
            }
            if (recipe.has("result")) {
                // Vanilla smelting/stonecutting recipes may name the result as a string.
                assertTrue(recipe.get("result").isJsonObject()
                                || recipe.get("result").isJsonPrimitive(),
                        name + " result");
            }
            if (INFUSION.equals(type)) {
                assertTrue(recipe.has("result"), name + " infusion without result");
                boolean hasCenter = recipe.has("center") || recipe.has("central") || recipe.has("input");
                boolean hasIngredients = recipe.has("ingredients") || recipe.has("components");
                assertTrue(hasCenter, name + " infusion without a center item");
                assertTrue(hasIngredients, name + " infusion without ingredients");
            }
        }
    }
}
