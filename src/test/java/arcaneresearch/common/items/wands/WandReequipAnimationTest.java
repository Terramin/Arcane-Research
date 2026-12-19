package arcaneresearch.common.items.wands;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Held items keep their hand pose when only stack data changes")
class WandReequipAnimationTest {

    private static String source(String relative) throws IOException {
        return Files.readString(Path.of("src", "main", "java", relative), StandardCharsets.UTF_8)
                .replaceAll("\\s+", " ");
    }

    @Test
    @DisplayName("wand never restarts the re-equip animation on data sync")
    void wandSuppressesReequipAnimation() throws IOException {
        String src = source("arcaneresearch/common/items/wands/ItemWand.java");
        assertTrue(src.contains(
                "public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }"));
    }

    @Test
    @DisplayName("elemental sword only re-equips on slot change or different item")
    void swordReequipsOnlyOnRealChange() throws IOException {
        String src = source("arcaneresearch/common/items/tools/elemental/ElementalSwordItem.java");
        assertTrue(src.contains(
                "return slotChanged || !ItemStack.isSameItem(oldStack, newStack);"));
    }
}
