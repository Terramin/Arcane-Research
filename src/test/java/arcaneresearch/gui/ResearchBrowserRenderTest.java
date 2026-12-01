package arcaneresearch.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Source-level regression tests for the Thaumonomicon map renderer. Vanilla
 * Thaumcraft layered the map with GL depth (z = 0..3 for arrows, z = -80 for
 * category icons) and masked everything outside the canvas with a frame drawn
 * last. GuiGraphics renders screens without a depth buffer, so the port must
 * reproduce that with draw order and an explicit scissor.
 */
@DisplayName("Рендер карты исследований: глубина и границы полотна")
class ResearchBrowserRenderTest {

    private static final String SOURCE = GuiSources.compact(
            GuiSources.source("arcaneresearch/client/gui/screens", "ResearchBrowserScreen"));

    @Test
    @DisplayName("Содержимое карты обрезается по границам полотна")
    void contentIsScissoredToCanvas() {
        String scissor = "graphics.enableScissor(startX, startY, startX + screenX, startY + screenY)";
        int enabled = SOURCE.indexOf(scissor);
        int content = SOURCE.indexOf("renderResearchContent(graphics, mouseX, mouseY, locX, locY)");
        int disabled = SOURCE.indexOf("graphics.disableScissor()");

        assertTrue(enabled >= 0, "render() must clip the map to the canvas");
        assertTrue(content > enabled, "scissor must be enabled before rendering content");
        assertTrue(disabled > content, "scissor must be disabled only after content is flushed");
    }

    @Test
    @DisplayName("Слои линий рисуются в порядке оригинального zLevel")
    void connectionsAreDrawnInDepthOrder() {
        int dim = SOURCE.indexOf("drawConnections(graphics, locX, locY, 0);");
        int icons = SOURCE.indexOf("drawIcons(graphics, mouseX, mouseY, locX, locY);");
        int bright = SOURCE.indexOf("for (int pass = 1; pass <= 3; pass++)");

        assertTrue(dim >= 0, "dim (z=0) connections must be a separate pass");
        assertTrue(icons > dim, "icons must be drawn over z=0 connections, as in the original");
        assertTrue(bright > icons, "bright connections (z=1..3) must be drawn over icons");
    }

    @Test
    @DisplayName("Иконка вкладки рисуется поверх плашки (аналог z=-80 из оригинала)")
    void tabIconIsDrawnOverPlaque() {
        int body = SOURCE.indexOf("private class CategoryButton");
        String widget = SOURCE.substring(body, SOURCE.indexOf("private boolean[] getCategoryFlags", body));
        int frame = widget.indexOf("graphics.blit(TEXTURE, getX() - 3");
        int icon = widget.indexOf("drawFullTexture(graphics, category.icon");

        assertTrue(frame >= 0 && icon > frame,
                "the 16x16 icon must be drawn over the opaque 22x22 plaque, "
                        + "as the z=-80 quad was in the original");
    }

    @Test
    @DisplayName("Мёртвый сдвиг по Z удалён")
    void noDeadZTranslation() {
        assertFalse(SOURCE.contains("pose().translate(0, 0, zMod)"),
                "translate(0, 0, zMod) does nothing with GuiGraphics depth test off");
    }

    @Test
    @DisplayName("Неизвестный родитель по || использует слой 2, а не 3")
    void alternativeParentUsesLayerTwo() {
        int from = SOURCE.indexOf("private void drawParentLine");
        int to = SOURCE.indexOf("private void drawLine", from);
        String method = SOURCE.substring(from, to);

        assertTrue(method.contains("pass == 3 && knowsParent") && method.contains("3.0f, true"),
                "known parent must stay on layer 3");
        assertTrue(method.contains("pass == 2 && isVisible(parent)") && method.contains("2.0f, true"),
                "unknown-but-visible parent must be on layer 2");
    }
}
