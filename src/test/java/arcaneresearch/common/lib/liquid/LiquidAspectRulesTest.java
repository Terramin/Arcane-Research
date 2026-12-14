package arcaneresearch.common.lib.liquid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Жидкий аспект: ёмкости, перелив и испарение")
class LiquidAspectRulesTest {

    @Test
    @DisplayName("ведро вмещает 20 аспектов, блок — 20 уровней")
    void capacities() {
        assertEquals(20, LiquidAspectRules.BUCKET_CAPACITY);
        assertEquals(20, LiquidAspectRules.BLOCK_CAPACITY);
        assertEquals(1, LiquidAspectRules.blocksPerBucket());
    }

    @Test
    @DisplayName("пустое ведро забирает из блока всё, что помещается")
    void emptyBucketCollectsWhatFits() {
        assertEquals(20, LiquidAspectRules.amountToCollect(0, 20));
        assertEquals(3, LiquidAspectRules.amountToCollect(0, 3));
    }

    @Test
    @DisplayName("ведро забирает не больше, чем осталось места")
    void collectingIsLimitedByBucketSpace() {
        assertEquals(5, LiquidAspectRules.amountToCollect(15, 20));
    }

    @Test
    @DisplayName("полное ведро не забирает аспекты")
    void fullBucketCollectsNothing() {
        assertEquals(0, LiquidAspectRules.amountToCollect(20, 20));
    }

    @Test
    @DisplayName("полное ведро доливает блок до полного")
    void fullBucketPoursIntoBlock() {
        assertEquals(16, LiquidAspectRules.amountToPour(20, 4));
    }

    @Test
    @DisplayName("ведро выливает не больше, чем в нём есть")
    void pouringIsLimitedByBucketContent() {
        assertEquals(4, LiquidAspectRules.amountToPour(4, 0));
    }

    @Test
    @DisplayName("в полный блок ничего не вылить")
    void fullBlockTakesNothing() {
        assertEquals(0, LiquidAspectRules.amountToPour(20, 20));
    }

    @Test
    @DisplayName("обычный клик сначала забирает, shift — сначала выливает")
    void transferPriorities() {
        LiquidAspectRules.Transfer collect = LiquidAspectRules.planTransfer(0, 20, false);
        assertEquals(20, collect.collected());
        assertEquals(0, collect.poured());

        LiquidAspectRules.Transfer pour = LiquidAspectRules.planTransfer(10, 0, true);
        assertEquals(0, pour.collected());
        assertEquals(10, pour.poured());
    }

    @Test
    @DisplayName("если выливать некуда, shift всё равно забирает")
    void shiftFallsBackToCollecting() {
        LiquidAspectRules.Transfer transfer = LiquidAspectRules.planTransfer(0, 20, true);
        assertEquals(20, transfer.collected());
        assertEquals(0, transfer.poured());
    }

    @Test
    @DisplayName("ничего не двигается, когда обе ёмкости пусты или полны")
    void nothingToTransfer() {
        assertTrue(LiquidAspectRules.planTransfer(0, 0, false).isEmpty());
        assertTrue(LiquidAspectRules.planTransfer(20, 20, true).isEmpty());
    }

    @Test
    @DisplayName("испарение: один аспект раз в 7200 тиков")
    void evaporation() {
        assertEquals(0, LiquidAspectRules.evaporated(7199));
        assertEquals(1, LiquidAspectRules.evaporated(7200));
        assertEquals(2, LiquidAspectRules.evaporated(14400));
        assertEquals(1, LiquidAspectRules.evaporationRemainder(7201));
        assertEquals(0, LiquidAspectRules.evaporationRemainder(14400));
    }

    @Test
    @DisplayName("смешивание сохраняет количество и не переполняет блоки")
    void mixingPreservesAmount() {
        LiquidAspectRules.Mix full = LiquidAspectRules.mixAmounts(20, 20);
        assertEquals(20, full.first());
        assertEquals(20, full.second());

        LiquidAspectRules.Mix uneven = LiquidAspectRules.mixAmounts(9, 4);
        assertEquals(13, uneven.first() + uneven.second());
        assertEquals(7, uneven.first());
        assertEquals(6, uneven.second());

        LiquidAspectRules.Mix minimal = LiquidAspectRules.mixAmounts(1, 1);
        assertEquals(1, minimal.first());
        assertEquals(1, minimal.second());
    }
}
