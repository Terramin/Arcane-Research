package arcaneresearch.resources;

import arcaneresearch.common.crops.CropKind;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Infused Grain: блок, модели, тинты и данные")
class InfusedGrainResourcesTest {

    private static final String MODELS = "assets/arcaneresearch/models/";
    private static final String ITEMS = "assets/arcaneresearch/items/";
    private static final String TEXTURES = "assets/arcaneresearch/textures/";
    private static final String BLOCKSTATES = "assets/arcaneresearch/blockstates/";

    private static Path modelPath(String reference) {
        return ResourceFiles.file(MODELS + reference.substring("arcaneresearch:".length()) + ".json");
    }

    @Test
    @DisplayName("blockstate покрывает все age и kind")
    void blockstateCoversEveryAgeAndKind() {
        JsonObject root = ResourceFiles.readJson(BLOCKSTATES + "infused_grain_crop.json").getAsJsonObject();
        Set<String> variants = root.getAsJsonObject("variants").keySet();
        assertEquals(8 * CropKind.values().length, variants.size());
        for (int age = 0; age <= 7; age++) {
            for (CropKind kind : CropKind.values()) {
                assertTrue(variants.contains("age=" + age + ",kind=" + kind.getSerializedName()),
                        "missing age=" + age + ",kind=" + kind.getSerializedName());
            }
        }
    }

    @Test
    @DisplayName("модели стадий существуют и ссылаются на видимые текстуры")
    void growthModelsUseVisibleTextures() throws IOException {
        for (int stage = 0; stage < 4; stage++) {
            JsonObject model = ResourceFiles.readJson(
                    MODELS + "block/infused_grain_crop_generic_" + stage + ".json").getAsJsonObject();
            String texture = model.getAsJsonObject("textures").get("crop").getAsString();
            assertEquals("arcaneresearch:block/crop_generic_" + stage, texture);
            assertTrue(model.getAsJsonArray("elements").size() >= 4, "stage " + stage);
            Path png = ResourceFiles.file(TEXTURES + "block/crop_generic_" + stage + ".png");
            assertTrue(Files.isRegularFile(png), "missing " + png);
            BufferedImage image = ImageIO.read(png.toFile());
            assertEquals(16, image.getWidth());
            int visible = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    if ((image.getRGB(x, y) >>> 24) != 0) {
                        visible++;
                    }
                }
            }
            assertTrue(visible > 0, "stage " + stage + " texture is fully transparent");
        }
    }

    @Test
    @DisplayName("item-определения ссылаются на существующие модели и тинты аспекта")
    void itemDefinitionsResolve() {
        for (String name : new String[]{"infused_grain", "infused_seeds", "infused_grain_crop"}) {
            JsonObject definition = ResourceFiles.readJson(ITEMS + name + ".json").getAsJsonObject();
            JsonObject model = definition.getAsJsonObject("model");
            String reference = model.get("model").getAsString();
            assertTrue(reference.startsWith("arcaneresearch:"), name);
            assertTrue(Files.isRegularFile(modelPath(reference)), name + " -> " + reference);
        }
        for (String name : new String[]{"infused_grain", "infused_seeds"}) {
            JsonObject definition = ResourceFiles.readJson(ITEMS + name + ".json").getAsJsonObject();
            JsonElement tints = definition.getAsJsonObject("model").get("tints");
            assertTrue(tints != null && tints.isJsonArray() && !tints.getAsJsonArray().isEmpty(), name);
            assertEquals("arcaneresearch:aspect_container",
                    tints.getAsJsonArray().get(0).getAsJsonObject().get("type").getAsString(), name);
        }
    }

    @Test
    @DisplayName("loot table и рецепты зерна на месте")
    void lootAndRecipes() {
        JsonObject loot = ResourceFiles.readJson(
                "data/arcaneresearch/loot_table/blocks/infused_grain_crop.json").getAsJsonObject();
        assertEquals("minecraft:block", loot.get("type").getAsString());

        List<String> seeds = new ArrayList<>();
        List<String> wisp = new ArrayList<>();
        for (Path file : ResourceFiles.jsonFilesIn("data/arcaneresearch/recipe/infusion")) {
            String name = file.getFileName().toString();
            if (name.startsWith("infused_seeds_")) {
                seeds.add(name);
            }
        }
        for (Path file : ResourceFiles.jsonFilesIn("data/arcaneresearch/recipe/arcane_workbench")) {
            String name = file.getFileName().toString();
            if (name.startsWith("wisp_essence_from_fruit_")) {
                wisp.add(name);
            }
        }
        assertTrue(seeds.size() >= 37, "infused seed infusions: " + seeds.size());
        assertTrue(wisp.size() >= 37, "grain to wisp recipes: " + wisp.size());
    }

    @Test
    @DisplayName("lang, research и JEI знают о зерне")
    void langResearchAndJei() {
        for (String lang : new String[]{"en_us", "ru_ru"}) {
            JsonObject json = ResourceFiles.readJson("assets/arcaneresearch/lang/" + lang + ".json").getAsJsonObject();
            for (String key : new String[]{"item.arcaneresearch.infused_seeds",
                    "item.arcaneresearch.infused_grain",
                    "block.arcaneresearch.infused_grain_crop",
                    "block.arcaneresearch.infused_farmland"}) {
                assertTrue(json.has(key), lang + " missing " + key);
            }
        }
        String research = ResourceFiles.readJson("assets/arcaneresearch/research/legacy.json").toString();
        assertTrue(research.contains("INFUSED_POTIONS"));
        String jei = source("arcaneresearch/compat/jei/ArcaneresearchJEIPlugin.java");
        assertTrue(jei.contains("ModItems.INFUSED_SEEDS.get()"));
        assertTrue(jei.contains("ModItems.INFUSED_GRAIN.get()"));
    }

    @Test
    @DisplayName("тинты культуры и листьев возвращают непрозрачный ARGB")
    void opaqueTintWiring() {
        String main = source("arcaneresearch/Arcaneresearch.java").replace("\r\n", "\n");
        assertTrue(main.contains("TintHelper.cropTint("));
        assertTrue(main.contains("TintHelper.leavesTint("));
        assertFalse(main.contains("return tintIndex == 0 ? aspect.getColor() : 0xFFFFFF;"));
        assertFalse(main.contains("if (state.getBlock() == ModBlocks.SILVERWOOD_LEAVES.get()) {\n                        return 0xFFFFFF;"));
    }

    @Test
    @DisplayName("блок, BE и тикер зерна подключены")
    void blockAndBlockEntityWiring() {
        String block = source("arcaneresearch/common/crops/InfusedGrainBlock.java");
        assertTrue(block.contains("EnumProperty<CropKind> KIND"));
        assertTrue(block.contains("InfusedGrainBlockEntity.tick("));
        assertTrue(block.contains("getTicker("));
        assertTrue(block.contains("mayPlaceOn"));
        String entity = source("arcaneresearch/common/crops/InfusedGrainBlockEntity.java");
        assertTrue(entity.contains("growthRoll("));
        assertTrue(entity.contains("exchangeRoll("));
        assertTrue(entity.contains("saveAdditional("));
        assertTrue(entity.contains("loadAdditional("));
        String registration = source("arcaneresearch/init/ModBlockEntities.java");
        assertTrue(registration.contains("\"infused_grain\""));
        assertTrue(registration.contains("ModBlocks.INFUSED_GRAIN.get()"));
    }

    private static String source(String relativePath) {
        try {
            return Files.readString(ResourceFiles.javaRoot().resolve(relativePath), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AssertionError("Cannot read " + relativePath, e);
        }
    }
}
