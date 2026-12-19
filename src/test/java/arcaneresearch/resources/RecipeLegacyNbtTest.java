package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Рецепты: legacy nbt заменён компонентами 26.4")
class RecipeLegacyNbtTest {

    private static final String RECIPES = "data/arcaneresearch/recipe";

    @Test
    void noRecipeUsesLegacyNbt() {
        List<String> problems = new ArrayList<>();
        for (Path file : ResourceFiles.jsonFilesIn(RECIPES)) {
            findLegacyNbt(ResourceFiles.readJson(file), ResourceFiles.relative(file), problems);
        }
        assertTrue(problems.isEmpty(), "legacy nbt fields: " + problems);
    }

    @Test
    void potionIngredientsUsePotionContents() {
        List<String> problems = new ArrayList<>();
        for (Path file : ResourceFiles.jsonFilesIn(RECIPES)) {
            findPotionIngredients(ResourceFiles.readJson(file), ResourceFiles.relative(file), problems);
        }
        assertTrue(problems.isEmpty(), "potion ingredients without potion_contents: " + problems);
    }

    @Test
    void infusedSeedResultsCarryMainAspectAndTendencies() {
        JsonObject workbench = customData("arcane_workbench/infused_seeds_aer.json");
        assertAspect(workbench.getAsJsonObject("mainAspect"), "aer", 1);
        assertTrue(workbench.getAsJsonObject("aspectTendencies")
                .getAsJsonArray("Aspects").isEmpty());

        JsonObject infusion = customData("infusion/infused_seeds_ignis.json");
        assertAspect(infusion.getAsJsonObject("mainAspect"), "ignis", 1);
        assertTrue(infusion.getAsJsonObject("aspectTendencies")
                .getAsJsonArray("Aspects").isEmpty());
    }

    @Test
    void essentiaContainerResultsCarryAspects() {
        assertAspect(customData("crucible/vis_crystal_aer.json"), "aer", 1);
        assertAspect(customData("crucible/vis_crystal_vitium.json"), "vitium", 1);
        assertAspect(customData("arcane_workbench/wisp_essence_from_fruit_aer.json"), "aer", 2);
        assertAspect(customData("arcane_workbench/wisp_essence_from_fruit_tenebrae.json"), "tenebrae", 2);
    }

    @Test
    void wandPartsCarryRodAndCapTags() {
        assertEquals("greatwood", customData("arcane_workbench/wand_rod_greatwood.json")
                .get("rod").getAsString());
        assertEquals("brass", customData("arcane_workbench/wand_cap_brass.json")
                .get("cap").getAsString());
        JsonObject wand = customData("arcane_workbench/wand_wood_iron.json");
        assertEquals("wood", wand.get("rod").getAsString());
        assertEquals("iron", wand.get("cap").getAsString());
    }

    @Test
    void fortressHelmResultsCarryMaskAndGoggles() {
        assertEquals(1, customData("infusion/mask_angry_ghost.json").get("mask").getAsInt());
        assertEquals(0, customData("infusion/mask_grinning_devil.json").get("mask").getAsInt());
        assertEquals(2, customData("infusion/mask_sipping_fiend.json").get("mask").getAsInt());
        assertEquals(1, customData("infusion/helm_goggles.json").get("goggles").getAsInt());
    }

    @Test
    void elementalToolResultsCarryInfusionEnchantments() {
        assertInfusionEnchantments(customData("infusion/elemental_axe.json"),
                new int[] {0, 2}, new int[] {1, 1});
        assertInfusionEnchantments(customData("infusion/elemental_pick.json"),
                new int[] {4, 3}, new int[] {1, 2});
        assertInfusionEnchantments(customData("infusion/elemental_shovel.json"),
                new int[] {1}, new int[] {1});
        assertInfusionEnchantments(customData("infusion/elemental_sword.json"),
                new int[] {5}, new int[] {2});
        assertInfusionEnchantments(customData("infusion/primal_crusher.json"),
                new int[] {1, 4}, new int[] {1, 1});
    }

    @Test
    void potionIngredientCarriesPotionComponent() {
        JsonObject amulet = ingredient("infusion/runic_amulet_emergency.json", 3);
        assertEquals("neoforge:components", amulet.get("neoforge:ingredient_type").getAsString());
        assertEquals("minecraft:potion", amulet.get("items").getAsString());
        assertEquals("minecraft:strong_strength", amulet.getAsJsonObject("components")
                .getAsJsonObject("minecraft:potion_contents").get("potion").getAsString());

        JsonObject girdle = ingredient("infusion/runic_girdle_kinetic.json", 3);
        assertEquals("minecraft:splash_potion", girdle.get("items").getAsString());
        assertEquals("minecraft:strong_harming", girdle.getAsJsonObject("components")
                .getAsJsonObject("minecraft:potion_contents").get("potion").getAsString());
    }

