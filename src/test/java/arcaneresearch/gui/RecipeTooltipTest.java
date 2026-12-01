package arcaneresearch.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Source-level regression tests for Thaumonomicon recipe-page tooltips.
 * <p>
 * {@code RecipeRenderer} renders item tooltips on hover, but its
 * {@code checkItemTooltip} suppresses them while a recipe modal is open
 * ({@code modalOpen}) unless {@code allowWithPagePopup} is set. The recipe page
 * must opt in, otherwise hovering an item on the recipe page shows nothing.
 */
@DisplayName("Таумономикон: тултип предмета при наведении на странице рецепта")
class RecipeTooltipTest {

    private static final String PAGE = GuiSources.compact(
            GuiSources.source("arcaneresearch/client/gui/screens", "ResearchPageScreen"));
    private static final String RENDERER = GuiSources.compact(
            GuiSources.source("arcaneresearch/client/gui", "RecipeRenderer"));

    private static String drawRecipeModal() {
        int from = PAGE.indexOf("private List<net.minecraft.network.chat.Component> drawRecipeModal");
        int to = PAGE.indexOf("private List<net.minecraft.network.chat.Component> drawBookmarks", from);
        return PAGE.substring(from, to);
    }

    @Test
    @DisplayName("Страница рецепта включает RecipeRenderer.allowWithPagePopup на время отрисовки")
    void recipeModalAllowsTooltipPopups() {
        String modal = drawRecipeModal();
        int enabled = modal.indexOf("RecipeRenderer.allowWithPagePopup = true;");
        int rendered = modal.indexOf("RecipeRenderer.renderRecipeObject(");
        assertTrue(enabled >= 0, "recipe page must enable RecipeRenderer.allowWithPagePopup");
        assertTrue(rendered > enabled, "popups must be allowed before rendering recipe items");
    }

    @Test
    @DisplayName("Флаг всегда сбрасывается в finally")
    void recipeModalRestoresPopupFlag() {
        String modal = drawRecipeModal();
        assertTrue(modal.contains("finally"), "flag reset must be in finally");
        assertTrue(modal.contains("RecipeRenderer.allowWithPagePopup = prevRecipePopup;"),
                "recipe page must restore previous popup flag");
    }

    @Test
    @DisplayName("RecipeRenderer выдаёт тултип предмета при наведении")
    void rendererProducesItemTooltipOnHover() {
        assertTrue(RENDERER.contains("if (modalOpen && !allowWithPagePopup) return null;"),
                "tooltips are suppressed under a modal unless allowWithPagePopup");
        assertTrue(RENDERER.contains("stack.getTooltipLines("),
                "hovered item must produce its full tooltip lines");
        assertTrue(RENDERER.contains("mouseX >= itemX && mouseX < itemX + ITEM_SIZE"),
                "hover must be detected within the 16x16 item");
    }

    @Test
    @DisplayName("Тултип отрисовывается через GuiGraphics.renderTooltip")
    void tooltipIsRendered() {
        assertTrue(PAGE.contains("graphics.renderTooltip(font, tooltip, java.util.Optional.empty(), mouseX, mouseY)"),
                "collected tooltip must be rendered");
    }
}
