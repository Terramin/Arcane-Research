package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ресурсы: модели и blockstates")
class ModelResourcesTest {

    private static final String MODELS = "assets/arcaneresearch/models/";
    private static final String TEXTURES = "assets/arcaneresearch/textures/";
    private static final String BLOCKSTATES = "assets/arcaneresearch/blockstates/";

     
    private static final Set<String> LEGACY_UNRESOLVED_MODELS = Set.of(
            "banner_lightblue.json -> arcaneresearch:banner",
            "banner_silver.json -> arcaneresearch:banner",
            "nitor_lightblue.json -> arcaneresearch:empty",
            "nitor_silver.json -> arcaneresearch:empty",
            "slab_double_ancient.json -> arcaneresearch:ancient_stone",
            "slab_double_arcane_stone.json -> arcaneresearch:arcane_stone",
            "slab_double_eldritch.json -> arcaneresearch:eldritch_stone",
            "stone_eldritch_tile.json -> arcaneresearch:eldritch_stone",
            "thaumometer.json -> arcaneresearch:scanner.obj",
            "wand_workbench.json -> arcaneresearch:wand_workbench");

    @Test
    void everyParentModelResolves() {
        for (Path file : ResourceFiles.jsonFilesIn(MODELS)) {
            JsonObject model = ResourceFiles.readJson(file).getAsJsonObject();
            JsonElement parent = model.get("parent");
            if (parent == null || !parent.isJsonPrimitive()) {
                continue;
            }
            String path = arcaneresearchPath(parent.getAsString());
            if (path != null) {
                assertTrue(ResourceFiles.exists(MODELS + path + ".json"),
                        ResourceFiles.relative(file) + " has missing parent " + parent.getAsString());
            }
        }
    }

    @Test
    void modelParentsNeverFormACycle() {
        for (Path file : ResourceFiles.jsonFilesIn(MODELS)) {
            Set<String> visited = new HashSet<>();
            Path current = file;
            while (current != null) {
                String relative = ResourceFiles.relative(current);
                assertTrue(visited.add(relative),
                        "parent cycle detected from " + ResourceFiles.relative(file) + " at " + relative);
                JsonElement parent = ResourceFiles.readJson(current).getAsJsonObject().get("parent");
                if (parent == null || !parent.isJsonPrimitive()) {
                    break;
                }
                String path = arcaneresearchPath(parent.getAsString());
                if (path == null) {
                    break;
                }
                Path next = ResourceFiles.file(MODELS + path + ".json");
                current = java.nio.file.Files.isRegularFile(next) ? next : null;
            }
        }
    }

    @Test
    void everyReferencedTextureExists() {
        for (Path file : ResourceFiles.jsonFilesIn(MODELS)) {
            JsonElement textures = ResourceFiles.readJson(file).getAsJsonObject().get("textures");
            if (textures == null || !textures.isJsonObject()) {
                continue;
            }
            for (var entry : textures.getAsJsonObject().entrySet()) {
                JsonElement value = entry.getValue();
                if (!value.isJsonPrimitive()) {
                    continue;
                }
                String reference = value.getAsString();
                String path = arcaneresearchPath(reference);
                if (path != null) {
                    assertTrue(ResourceFiles.exists(TEXTURES + path + ".png"),
                            ResourceFiles.relative(file) + " references missing texture " + reference);
                }
            }
        }
    }

    private static final List<String> CRYSTAL_BLOCKS = List.of(
            "air", "fire", "water", "earth", "order", "entropy", "flux", "nether", "ender");

