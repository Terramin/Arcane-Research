package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Свиток портала: регистрация и ресурсы")
class PortalScrollResourcesTest {

    private static final String ITEM_ID = "portal_scroll";
    private static final String ITEM_DEFINITION = "assets/arcaneresearch/items/portal_scroll.json";
    private static final String ITEM_MODEL = "assets/arcaneresearch/models/item/portal_scroll.json";
    private static final String ITEM_TEXTURE = "assets/arcaneresearch/textures/item/portal_scroll.png";
    private static final String RECIPE = "data/arcaneresearch/recipe/arcane_workbench/portal_scroll.json";
    private static final String RESEARCH = "assets/arcaneresearch/research/artifice.json";

    @Test
    void itemIsRegisteredInCodeCreativeTabAndLore() throws IOException {
        String items = source("arcaneresearch/init/ModItems.java");
        assertTrue(items.contains("import arcaneresearch.common.items.misc.ItemPortalScroll;"));
        assertTrue(items.contains("\"" + ITEM_ID + "\", ItemPortalScroll::new"),
                "portal scroll is not registered in ModItems");

        assertTrue(source("arcaneresearch/init/ModCreativeTabs.java").contains("ModItems.PORTAL_SCROLL.get()"),
                "portal scroll is missing from the creative tab");
        assertTrue(source("arcaneresearch/init/ModLore.java").contains("ModItems.PORTAL_SCROLL.get()"),
                "portal scroll is missing from the lore registry");
    }

    @Test
    void itemDefinitionModelAndTextureAreWired() throws IOException {
        JsonObject definition = ResourceFiles.readJson(ITEM_DEFINITION).getAsJsonObject();
        JsonObject model = definition.getAsJsonObject("model");
        assertEquals("minecraft:model", model.get("type").getAsString());
        assertEquals("arcaneresearch:item/portal_scroll", model.get("model").getAsString());

        JsonObject itemModel = ResourceFiles.readJson(ITEM_MODEL).getAsJsonObject();
        assertEquals("item/generated", itemModel.get("parent").getAsString());
        assertEquals("arcaneresearch:item/portal_scroll",
                itemModel.getAsJsonObject("textures").get("layer0").getAsString());

        BufferedImage texture = ImageIO.read(ResourceFiles.file(ITEM_TEXTURE).toFile());
        assertEquals(16, texture.getWidth());
        assertEquals(16, texture.getHeight());
        boolean visible = false;
        for (int y = 0; y < texture.getHeight() && !visible; y++) {
            for (int x = 0; x < texture.getWidth(); x++) {
                if ((texture.getRGB(x, y) >>> 24) != 0) {
                    visible = true;
                    break;
                }
            }
        }
        assertTrue(visible, "portal scroll texture is fully transparent");
    }

    @Test
    void workbenchRecipeCraftsTheScrollForItsResearch() {
        JsonObject recipe = ResourceFiles.readJson(RECIPE).getAsJsonObject();
        assertEquals("arcaneresearch:arcane_workbench_shaped", recipe.get("type").getAsString());
        assertEquals("PORTALSCROLL", recipe.get("research").getAsString());
        assertTrue(recipe.get("vis").getAsInt() > 0);
        assertEquals("arcaneresearch:" + ITEM_ID,
                recipe.getAsJsonObject("result").get("item").getAsString());
    }

    @Test
    void researchEntryShowsTheScrollAndGrantsTheRecipe() {
        JsonObject entry = null;
        for (JsonElement element : ResourceFiles.readJson(RESEARCH).getAsJsonObject()
                .getAsJsonArray("entries")) {
            JsonObject candidate = element.getAsJsonObject();
            if ("PORTALSCROLL".equals(candidate.get("key").getAsString())) {
                entry = candidate;
                break;
            }
        }
        assertTrue(entry != null, "PORTALSCROLL research entry is missing");
        assertEquals("arcaneresearch:" + ITEM_ID,
                entry.getAsJsonArray("icons").get(0).getAsString());
        assertTrue(entry.getAsJsonArray("stages").toString()
                        .contains("arcaneresearch:arcane_workbench/" + ITEM_ID),
                "research entry does not grant the scroll recipe");
    }

    @Test
    void nameTooltipAndLoreAreTranslatedInBothPrimaryLanguages() {
        for (String language : new String[]{"en_us", "ru_ru"}) {
            JsonObject lang = ResourceFiles.readJson("assets/arcaneresearch/lang/" + language + ".json")
                    .getAsJsonObject();
            for (String key : new String[]{
                    "item.arcaneresearch.portal_scroll",
                    "lore.arcaneresearch.portal_scroll",
                    "key.arcaneresearch.scroll.teleport",
                    "key.arcaneresearch.scroll.dimension",
                    "key.arcaneresearch.scroll.not_set"}) {
                assertTrue(lang.has(key), language + ": missing " + key);
            }
        }
    }

    private static String source(String relativePath) throws IOException {
        Path file = ResourceFiles.javaRoot().resolve(relativePath);
        return Files.readString(file, StandardCharsets.UTF_8);
    }
}
