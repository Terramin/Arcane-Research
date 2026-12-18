package arcaneresearch.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Затемнение фона меню")
class MenuBackgroundDimTest {

    private static final List<String> SCREEN_PACKAGES = List.of(
            "arcaneresearch/client/gui/screens",
            "arcaneresearch/discovered/client");

    @Test
    @DisplayName("Контейнерные экраны затемняют мир через super.extractBackground")
    void containerScreensDelegateToSuper() {
        int checked = 0;
        for (String packagePath : SCREEN_PACKAGES) {
            for (String name : GuiSources.javaNames(packagePath)) {
                String source = GuiSources.compact(GuiSources.source(packagePath, name));
                if (!source.contains("extends AbstractContainerScreen") || !source.contains("extractBackground")) {
                    continue;
                }
                checked++;
                assertTrue(source.contains("super.extractBackground(graphics)"),
                        name + " must call super.extractBackground");
                assertFalse(source.contains("renderBackground("),
                        name + " must not dim twice through renderBackground");
            }
        }
        assertTrue(checked > 0, "no container screens were checked");
    }

    @Test
    @DisplayName("Обычные экраны в мире используют прозрачное затемнение, как в 1.20.1")
    void plainScreensUseInGameBackground() {
        int checked = 0;
        for (String packagePath : SCREEN_PACKAGES) {
            for (String name : GuiSources.javaNames(packagePath)) {
                String source = GuiSources.compact(GuiSources.source(packagePath, name));
                if (!source.contains("extends Screen {")) {
                    continue;
                }
                checked++;
                assertTrue(source.contains("public boolean isInGameUi()"),
                        name + " must report the in-game UI so the world behind it is dimmed");
                assertTrue(source.contains("minecraft.level != null"),
                        name + " must dim only when a world is present");
            }
        }
        assertTrue(checked > 0, "no plain screens were checked");
    }
}
