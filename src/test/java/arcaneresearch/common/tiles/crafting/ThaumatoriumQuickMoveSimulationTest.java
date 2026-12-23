package arcaneresearch.common.tiles.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import arcaneresearch.testutil.TestGame;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * In-game simulation of the alchemy furnace quick move: the real
 * {@link AbstractContainerMenu#moveItemStackTo} is driven over the ranges returned by
 * {@link ThaumatoriumRules#moveAttempts}, exactly like {@code ThaumatoriumMenu.quickMoveStack}.
 */
@DisplayName("Alchemy furnace: quick move simulation")
class ThaumatoriumQuickMoveSimulationTest {

    private static final int TOTAL_SLOTS = 37; // catalyst + 27 main inventory + 9 hotbar
    private static final int SOURCE_SLOT = 28; // first hotbar slot

    private static Item sourceItem;
    private static Item fillerItem;

    @BeforeAll
    static void setUp() {
        TestGame.ensureBootstrapped();
        // Item components are normally bound while a datapack loads.
        DataComponentMap stackable = DataComponentMap.builder()
                .set(DataComponents.MAX_STACK_SIZE, 64)
                .build();
        Items.STONE.builtInRegistryHolder().bindComponents(stackable);
        Items.DIRT.builtInRegistryHolder().bindComponents(stackable);
        sourceItem = Items.STONE;
        fillerItem = Items.DIRT;
    }

    @Test
    @DisplayName("every range is in bounds and excludes the source slot")
    void rangesNeverContainTheSourceSlot() {
        for (int slot = 0; slot < TOTAL_SLOTS; slot++) {
            int[][] ranges = ThaumatoriumRules.moveAttempts(slot, TOTAL_SLOTS);
            assertTrue(ranges.length > 0, "no attempts for slot " + slot);
            for (int[] range : ranges) {
                assertTrue(range[0] >= 0 && range[0] < range[1] && range[1] <= TOTAL_SLOTS,
                        "invalid range [" + range[0] + "," + range[1] + ") for slot " + slot);
                assertFalse(slot >= range[0] && slot < range[1],
                        "range [" + range[0] + "," + range[1] + ") contains the source slot " + slot);
            }
        }
    }

    @Test
    @DisplayName("shift-clicking a hotbar stack with a full inventory must not double it")
    void hotbarShiftClickDoesNotDuplicate() {
        ArrayContainer container = new ArrayContainer(TOTAL_SLOTS);
        TestMenu menu = new TestMenu();
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            menu.add(new Slot(container, i, 0, 0, Slot.Section.CONTAINER));
        }

        // Catalyst and main inventory are full of another item, so no legitimate
        // destination accepts the hotbar stack: only a source-inclusive range can
        // "move" something.
        for (int i = 0; i < SOURCE_SLOT; i++) {
            container.setItem(i, new ItemStack(fillerItem, 64));
        }
        for (int i = SOURCE_SLOT + 1; i < TOTAL_SLOTS; i++) {
            container.setItem(i, new ItemStack(fillerItem, 64));
        }
        ItemStack source = new ItemStack(sourceItem, 16);
        container.setItem(SOURCE_SLOT, source);

        for (int[] range : ThaumatoriumRules.moveAttempts(SOURCE_SLOT, TOTAL_SLOTS)) {
            if (menu.move(source, range[0], range[1])) {
                break;
            }
        }

        assertEquals(16, container.getItem(SOURCE_SLOT).getCount(),
                "the source stack must never be merged into itself");
        int found = 0;
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            if (container.getItem(i).getItem() == sourceItem) {
                found += container.getItem(i).getCount();
            }
        }
        assertEquals(16, found, "shift-click must not create items");
    }

    private static final class TestMenu extends AbstractContainerMenu {
        TestMenu() {
            super(null, 0);
        }

        void add(Slot slot) {
            addSlot(slot);
        }

        boolean move(ItemStack stack, int start, int end) {
            return moveItemStackTo(stack, start, end, false);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class ArrayContainer implements Container {
        private final ItemStack[] items;

        ArrayContainer(int size) {
            items = new ItemStack[size];
            Arrays.fill(items, ItemStack.EMPTY);
        }

        @Override
        public int getContainerSize() {
            return items.length;
        }

        @Override
        public boolean isEmpty() {
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) return false;
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot >= 0 && slot < items.length ? items[slot] : ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty() || amount <= 0) return ItemStack.EMPTY;
            ItemStack removed = stack.split(amount);
            if (stack.isEmpty()) items[slot] = ItemStack.EMPTY;
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = getItem(slot);
            items[slot] = ItemStack.EMPTY;
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            items[slot] = stack;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            Arrays.fill(items, ItemStack.EMPTY);
        }
    }
}