    @Test
    void crystalModelsAndItemDefinitionsResolve() {
        int itemModels = 0;
        for (String crystal : CRYSTAL_BLOCKS) {
            String blockstatePath = BLOCKSTATES + "crystal_" + crystal + ".json";
            assertTrue(ResourceFiles.exists(blockstatePath), "missing blockstate " + blockstatePath);
            List<String> unresolvedBlocks = new ArrayList<>();
            collectModelReferences(ResourceFiles.readJson(blockstatePath),
                    "crystal_" + crystal, unresolvedBlocks);
            assertTrue(unresolvedBlocks.isEmpty(),
                    "crystal blockstate references missing models: " + unresolvedBlocks);

            String itemPath = "assets/arcaneresearch/items/crystal_" + crystal + ".json";
            assertTrue(ResourceFiles.exists(itemPath), "missing item definition " + itemPath);
            List<String> unresolvedItems = new ArrayList<>();
            collectModelReferences(ResourceFiles.readJson(itemPath),
                    "crystal_" + crystal, unresolvedItems);
            assertTrue(unresolvedItems.isEmpty(),
                    "crystal item definition references missing models: " + unresolvedItems);
        }

        for (Path file : ResourceFiles.jsonFilesIn(MODELS + "item/")) {
            if (file.getFileName().toString().startsWith("crystal")) {
                itemModels++;
            }
        }
        assertTrue(itemModels >= 18, "too few crystal item models: " + itemModels);
    }

    @Test
    void crystalSpritesContainVisiblePixels() throws IOException {
        BufferedImage blockSprite = ImageIO.read(
                ResourceFiles.file(TEXTURES + "block/crystal.png").toFile());
        assertEquals(16, blockSprite.getWidth());
        assertEquals(16, blockSprite.getHeight());
        int blockTransparent = 0;
        int blockOpaque = 0;
        for (int y = 0; y < blockSprite.getHeight(); y++) {
            for (int x = 0; x < blockSprite.getWidth(); x++) {
                int alpha = blockSprite.getRGB(x, y) >>> 24;
                if (alpha == 0) {
                    blockTransparent++;
                } else if (alpha == 0xFF) {
                    blockOpaque++;
                }
            }
        }
        assertTrue(blockOpaque > 0, "crystal block sprite has no visible pixels");
        assertTrue(blockTransparent > 0, "crystal block sprite is not cutout");

        BufferedImage itemSprite = ImageIO.read(
                ResourceFiles.file(TEXTURES + "item/crystal_planter.png").toFile());
        int itemOpaque = 0;
        for (int y = 0; y < itemSprite.getHeight(); y++) {
            for (int x = 0; x < itemSprite.getWidth(); x++) {
                if ((itemSprite.getRGB(x, y) >>> 24) == 0xFF) {
                    itemOpaque++;
                }
            }
        }
        assertTrue(itemOpaque > 0, "crystal item sprite has no visible pixels");
    }

    @Test
    void crystalObjHasEightShardsAndTheCrystalTexture() throws IOException {
        List<String> lines = Files.readAllLines(
                ResourceFiles.file(MODELS + "obj/crystal.obj"));
        assertEquals(8, lines.stream().filter(line -> line.startsWith("g ")).count(),
                "crystal.obj shard groups");
        assertEquals(40, lines.stream().filter(line -> line.startsWith("f ")).count(),
                "crystal.obj faces");

        String mtl = Files.readString(ResourceFiles.file(MODELS + "obj/crystal.mtl"));
        assertTrue(mtl.contains("arcaneresearch:block/crystal"),
                "crystal.mtl does not point at the crystal texture");
    }

    private static final List<String> PLANT_BLOCKS = List.of(
            "shimmerleaf", "cinderpearl", "vishroom", "nightshade_bush",
            "greatwood_sapling", "silverwood_sapling", "warpwood_sapling",
            "greatwood_leaves", "silverwood_leaves", "warpwood_leaves",
            "potted_shimmerleaf", "potted_cinderpearl", "potted_vishroom",
            "potted_nightshade_bush", "potted_greatwood_sapling",
            "potted_silverwood_sapling", "potted_warpwood_sapling");

