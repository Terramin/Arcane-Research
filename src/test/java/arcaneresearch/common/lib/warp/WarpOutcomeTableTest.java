package arcaneresearch.common.lib.warp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Warp: таблица исходов и масштабирование")
class WarpOutcomeTableTest {

    @Test
    @DisplayName("стандартная таблица покрывает все силы 1..MAX без дыр")
    void standardTableHasNoGaps() {
        WarpOutcomeTable table = WarpOutcomes.standard();
        for (int strength = 1; strength <= 1000; ++strength) {
            assertTrue(table.select(strength).isPresent(), "no outcome for strength " + strength);
        }
        assertFalse(table.select(0).isPresent());
        assertFalse(table.select(-10).isPresent());
    }

    @Test
    @DisplayName("пересекающиеся диапазоны запрещены")
    void overlappingBandsAreRejected() {
        WarpOutcomeTable.Builder builder = WarpOutcomeTable.builder()
                .band(1, 4, (player, roll) -> {
                })
                .band(4, 8, (player, roll) -> {
                });
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("диапазоны включают обе границы")
    void bandsAreInclusive() {
        WarpOutcomeTable table = WarpOutcomeTable.builder()
                .band(10, 20, (player, roll) -> {
                })
                .build();
        assertFalse(table.select(9).isPresent());
        assertTrue(table.select(10).isPresent());
        assertTrue(table.select(20).isPresent());
        assertFalse(table.select(21).isPresent());
    }

    @Test
    @DisplayName("амплификатор и длительность масштабируются как в 1.12.2")
    void rollScaling() {
        WarpRoll roll = new WarpRoll(30, 50, 2);
        assertEquals(3, roll.amplifier());
        assertEquals(500, roll.scaledTicks(10, 32000));
        assertEquals(2000, roll.scaledTicks(40, 6000));

        WarpRoll weak = new WarpRoll(1, 10, 0);
        assertEquals(0, weak.amplifier());
        assertEquals(100, weak.scaledTicks(10, 32000));
    }
}