    @Test
    void customDataComponentsDecodeToExpectedNbt() {
        CompoundTag seeds = decodeCustomData("infusion/infused_seeds_aer.json");
        assertEquals("aer", seeds.getCompoundOrEmpty("mainAspect").getListOrEmpty("Aspects")
                .getCompoundOrEmpty(0).getStringOr("key", ""));
        assertTrue(seeds.getCompoundOrEmpty("aspectTendencies").getListOrEmpty("Aspects").isEmpty());

        CompoundTag axe = decodeCustomData("infusion/elemental_axe.json");
        assertEquals(2, axe.getListOrEmpty("infench").size());
        assertEquals(0, axe.getListOrEmpty("infench").getCompoundOrEmpty(0).getShortOr("id", (short) -1));
        assertEquals(2, axe.getListOrEmpty("infench").getCompoundOrEmpty(1).getShortOr("id", (short) -1));

        CompoundTag mask = decodeCustomData("infusion/mask_angry_ghost.json");
        assertEquals(1, mask.getIntOr("mask", -1));

        CompoundTag rod = decodeCustomData("arcane_workbench/wand_rod_greatwood.json");
        assertEquals("greatwood", rod.getStringOr("rod", ""));
    }

    private static CompoundTag decodeCustomData(String path) {
        return CustomData.CODEC.parse(JsonOps.INSTANCE, customData(path))
                .getOrThrow(message -> new AssertionError(path + ": " + message))
                .copyTag();
    }

    private static JsonObject recipe(String path) {
        return ResourceFiles.readJson(RECIPES + "/" + path).getAsJsonObject();
    }

    private static JsonObject customData(String path) {
        JsonObject result = recipe(path).getAsJsonObject("result");
        assertNotNull(result, path + ": no result");
        JsonObject components = result.getAsJsonObject("components");
        assertNotNull(components, path + ": no result components");
        JsonObject custom = components.getAsJsonObject("minecraft:custom_data");
        assertNotNull(custom, path + ": no custom_data component");
        return custom;
    }

    private static JsonObject ingredient(String path, int index) {
        JsonArray ingredients = recipe(path).getAsJsonArray("ingredients");
        return ingredients.get(index).getAsJsonObject();
    }

    private static void assertAspect(JsonObject holder, String key, int amount) {
        JsonArray aspects = holder.getAsJsonArray("Aspects");
        assertEquals(1, aspects.size());
        JsonObject aspect = aspects.get(0).getAsJsonObject();
        assertEquals(key, aspect.get("key").getAsString());
        assertEquals(amount, aspect.get("amount").getAsInt());
    }

    private static void assertInfusionEnchantments(JsonObject custom, int[] ids, int[] levels) {
        JsonArray infench = custom.getAsJsonArray("infench");
        assertNotNull(infench, "no infench tag");
        assertEquals(ids.length, infench.size());
        for (int i = 0; i < ids.length; i++) {
            JsonObject entry = infench.get(i).getAsJsonObject();
            assertEquals(ids[i], entry.get("id").getAsInt());
            assertEquals(levels[i], entry.get("lvl").getAsInt());
        }
    }

    private static void findLegacyNbt(JsonElement element, String name, List<String> problems) {
        if (element == null) {
            return;
        }
        if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> member : element.getAsJsonObject().entrySet()) {
                if ("nbt".equals(member.getKey())) {
                    problems.add(name);
                }
                findLegacyNbt(member.getValue(), name, problems);
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                findLegacyNbt(child, name, problems);
            }
        }
    }

    private static void findPotionIngredients(JsonElement element, String name, List<String> problems) {
        if (element == null) {
            return;
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            boolean potion = referencesPotion(object.get("item")) || referencesPotion(object.get("items"));
            if (potion) {
                JsonElement components = object.get("components");
                if (components == null || !components.isJsonObject()
                        || !components.getAsJsonObject().has("minecraft:potion_contents")) {
                    problems.add(name + ": " + object);
                }
            }
            for (Map.Entry<String, JsonElement> member : object.entrySet()) {
                findPotionIngredients(member.getValue(), name, problems);
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                findPotionIngredients(child, name, problems);
            }
        }
    }

    private static boolean referencesPotion(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) {
            return false;
        }
        String id = element.getAsString();
        return "minecraft:potion".equals(id)
                || "minecraft:splash_potion".equals(id)
                || "minecraft:lingering_potion".equals(id);
    }
}
