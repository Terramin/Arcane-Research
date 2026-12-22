package arcaneresearch.common.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Focus pouch menu: player inventory slots use INVENTORY/HOTBAR sections")
class FocusPouchMenuSectionTest {

    private static final Path JAVA = Path.of(System.getProperty(
            "arcaneresearch.resources.dir", "src/main/resources")).getParent().resolve("java");

    @Test
    @DisplayName("hotbar indices 0-8 map to HOTBAR")
    void hotbarSlots() {
        for (int index = 0; index < 9; index++) {
            assertEquals(Slot.Section.HOTBAR, FocusPouchMenu.sectionForPlayerSlot(index),
                    "inventory index " + index);
        }
    }

    @Test
    @DisplayName("main inventory indices 9-35 map to INVENTORY")
    void mainInventorySlots() {
        for (int index = 9; index < 36; index++) {
            assertEquals(Slot.Section.INVENTORY, FocusPouchMenu.sectionForPlayerSlot(index),
                    "inventory index " + index);
        }
    }

    @Test
    @DisplayName("player slots are never CONTAINER")
    void playerSlotsAreNotContainer() {
        for (int index = 0; index < 36; index++) {
            assertNotEquals(Slot.Section.CONTAINER, FocusPouchMenu.sectionForPlayerSlot(index),
                    "inventory index " + index);
        }
    }

    @Test
    @DisplayName("the menu wires player slots through the helper")
    void menuUsesTheHelper() throws IOException {
        String source = Files.readString(
                JAVA.resolve("arcaneresearch/common/menu/FocusPouchMenu.java"));
        assertTrue(source.contains("sectionForPlayerSlot(inventoryIndex)"));
        assertTrue(source.contains("sectionForPlayerSlot(col)"));
        assertFalse(source.contains("Slot.Section.CONTAINER"));
    }
}
