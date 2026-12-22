package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Data-level checks for the armour tags, the robe dye recipes and the robe icon tints.
 *
 * <p>Every armour item registered by the mod must be reachable through
 * {@code #minecraft:enchantable/armor}; in 26.4 that chain is
 * {@code enchantable/armor -> enchantable/<slot>_armor -> #minecraft:<slot>_armor}.
 * The chain is resolved from the real tag JSONs (mod source tree plus the Minecraft
 * data on the test classpath), so the test fails if either side drops a link.
 */
@DisplayName("Armor and equipment data: tags, dye recipes, icon tints")
class ArmorEquipmentResourcesTest {

    private static final String ITEM_TAGS = "data/minecraft/tags/item/";
    private static final String ITEM_MODELS = "assets/arcaneresearch/items/";
    private static final String EQUIPMENT = "assets/arcaneresearch/equipment/";
    private static final String CRAFTING = "data/arcaneresearch/recipe/crafting/";

    private static final String MOD = "arcaneresearch:";

    /** Every armour item registered by ModItems, AwakenedArmor, IchorGear and TaintedItems. */
    private static Map<String, String> expectedArmor() {
        Map<String, String> armor = new LinkedHashMap<>();
        put(armor, "head_armor",
                "goggles", "thaumium_helm", "void_helm", "fortress_helm", "void_robe_helm",
                "crimson_robe_helm", "crimson_plate_helm", "crimson_praetor_helm",
                "cowl_of_the_abyssal_depths", "ichorcloth_cowl",
                "shadowfortress_helmet", "voidfortress_helmet");
        put(armor, "chest_armor",
                "cloth_chest", "thaumium_chest", "void_chest", "fortress_chest",
                "void_robe_chest", "crimson_robe_chest", "crimson_plate_chest",
                "crimson_praetor_chest", "robes_of_the_stratosphere", "ichorcloth_robe",
                "shadowfortress_chestplate", "voidfortress_chestplate");
        put(armor, "leg_armor",
                "cloth_legs", "thaumium_legs", "void_legs", "fortress_legs",
                "void_robe_legs", "crimson_robe_legs", "crimson_plate_legs",
                "crimson_praetor_legs", "leggings_of_the_burning_mantle", "ichorcloth_leggings",
                "shadowfortress_leggings", "voidfortress_leggings");
        put(armor, "foot_armor",
                "cloth_boots", "thaumium_boots", "void_boots", "traveller_boots",
                "crimson_boots", "boots_of_the_horizontal_shield", "ichorcloth_boots");
        return armor;
    }

    private static void put(Map<String, String> armor, String tag, String... paths) {
        for (String path : paths) {
            armor.put(MOD + path, tag);
        }
    }

    private static JsonObject json(String relativePath) {
        return ResourceFiles.readJson(relativePath).getAsJsonObject();
    }

    private static Set<String> modTagValues(String tag) {
        JsonArray values = json(ITEM_TAGS + tag + ".json").getAsJsonArray("values");
        Set<String> result = new LinkedHashSet<>();
        for (JsonElement value : values) {
            result.add(value.getAsString());
        }
        return result;
    }

    @Test
    @DisplayName("every registered armor item is listed in its slot's vanilla armor tag")
    void everyArmorItemIsInItsArmorTag() {
        Map<String, String> armor = expectedArmor();
        assertEquals(43, armor.size(), "armor registration changed - update the expected list");

        for (Map.Entry<String, String> entry : armor.entrySet()) {
            assertTrue(modTagValues(entry.getValue()).contains(entry.getKey()),
                    entry.getKey() + " is missing from #minecraft:" + entry.getValue());
        }
    }

    @Test
    @DisplayName("the armor tags contain exactly the registered mod armor, in the right slots")
    void armorTagsContainExactlyTheRegisteredArmor() {
        Map<String, String> armor = expectedArmor();
        for (String tag : List.of("head_armor", "chest_armor", "leg_armor", "foot_armor")) {
            Set<String> expected = new LinkedHashSet<>();
            for (Map.Entry<String, String> entry : armor.entrySet()) {
                if (entry.getValue().equals(tag)) {
                    expected.add(entry.getKey());
                }
            }
            Set<String> actual = new LinkedHashSet<>();
            for (String value : modTagValues(tag)) {
                if (value.startsWith(MOD)) {
                    actual.add(value);
                }
            }
            assertEquals(expected, actual, "mod entries of #minecraft:" + tag);
        }
    }

    @Test
    @DisplayName("every armor item is reachable through #minecraft:enchantable/armor")
    void everyArmorItemIsReachableThroughEnchantableArmor() throws IOException {
        Set<String> reachable = resolveTag("minecraft:enchantable/armor");

        List<String> missing = new ArrayList<>();
        for (String id : expectedArmor().keySet()) {
            if (!reachable.contains(id)) {
                missing.add(id);
            }
        }
        assertTrue(missing.isEmpty(),
                "armor not reachable through #minecraft:enchantable/armor (so it cannot be enchanted): "
                        + missing);
    }

    // ---------------------------------------------------------------- tag graph

    /**
     * Resolves a tag the same way the game does: all JSON files for the tag on the
     * classpath are merged, {@code #} entries are resolved recursively and item ids
     * are collected. Vanilla data comes from the Minecraft artifact on the test
     * classpath; the mod's own overrides come from the source tree.
     */
    private static Set<String> resolveTag(String rootTag) throws IOException {
        Set<String> items = new LinkedHashSet<>();
        collectTag(rootTag, items, new HashSet<>());
        return items;
    }

    private static void collectTag(String tag, Set<String> items, Set<String> visited) throws IOException {
        if (!visited.add(tag)) {
            return;
        }
        int colon = tag.indexOf(':');
        String namespace = tag.substring(0, colon);
        String path = tag.substring(colon + 1);

        List<JsonObject> files = tagFiles(namespace, path);
        assertFalse(files.isEmpty(), "no tag data found for #" + tag);

        for (JsonObject file : files) {
            JsonArray values = file.getAsJsonArray("values");
            if (values == null) {
                continue;
            }
            for (JsonElement raw : values) {
                String value;
                if (raw.isJsonObject()) {
                    JsonObject entry = raw.getAsJsonObject();
                    if (entry.has("required") && !entry.get("required").getAsBoolean()) {
                        continue;
                    }
                    value = entry.get("id").getAsString();
                } else {
                    value = raw.getAsString();
                }
                if (value.startsWith("#")) {
                    collectTag(value.substring(1), items, visited);
                } else {
                    items.add(value);
                }
            }
        }
    }

    private static List<JsonObject> tagFiles(String namespace, String path) throws IOException {
        String resource = "data/" + namespace + "/tags/item/" + path + ".json";
        List<JsonObject> files = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        Enumeration<URL> urls = ArmorEquipmentResourcesTest.class.getClassLoader().getResources(resource);
        while (urls.hasMoreElements()) {
            try (InputStream in = urls.nextElement().openStream()) {
                addJson(files, seen, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        }

        Path source = ResourceFiles.root().resolve(resource);
        if (Files.isRegularFile(source)) {
            addJson(files, seen, Files.readString(source, StandardCharsets.UTF_8));
        }

        if (files.isEmpty()) {
            readFromArtifacts(resource, files, seen);
        }
        return files;
    }

    private static void addJson(List<JsonObject> files, Set<String> seen, String text) {
        String cleaned = text.replace("\uFEFF", "");
        if (seen.add(cleaned)) {
            files.add(JsonParser.parseString(cleaned).getAsJsonObject());
        }
    }

    /** Last resort when the Minecraft artifact is not on the test classpath. */
    private static void readFromArtifacts(String resource, List<JsonObject> files, Set<String> seen)
            throws IOException {
        Path artifacts = ResourceFiles.root().getParent().getParent().getParent()
                .resolve("build/moddev/artifacts");
        if (!Files.isDirectory(artifacts)) {
            return;
        }
        try (var jars = Files.list(artifacts)) {
            for (Path jar : jars.filter(p -> p.toString().endsWith(".jar")).sorted().toList()) {
                try (ZipFile zip = new ZipFile(jar.toFile())) {
                    ZipEntry entry = zip.getEntry(resource);
                    if (entry == null) {
                        continue;
                    }
                    try (InputStream in = zip.getInputStream(entry)) {
                        addJson(files, seen, new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------- tints

    @Test
    @DisplayName("undyed cloth/void robe icons keep their 1.20.1 default tint")
    void robeIconsKeepTheirDefaultTint() {
        Map<String, Integer> robes = new LinkedHashMap<>();
        robes.put("cloth_chest", 0xFF6A4C00);
        robes.put("cloth_legs", 0xFF6A4C00);
        robes.put("cloth_boots", 0xFF6A4C00);
        robes.put("void_robe_helm", 0xFF6A3880);
        robes.put("void_robe_chest", 0xFF6A3880);
        robes.put("void_robe_legs", 0xFF6A3880);

        for (Map.Entry<String, Integer> entry : robes.entrySet()) {
            JsonArray tints = json(ITEM_MODELS + entry.getKey() + ".json")
                    .getAsJsonObject("model").getAsJsonArray("tints");
            assertNotNull(tints, entry.getKey() + " has no tints");
            assertTrue(tints.size() >= 1, entry.getKey() + " has no base tint");
            JsonObject base = tints.get(0).getAsJsonObject();
            assertEquals("minecraft:dye", base.get("type").getAsString(), entry.getKey());
            assertEquals(entry.getValue().intValue(), base.get("default").getAsInt(),
                    entry.getKey() + " undyed tint");
        }
    }

    @Test
    @DisplayName("the equipment asset and the icon agree on the undyed robe colors")
    void robeEquipmentColorsMatchTheIconTints() {
        Map<String, String> equipment = new LinkedHashMap<>();
        equipment.put("robe", "cloth_chest");
        equipment.put("void_robe", "void_robe_helm");

        for (Map.Entry<String, String> entry : equipment.entrySet()) {
            JsonArray tints = json(ITEM_MODELS + entry.getValue() + ".json")
                    .getAsJsonObject("model").getAsJsonArray("tints");
            int icon = tints.get(0).getAsJsonObject().get("default").getAsInt();

            JsonObject layers = json(EQUIPMENT + entry.getKey() + ".json").getAsJsonObject("layers");
            JsonObject dyeable = layers.getAsJsonArray("humanoid").get(0).getAsJsonObject()
                    .getAsJsonObject("dyeable");
            assertEquals(icon & 0xFFFFFF, dyeable.get("color_when_undyed").getAsInt(),
                    entry.getKey() + " color_when_undyed");
        }
    }

    // ----------------------------------------------------------------- recipes

    @Test
    @DisplayName("each dyeable robe piece has a crafting_dye recipe targeting itself")
    void robeDyeRecipesTargetTheRobeItems() throws IOException {
        Map<String, String> recipes = new LinkedHashMap<>();
        recipes.put("cloth_chest_dyed", "cloth_chest");
        recipes.put("cloth_legs_dyed", "cloth_legs");
        recipes.put("cloth_boots_dyed", "cloth_boots");
        recipes.put("void_robe_helm_dyed", "void_robe_helm");
        recipes.put("void_robe_chest_dyed", "void_robe_chest");
        recipes.put("void_robe_legs_dyed", "void_robe_legs");

        for (Map.Entry<String, String> entry : recipes.entrySet()) {
            String id = MOD + entry.getValue();
            JsonObject recipe = json(CRAFTING + entry.getKey() + ".json");
            assertEquals("minecraft:crafting_dye", recipe.get("type").getAsString(), entry.getKey());
            assertEquals(id, recipe.get("target").getAsString(), entry.getKey() + " target");
            assertEquals("#minecraft:dyes", recipe.get("dye").getAsString(), entry.getKey() + " dye");
            assertEquals(id, recipe.getAsJsonObject("result").get("id").getAsString(),
                    entry.getKey() + " result");
        }

        List<String> present = ResourceFiles.jsonFilesIn(CRAFTING).stream()
                .map(ResourceFiles::relative)
                .filter(path -> path.endsWith("_dyed.json"))
                .sorted()
                .toList();
        assertEquals(recipes.keySet().stream().sorted().map(name -> CRAFTING + name + ".json").toList(),
                present, "unexpected _dyed recipes");
    }

    // -------------------------------------------------------------- wolf food

    @Test
    @DisplayName("zombie brain and triple meat treat are wolf food")
    void meatSnacksAreWolfFood() {
        Set<String> values = new LinkedHashSet<>();
        for (JsonElement value : json(ITEM_TAGS + "wolf_food.json").getAsJsonArray("values")) {
            values.add(value.getAsString());
        }
        assertTrue(values.contains(MOD + "zombie_brain"), "zombie_brain is not wolf food");
        assertTrue(values.contains(MOD + "triple_meat_treat"), "triple_meat_treat is not wolf food");
    }
}
