package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Порт: ресурсы брусчатки, жезлов и жидкостей совпадают с 1.20.1")
class PortAssetParityTest {

    private static final Path RESOURCES = Path.of(System.getProperty(
            "arcaneresearch.resources.dir", "src/main/resources"));
    private static final Path JAVA = RESOURCES.getParent().resolve("java");
    private static final String ASSETS = "assets/arcaneresearch/";

    private static JsonObject json(String relative) throws IOException {
        Path file = RESOURCES.resolve(relative);
        assertTrue(Files.isRegularFile(file), "missing " + relative);
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static Path texture(String relative) {
        return RESOURCES.resolve(ASSETS + "textures/" + relative + ".png");
    }

    private static String source(String relative) throws IOException {
        Path file = JAVA.resolve(relative);
        assertTrue(Files.isRegularFile(file), "missing " + relative);
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static int visiblePixels(Path png) throws IOException {
        BufferedImage image = ImageIO.read(png.toFile());
        assertNotNull(image, "unreadable " + png);
        int visible = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    visible++;
                }
            }
        }
        return visible;
    }

    @Test
    @DisplayName("paving_stone: blockstate -> cube_all -> arcane_stone_1, предмет наследует модель блока")
    void pavingStoneUsesArcaneStoneTexture() throws IOException {
        JsonObject blockstate = json(ASSETS + "blockstates/paving_stone.json");
        String blockModel = blockstate.getAsJsonObject("variants").getAsJsonObject("")
                .get("model").getAsString();
        assertEquals("arcaneresearch:block/paving_stone", blockModel);

        JsonObject model = json(ASSETS + "models/block/paving_stone.json");
        assertEquals("minecraft:block/cube_all", model.get("parent").getAsString());
        assertEquals("arcaneresearch:block/arcane_stone_1",
                model.getAsJsonObject("textures").get("all").getAsString());

        Path png = texture("block/arcane_stone_1");
        assertTrue(Files.isRegularFile(png), "missing arcane_stone_1.png");
        BufferedImage image = ImageIO.read(png.toFile());
        assertEquals(16, image.getWidth());
        assertEquals(16, image.getHeight());
        assertTrue(visiblePixels(png) > 0, "arcane_stone_1.png is fully transparent");

        JsonObject item = json(ASSETS + "items/paving_stone.json");
        assertEquals("arcaneresearch:item/paving_stone",
                item.getAsJsonObject("model").get("model").getAsString());
        JsonObject itemModel = json(ASSETS + "models/item/paving_stone.json");
        assertEquals("arcaneresearch:block/paving_stone", itemModel.get("parent").getAsString());
    }

    @Test
    @DisplayName("paving_stone_barrier/travel: слоты farmland из 26.4 (side/bottom), а не dirt")
    void pavingVariantsOverrideTheFarmlandSlots() throws IOException {
        for (String variant : List.of("paving_stone_barrier", "paving_stone_travel")) {
            JsonObject model = json(ASSETS + "models/block/" + variant + ".json");
            assertEquals("block/farmland", model.get("parent").getAsString());
            JsonObject textures = model.getAsJsonObject("textures");
            assertFalse(textures.has("dirt"),
                    variant + " still overrides the 1.20.1 'dirt' slot, which 26.4 farmland no longer uses");
            assertEquals("arcaneresearch:block/arcane_brick_stone",
                    textures.get("side").getAsString(), variant + " side");
            assertEquals("arcaneresearch:block/arcane_brick_stone",
                    textures.get("bottom").getAsString(), variant + " bottom");
            assertEquals("arcaneresearch:block/" + variant,
                    textures.get("top").getAsString(), variant + " top");
        }
    }

    @Test
    @DisplayName("wand: каждый rod имеет текстуру рукояти, каждый cap - текстуру наконечника")
    void wandRodAndCapTexturesExist() throws IOException {
        String rodSource = source("arcaneresearch/common/items/wands/ItemWandRod.java");
        Matcher matcher = Pattern.compile("ROD_TAGS\\s*=\\s*\\{(.*?)\\};", Pattern.DOTALL)
                .matcher(rodSource);
        assertTrue(matcher.find(), "ROD_TAGS not found");
        List<String> rodTags = new ArrayList<>();
        Matcher tag = Pattern.compile("\"([a-z_]+)\"").matcher(matcher.group(1));
        while (tag.find()) {
            rodTags.add(tag.group(1));
        }
        assertFalse(rodTags.isEmpty(), "no rod tags parsed");
        rodTags.add("wood");
        for (String rodTag : rodTags) {
            String name = rodTag.endsWith("_staff")
                    ? rodTag.substring(0, rodTag.length() - "_staff".length()) : rodTag;
            assertTrue(Files.isRegularFile(texture("wand/rod_" + name)),
                    "missing wand rod texture for " + rodTag + ": rod_" + name + ".png");
        }

        JsonObject capItems = json(ASSETS + "items/wand_cap.json");
        List<String> capTags = new ArrayList<>();
        collectCapModels(capItems, capTags);
        assertFalse(capTags.isEmpty(), "no cap models found");
        for (String capTag : capTags) {
            assertTrue(Files.isRegularFile(texture("wand/cap_" + capTag)),
                    "missing wand cap texture: cap_" + capTag + ".png");
        }
        JsonObject fallbackCap = json(ASSETS + "models/item/wand_cap.json");
        assertEquals("arcaneresearch:item/wand/cap_iron",
                fallbackCap.getAsJsonObject("textures").get("layer0").getAsString());
        assertTrue(Files.isRegularFile(texture("wand/cap_iron")), "missing default cap_iron.png");
    }

    private static void collectCapModels(JsonElement element, List<String> tags) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectCapModels(child, tags);
            }
        } else if (element.isJsonObject()) {
            for (var entry : element.getAsJsonObject().entrySet()) {
                if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                    String value = entry.getValue().getAsString();
                    int idx = value.indexOf("item/wand/cap/cap_");
                    if (idx >= 0) {
                        tags.add(value.substring(idx + "item/wand/cap/cap_".length()));
                    }
                } else {
                    collectCapModels(entry.getValue(), tags);
                }
            }
        }
    }

    @Test
    @DisplayName("жидкости: 26.4 отбрасывает альфу тинта, прозрачность liquid aspect запечена в текстуру")
    void fluidTintAlphaIsBakedIntoTexture() throws IOException {
        String src = source("arcaneresearch/client/ClientFluidModels.java");
        assertTrue(src.contains("FluidTintSources.constant(0xFF440099)"),
                "liquid_death tint must keep the 1.20.1 RGB");
        assertTrue(src.contains("FluidTintSources.constant(0xFFFFCCAA)"),
                "purifying fluid tint must keep the 1.20.1 RGB");
        assertTrue(src.contains("0xFFFFFFFF"));
        assertTrue(src.contains("0xFF000000 | aspect.getColor()"));
        for (String sprite : List.of("block/liquid_aspect_still", "block/liquid_aspect_flow")) {
            BufferedImage image = ImageIO.read(texture(sprite).toFile());
            assertNotNull(image, "unreadable " + sprite);
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    assertEquals(0xCC, image.getRGB(x, y) >>> 24,
                            sprite + " alpha at " + x + "," + y);
                }
            }
        }
    }

    @Test
    @DisplayName("жидкости: bucket-предметы имеют item-определение, модель и текстуру")
    void fluidBucketItemsHaveModels() throws IOException {
        for (String bucket : List.of("bucket_death", "bucket_pure",
                "bucket_flux_goo", "bucket_flux_goo_filled", "bucket_liquid_aspect")) {
            JsonObject item = json(ASSETS + "items/" + bucket + ".json");
            JsonObject definition = item.getAsJsonObject("model");
            if (definition.has("fallback")) {
                definition = definition.getAsJsonObject("fallback");
            }
            String model = definition.get("model").getAsString();
            assertEquals("arcaneresearch:item/" + bucket, model);
            JsonObject baked = json(ASSETS + "models/item/" + bucket + ".json");
            for (var entry : baked.getAsJsonObject("textures").entrySet()) {
                String layer = entry.getValue().getAsString();
                if (!layer.startsWith("arcaneresearch:")) {
                    continue;
                }
                String path = layer.substring("arcaneresearch:".length());
                assertTrue(Files.isRegularFile(RESOURCES.resolve(ASSETS + "textures/" + path + ".png")),
                        bucket + " references missing texture " + layer);
            }
        }
    }

    @Test
    @DisplayName("фиксы рендера: armor по слотам, копия нормали очков, архитектор без глубины")
    void renderFixesStayInPlace() throws IOException {
        String armor = source("arcaneresearch/common/items/armor/ArmorClientExtensions.java");
        assertTrue(armor.contains("getGenericArmorModel"));
        assertTrue(armor.contains("applySlotVisibility"));
        assertTrue(armor.contains("model.head.visible = true"));
        assertTrue(armor.contains("model.hat.visible = true"));
        assertTrue(armor.contains("model.rightLeg.visible = true"));

        String goggles = source("arcaneresearch/client/renderers/entity/GogglesCurioLayer.java");
        assertTrue(goggles.contains("transformedNormal(source, normal.normal())"),
                "goggles normals must be transformed from a copy: the cached OBJ vector is shared");
        assertFalse(goggles.contains("n = mesh.normals.get(idx[2]);"));

        String architect = source("arcaneresearch/client/renderers/ArchitectOverlayRenderer.java");
        assertTrue(architect.contains("WardRenderHelper.renderBlock"));
        assertTrue(architect.contains("additiveTexturedNoCullNoDepth"));
    }
}
