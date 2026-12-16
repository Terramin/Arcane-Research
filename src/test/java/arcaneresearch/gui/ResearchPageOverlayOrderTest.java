package arcaneresearch.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

 







@DisplayName("Таумономикон: стрелка возврата поверх превью крафта")
class ResearchPageOverlayOrderTest {

    private static final String PAGE = GuiSources.compact(
            GuiSources.source("arcaneresearch/client/gui/screens", "ResearchPageScreen"));

    @Test
    @DisplayName("Стрелка возврата рисуется после превью крафта")
    void returnArrowIsDrawnAfterRecipeModal() {
        int modal = PAGE.indexOf("drawRecipeModal(graphics, mouseX, mouseY)");
        int arrow = PAGE.indexOf("drawScaledBlit(graphics, sw + 118, sh + 190, 38, 202, 20, 12, bob)");

        assertTrue(modal >= 0, "recipe preview must be drawn from render()");
        assertTrue(arrow >= 0, "return arrow must be drawn from render()");
        assertTrue(arrow > modal,
                "the return arrow must be drawn after the recipe preview, otherwise the paper hides it");
    }
}