    @Test
    void plantModelsAreResolvedAndTheirTexturesAreVisible() throws IOException {
        for (String plant : PLANT_BLOCKS) {
            Path blockstate = ResourceFiles.file(BLOCKSTATES + plant + ".json");
            assertTrue(Files.isRegularFile(blockstate), "missing blockstate " + plant);
            List<String> models = new ArrayList<>();
            collectModelNames(ResourceFiles.readJson(blockstate), models);
            assertFalse(models.isEmpty(), "no model for " + plant);
            for (String reference : models) {
                String path = arcaneresearchPath(reference);
                if (path == null) {
                    continue;
                }
                Path modelFile = ResourceFiles.file(MODELS + path + ".json");
                assertTrue(Files.isRegularFile(modelFile), plant + " -> missing model " + reference);
                JsonObject model = ResourceFiles.readJson(modelFile).getAsJsonObject();
                assertFalse(model.has("render_type"),
                        plant + " -> " + reference + " pins a named render type instead of using sprite transparency");
                JsonElement textures = model.get("textures");
                if (textures == null || !textures.isJsonObject()) {
                    continue;
                }
                for (var entry : textures.getAsJsonObject().entrySet()) {
                    JsonElement value = entry.getValue();
                    if (!value.isJsonPrimitive()) {
                        continue;
                    }
                    String texturePath = arcaneresearchPath(value.getAsString());
                    if (texturePath == null || !texturePath.startsWith("block/")) {
                        continue;
                    }
                    Path png = ResourceFiles.file(TEXTURES + texturePath + ".png");
                    assertTrue(Files.isRegularFile(png), plant + " -> missing texture " + value.getAsString());
                    BufferedImage image = ImageIO.read(png.toFile());
                    int visible = 0;
                    for (int y = 0; y < image.getHeight() && visible == 0; y++) {
                        for (int x = 0; x < image.getWidth(); x++) {
                            if ((image.getRGB(x, y) >>> 24) != 0) {
                                visible++;
                                break;
                            }
                        }
                    }
                    assertTrue(visible > 0, plant + " -> fully transparent " + value.getAsString());
                }
            }
        }
    }

    private static void collectModelNames(JsonElement element, List<String> models) {
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                collectModelNames(item, models);
            }
        } else if (element.isJsonObject()) {
            for (var entry : element.getAsJsonObject().entrySet()) {
                if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                    models.add(entry.getValue().getAsString());
                } else {
                    collectModelNames(entry.getValue(), models);
                }
            }
        }
    }

    @Test
    void blockstateModelReferencesAreResolvedOrLegacy() {
        List<String> unresolved = new ArrayList<>();
        int fileCount = 0;

        for (Path file : ResourceFiles.jsonFilesIn(BLOCKSTATES)) {
            fileCount++;
            collectModelReferences(ResourceFiles.readJson(file), file.getFileName().toString(), unresolved);
        }
        assertTrue(fileCount > 100, "no blockstates found under " + BLOCKSTATES);

        for (String entry : unresolved) {
            assertTrue(LEGACY_UNRESOLVED_MODELS.contains(entry),
                    "new unresolved blockstate model: " + entry);
        }
        
        
    }

    private static void collectModelReferences(JsonElement element, String fileName, List<String> unresolved) {
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                collectModelReferences(item, fileName, unresolved);
            }
        } else if (element.isJsonObject()) {
            for (var entry : element.getAsJsonObject().entrySet()) {
                if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                    String reference = entry.getValue().getAsString();
                    String path = arcaneresearchPath(reference);
                    if (path != null && !ResourceFiles.exists(MODELS + path + ".json")
                            && !ResourceFiles.exists(MODELS + path + ".obj")) {
                        unresolved.add(fileName + " -> " + reference);
                    }
                } else {
                    collectModelReferences(entry.getValue(), fileName, unresolved);
                }
            }
        }
    }

     




    private static String arcaneresearchPath(String reference) {
        if (reference.startsWith("#") || !reference.startsWith("arcaneresearch:")) {
            return null;
        }
        return reference.substring("arcaneresearch:".length());
    }
}
