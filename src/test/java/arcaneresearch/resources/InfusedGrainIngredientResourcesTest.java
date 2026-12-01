package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Regression tests for the strictly-typed infused-grain ingredient.
 * <p>
 * {@code wisp_essence_from_fruit_*} uses {@code arcaneresearch:infused_grain}
 * with {@code "aspect"} (not a silently-ignored raw {@code "nbt"} string) so
 * input and output share one aspect, both in the book and in real matching.
 */
@DisplayName("InfusedGrainIngredient: вход зерно и выход wisp с одним аспектом")
class InfusedGrainIngredientResourcesTest {

    private static final String WORKBENCH = "data/arcaneresearch/recipes/arcane_workbench";
    private static final String INGREDIENT_TYPE = "arcaneresearch:infused_grain";

    @Test
    @DisplayName("wisp_essence_from_fruit_* использует arcaneresearch:infused_grain + aspect == аспект выхода")
    void wispRecipesUseInfusedGrainIngredient() {
        List<String> problems = new ArrayList<>();
        int found = 0;
        for (Path file : ResourceFiles.jsonFilesIn(WORKBENCH)) {
            String name = file.getFileName().toString();
            if (!name.startsWith("wisp_essence_from_fruit_")) {
                continue;
            }
            found++;
            JsonObject recipe = ResourceFiles.readJson(file).getAsJsonObject();
            JsonObject key = recipe.getAsJsonObject("key").getAsJsonObject("F");
            String type = key != null && key.has("type") ? key.get("type").getAsString() : null;
            String aspect = key != null && key.has("aspect") ? key.get("aspect").getAsString() : null;
            if (!INGREDIENT_TYPE.equals(type)) {
                problems.add(name + ": type=" + type);
            }
            String resultNbt = recipe.getAsJsonObject("result").has("nbt")
                    ? recipe.getAsJsonObject("result").get("nbt").getAsString() : "";
            if (aspect == null || !resultNbt.contains("key:\"" + aspect + "\"")) {
                problems.add(name + ": in=" + aspect + " out=" + resultNbt);
            }
        }
        assertTrue(found > 0, "no wisp_essence_from_fruit_* recipes found");
        assertTrue(problems.isEmpty(), "aspect mismatch / wrong ingredient type: " + problems);
    }

    @Test
    @DisplayName("InfusedGrainIngredient строго проверяет InfusedGrainItem + grainAspect и зарегистрирован")
    void ingredientIsStrictlyTypedAndRegistered() throws IOException {
        String ing = Files.readString(ResourceFiles.javaRoot()
                .resolve("arcaneresearch/common/lib/crafting/InfusedGrainIngredient.java"), StandardCharsets.UTF_8);
        assertTrue(ing.contains("InfusedGrainItem"), "must match infused grain item");
        assertTrue(ing.contains("instanceof InfusedGrainItem"), "must require infused grain item");
        assertTrue(ing.contains("InfusedGrainItem.getAspect(stack)"), "must read contained grainAspect");
        assertTrue(ing.contains("GsonHelper.getAsString(json, \"aspect\")"), "must read \"aspect\" field");
        assertTrue(ing.contains("InfusedGrainItem.stackFor"), "must render pre-tagged grain");
        String reg = Files.readString(ResourceFiles.javaRoot().resolve("arcaneresearch/Arcaneresearch.java"),
                StandardCharsets.UTF_8);
        assertTrue(reg.contains("InfusedGrainIngredient.TYPE_ID"), "ingredient type must be registered");
        assertTrue(reg.contains("InfusedGrainIngredient.Serializer.INSTANCE"), "serializer must be registered");
    }
}
