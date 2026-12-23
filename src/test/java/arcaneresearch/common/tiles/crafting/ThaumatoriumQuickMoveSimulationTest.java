package arcaneresearch.common.tiles.crafting;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Quick-move range invariants for the alchemy furnace menu (37 slots: catalyst,
 * 27 main inventory, 9 hotbar).
 *
 * <p>{@code moveItemStackTo} merges a stack into any slot of the given range that
 * already holds the same item. If the range contains the source slot itself, the
 * stack is merged into itself and its count doubles, so no range may ever contain
 * the source slot.</p>
 */
@DisplayName("Alchemy furnace: quick move never targets the source slot")
class ThaumatoriumQuickMoveSimulationTest {

    private static final int TOTAL_SLOTS = 37; // catalyst + 27 main inventory + 9 hotbar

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
}
