package arcaneresearch.common.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.common.items.casters.ItemFocusPouch;
import arcaneresearch.testutil.TestGame;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Focus pouch menu: blocked hotbar slot and content write-back")
class FocusPouchMenuLogicTest {

    private static final Path JAVA = Path.of(System.getProperty(
            "arcaneresearch.resources.dir", "src/main/resources")).getParent().resolve("java");

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
        // Item components are normally bound while a datapack loads; the plain JUnit
        // runtime has to provide them before an ItemStack can be created.
        Items.STONE.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        Items.DIRT.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    @Test
    @DisplayName("main-hand pouch blocks the selected hotbar slot")
    void mainHandPouchBlocksSelectedSlot() {
        for (int selected = 0; selected < 9; selected++) {
            assertEquals(selected, FocusPouchMenu.blockedHotbarIndex(InteractionHand.MAIN_HAND, selected),
                    "selected hotbar index " + selected);
        }
    }

    @Test
    @DisplayName("off-hand pouch blocks no hotbar slot")
    void offHandPouchBlocksNothing() {
        for (int selected = 0; selected < 9; selected++) {
            assertEquals(-1, FocusPouchMenu.blockedHotbarIndex(InteractionHand.OFF_HAND, selected),
                    "selected hotbar index " + selected);
        }
    }

    @Test
    @DisplayName("the screen derives its blocked slot from the helper")
    void screenUsesTheHelper() throws Exception {
        String source = Files.readString(
                JAVA.resolve("arcaneresearch/client/gui/screens/FocusPouchScreen.java"));
        assertTrue(source.contains("FocusPouchMenu.blockedHotbarIndex(menu.getHand()"),
                "FocusPouchScreen must not assume the pouch is in the main hand");
    }

    @Test
    @DisplayName("contents are written back even when the pouch left the hand")
    void contentsSavedWhenPouchLeftTheHand() {
        ItemFocusPouch pouchItem = allocate(ItemFocusPouch.class);
        ItemStack pouch = new ItemStack(Items.STONE);
        ItemStack inHand = new ItemStack(Items.STONE);
        NonNullList<ItemStack> contents = NonNullList.withSize(FocusPouchMenu.POUCH_SIZE, ItemStack.EMPTY);
        contents.set(3, new ItemStack(Items.DIRT));

        boolean stillHeld = FocusPouchMenu.savePouchContents(
                pouchItem, pouch, contents, inHand, RegistryAccess.EMPTY);

        assertFalse(stillHeld, "a pouch that left the hand must not be put back");
        ItemStack saved = pouchItem.getInventory(pouch, RegistryAccess.EMPTY).get(3);
        assertFalse(saved.isEmpty(), "contents must be saved to the pouch even when it is no longer held");
        assertEquals(Items.DIRT, saved.getItem());
    }

    @Test
    @DisplayName("contents are written back and the held stack refreshed")
    void contentsSavedWhenPouchStillInHand() {
        ItemFocusPouch pouchItem = allocate(ItemFocusPouch.class);
        ItemStack pouch = new ItemStack(Items.STONE);
        NonNullList<ItemStack> contents = NonNullList.withSize(FocusPouchMenu.POUCH_SIZE, ItemStack.EMPTY);
        contents.set(0, new ItemStack(Items.DIRT));

        boolean stillHeld = FocusPouchMenu.savePouchContents(
                pouchItem, pouch, contents, pouch, RegistryAccess.EMPTY);

        assertTrue(stillHeld, "an unchanged held pouch must be refreshed");
        ItemStack saved = pouchItem.getInventory(pouch, RegistryAccess.EMPTY).get(0);
        assertFalse(saved.isEmpty());
        assertEquals(Items.DIRT, saved.getItem());
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field field = unsafeClass.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            Object unsafe = field.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (T) allocateInstance.invoke(unsafe, type);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot allocate " + type.getName(), e);
        }
    }
}
