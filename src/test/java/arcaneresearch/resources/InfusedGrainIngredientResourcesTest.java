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

 






@DisplayName("InfusedGrainIngredient: вход зерно и выход wisp с одним аспектом")
class InfusedGrainIngredientResourcesTest {

    private static final String WORKBENCH = "data/arcaneresearch/recipe/arcane_workbench";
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
            String type = key != null && key.has("neoforge:ingredient_type") ? key.get("neoforge:ingredient_type").getAsString() : null;
            String aspect = key != null && key.has("aspect") ? key.get("aspect").getAsString() : null;
            if (!INGREDIENT_TYPE.equals(type)) {
                problems.add(name + ": type=" + type);
            }
            JsonObject result = recipe.getAsJsonObject("result");
            JsonObject components = result.has("components") ? result.getAsJsonObject("components") : null;
            JsonObject custom = components != null && components.has("minecraft:custom_data")
                    ? components.getAsJsonObject("minecraft:custom_data") : null;
            String outputAspect = "";
            if (custom != null && custom.has("Aspects") && !custom.getAsJsonArray("Aspects").isEmpty()) {
                outputAspect = custom.getAsJsonArray("Aspects").get(0).getAsJsonObject()
                        .get("key").getAsString();
            }
            if (aspect == null || !aspect.equals(outputAspect)) {
                problems.add(name + ": in=" + aspect + " out=" + outputAspect);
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
