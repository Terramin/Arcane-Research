package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.init.ModWoodTypes;
import arcaneresearch.testutil.TestGame;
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
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.WoodType;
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

    private static final List<String> SIGN_WOODS = List.of("greatwood", "silverwood", "warpwood");

    @Test
    void signGuiTexturesResolveForEveryWoodType() throws IOException {
        TestGame.ensureBootstrapped();
        for (WoodType woodType : List.of(ModWoodTypes.GREATWOOD, ModWoodTypes.SILVERWOOD, ModWoodTypes.WARPWOOD)) {
            Identifier texture = Identifier.parse(woodType.name() + ".png").withPrefix("textures/gui/signs/");
            Path png = ResourceFiles.file("assets/" + texture.getNamespace() + "/" + texture.getPath());
            assertTrue(Files.isRegularFile(png), woodType.name() + " sign edit texture is missing: " + texture);
            BufferedImage image = ImageIO.read(png.toFile());
            assertEquals(24, image.getWidth(), texture + " width");
            assertEquals(26, image.getHeight(), texture + " height");
            assertTrue(visiblePixels(image, 0, 0, 24, 12) > 0, texture + " has no sign board");
            assertTrue(visiblePixels(image, 11, 12, 2, 14) > 0, texture + " has no sign post");
        }
    }

    @Test
    void signItemDefinitionsResolveToSprites() throws IOException {
        for (String wood : SIGN_WOODS) {
            String item = wood + "_sign";
            Path definition = ResourceFiles.file("assets/arcaneresearch/items/" + item + ".json");
            assertTrue(Files.isRegularFile(definition), "missing item definition " + item);
            List<String> models = new ArrayList<>();
            collectModelNames(ResourceFiles.readJson(definition), models);
            assertEquals(List.of("arcaneresearch:item/" + item), models, item + " item definition models");
            JsonObject model = ResourceFiles.readJson(MODELS + "item/" + item + ".json").getAsJsonObject();
            assertEquals("minecraft:item/generated", model.get("parent").getAsString(), item + " parent");
            assertEquals("arcaneresearch:item/" + item,
                    model.getAsJsonObject("textures").get("layer0").getAsString(), item + " layer0");
            Path sprite = ResourceFiles.file(TEXTURES + "item/" + item + ".png");
            assertTrue(Files.isRegularFile(sprite), "missing item sprite " + sprite);
            BufferedImage image = ImageIO.read(sprite.toFile());
            assertEquals(16, image.getWidth(), item + " sprite width");
            assertEquals(16, image.getHeight(), item + " sprite height");
            assertTrue(visiblePixels(image, 0, 0, 16, 16) > 0, item + " item sprite is fully transparent");
        }
    }

    @Test
    void signBlockModelsReferenceExistingTextures() {
        for (String wood : SIGN_WOODS) {
            JsonObject standing = ResourceFiles.readJson(BLOCKSTATES + wood + "_sign.json").getAsJsonObject();
            for (int rotation = 0; rotation < 16; rotation++) {
                JsonObject variant = standing.getAsJsonObject("variants").getAsJsonObject("rotation=" + rotation);
                int part = rotation % 4;
                assertEquals("arcaneresearch:block/" + wood + "_sign_rot_" + part,
                        variant.get("model").getAsString(), wood + " sign rotation " + rotation);
                JsonObject model = ResourceFiles.readJson(
                        MODELS + "block/" + wood + "_sign_rot_" + part + ".json").getAsJsonObject();
                assertEquals("minecraft:block/template_sign_rot_" + part,
                        model.get("parent").getAsString(), wood + " sign rotation parent " + part);
                assertModTextureExists(wood + " sign rotation " + part,
                        model.getAsJsonObject("textures").get("all").getAsString());
            }
            JsonObject wall = ResourceFiles.readJson(BLOCKSTATES + wood + "_wall_sign.json").getAsJsonObject();
            for (String facing : List.of("east", "north", "south", "west")) {
                JsonObject variant = wall.getAsJsonObject("variants").getAsJsonObject("facing=" + facing);
                assertEquals("arcaneresearch:block/" + wood + "_wall_sign",
                        variant.get("model").getAsString(), wood + " wall sign " + facing);
            }
            JsonObject wallModel = ResourceFiles.readJson(
                    MODELS + "block/" + wood + "_wall_sign.json").getAsJsonObject();
            assertEquals("minecraft:block/template_wall_sign",
                    wallModel.get("parent").getAsString(), wood + " wall sign parent");
            assertModTextureExists(wood + " wall sign",
                    wallModel.getAsJsonObject("textures").get("all").getAsString());
        }
    }

    @Test
    void hungryChestGuiTransformMatchesVanillaChest() {
        List<String> models = new ArrayList<>();
        collectModelNames(ResourceFiles.readJson("assets/arcaneresearch/items/hungry_chest.json"), models);
        assertEquals(List.of("arcaneresearch:item/hungry_chest"), models);
        JsonObject display = ResourceFiles.readJson(MODELS + "item/hungry_chest.json")
                .getAsJsonObject().getAsJsonObject("display");
        assertTransform(display, "gui", 30, 45, 0, 0.0F, 0.0F, 0.0F, 0.625F);
        assertTransform(display, "ground", 0, 0, 0, 0.0F, 3.0F, 0.0F, 0.25F);
        assertTransform(display, "fixed", 0, 180, 0, 0.0F, 0.0F, 0.0F, 0.5F);
        assertTransform(display, "thirdperson_righthand", 75, 315, 0, 0.0F, 2.5F, 0.0F, 0.375F);
        assertTransform(display, "firstperson_righthand", 0, 315, 0, 0.0F, 0.0F, 0.0F, 0.4F);
    }

    private static void assertTransform(JsonObject display, String context, int rotationX, int rotationY,
                                        int rotationZ, float translationX, float translationY,
                                        float translationZ, float scale) {
        JsonObject transform = display.getAsJsonObject(context);
        assertTrue(transform != null, context + " transform is missing");
        var rotation = transform.getAsJsonArray("rotation");
        assertEquals(rotationX, rotation.get(0).getAsInt(), context + " rotation x");
        assertEquals(rotationY, rotation.get(1).getAsInt(), context + " rotation y");
        assertEquals(rotationZ, rotation.get(2).getAsInt(), context + " rotation z");
        var translation = transform.getAsJsonArray("translation");
        assertEquals(translationX, translation.get(0).getAsFloat(), 1.0E-6F, context + " translation x");
        assertEquals(translationY, translation.get(1).getAsFloat(), 1.0E-6F, context + " translation y");
        assertEquals(translationZ, translation.get(2).getAsFloat(), 1.0E-6F, context + " translation z");
        var scaleArray = transform.getAsJsonArray("scale");
        assertEquals(scale, scaleArray.get(0).getAsFloat(), 1.0E-6F, context + " scale x");
        assertEquals(scale, scaleArray.get(1).getAsFloat(), 1.0E-6F, context + " scale y");
        assertEquals(scale, scaleArray.get(2).getAsFloat(), 1.0E-6F, context + " scale z");
    }

    private static void assertModTextureExists(String owner, String reference) {
        String path = arcaneresearchPath(reference);
        assertTrue(path != null, owner + " uses a non-mod texture " + reference);
        assertTrue(ResourceFiles.exists(TEXTURES + path + ".png"), owner + " references missing texture " + reference);
    }

    private static int visiblePixels(BufferedImage image, int startX, int startY, int width, int height) {
        int visible = 0;
        for (int y = startY; y < startY + height; y++) {
            for (int x = startX; x < startX + width; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    visible++;
                }
            }
        }
        return visible;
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
