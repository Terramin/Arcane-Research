package arcaneresearch.common.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ведро flux goo: правила перелива квант")
class FluxGooBucketRulesTest {

    private static final int CAPACITY = 8;

    @Test
    @DisplayName("пустое ведро забирает из блока всё, что помещается")
    void emptyBucketCollectsWhatFits() {
        assertEquals(8, FluxGooBucketRules.amountToCollect(0, 8, CAPACITY));
        assertEquals(3, FluxGooBucketRules.amountToCollect(0, 3, CAPACITY));
    }

    @Test
    @DisplayName("ведро забирает не больше, чем осталось места")
    void collectingIsLimitedByBucketSpace() {
        assertEquals(2, FluxGooBucketRules.amountToCollect(6, 5, CAPACITY));
    }

    @Test
    @DisplayName("полное ведро не забирает goo")
    void fullBucketCollectsNothing() {
        assertEquals(0, FluxGooBucketRules.amountToCollect(CAPACITY, 8, CAPACITY));
        assertEquals(0, FluxGooBucketRules.amountToCollect(CAPACITY, 1, CAPACITY));
    }

    @Test
    @DisplayName("пустой блок не отдаёт goo")
    void emptyBlockCollectsNothing() {
        assertEquals(0, FluxGooBucketRules.amountToCollect(0, 0, CAPACITY));
    }

    @Test
    @DisplayName("полное ведро доливает блок до полного")
    void fullBucketPoursIntoBlock() {
        assertEquals(6, FluxGooBucketRules.amountToPour(8, 2, CAPACITY));
    }

    @Test
    @DisplayName("ведро выливает не больше, чем в нём есть")
    void pouringIsLimitedByBucketContent() {
        assertEquals(4, FluxGooBucketRules.amountToPour(5, 4, CAPACITY));
        assertEquals(1, FluxGooBucketRules.amountToPour(1, 7, CAPACITY));
    }

    @Test
    @DisplayName("пустое ведро ничего не выливает")
    void emptyBucketPoursNothing() {
        assertEquals(0, FluxGooBucketRules.amountToPour(0, 4, CAPACITY));
    }

    @Test
    @DisplayName("полный блок не принимает goo")
    void fullBlockAcceptsNothing() {
        assertEquals(0, FluxGooBucketRules.amountToPour(5, CAPACITY, CAPACITY));
    }

    @Test
    @DisplayName("при месте и в ведре, и в блоке возможны оба направления, сбор приоритетнее")
    void partialBucketAndBlockSupportBothDirections() {
        assertEquals(4, FluxGooBucketRules.amountToCollect(3, 4, CAPACITY));
        assertEquals(3, FluxGooBucketRules.amountToPour(3, 4, CAPACITY));
    }

    @Test
    @DisplayName("обычный клик сначала собирает")
    void normalClickCollectsFirst() {
        FluxGooBucketRules.Transfer transfer = FluxGooBucketRules.planTransfer(3, 4, CAPACITY, false);
        assertEquals(4, transfer.collected());
        assertEquals(0, transfer.poured());
    }

    @Test
    @DisplayName("шифт-клик сначала выливает")
    void shiftClickPoursFirst() {
        FluxGooBucketRules.Transfer transfer = FluxGooBucketRules.planTransfer(3, 4, CAPACITY, true);
        assertEquals(0, transfer.collected());
        assertEquals(3, transfer.poured());
    }

    @Test
    @DisplayName("шифт-клик собирает, если вылить некуда")
    void shiftClickFallsBackToCollecting() {
        FluxGooBucketRules.Transfer transfer =
                FluxGooBucketRules.planTransfer(3, CAPACITY, CAPACITY, true);
        assertEquals(5, transfer.collected());
        assertEquals(0, transfer.poured());
    }

    @Test
    @DisplayName("обычный клик выливает, когда ведро полное")
    void normalClickPoursWhenBucketIsFull() {
        FluxGooBucketRules.Transfer transfer = FluxGooBucketRules.planTransfer(CAPACITY, 2, CAPACITY, false);
        assertEquals(0, transfer.collected());
        assertEquals(6, transfer.poured());
    }

    @Test
    @DisplayName("шифт-клик с пустым ведром всё равно собирает")
    void shiftClickWithEmptyBucketCollects() {
        FluxGooBucketRules.Transfer transfer = FluxGooBucketRules.planTransfer(0, 5, CAPACITY, true);
        assertEquals(5, transfer.collected());
        assertEquals(0, transfer.poured());
    }

    @Test
    @DisplayName("клик по полному блоку с полным ведром ничего не делает")
    void nothingMovesWhenBothAreFull() {
        assertTrue(FluxGooBucketRules.planTransfer(CAPACITY, CAPACITY, CAPACITY, false).isEmpty());
        assertTrue(FluxGooBucketRules.planTransfer(CAPACITY, CAPACITY, CAPACITY, true).isEmpty());
    }

    @Test
    @DisplayName("клик по пустому блоку с пустым ведром ничего не делает")
    void nothingMovesWhenBothAreEmpty() {
        assertTrue(FluxGooBucketRules.planTransfer(0, 0, CAPACITY, false).isEmpty());
        assertTrue(FluxGooBucketRules.planTransfer(0, 0, CAPACITY, true).isEmpty());
    }

    @Test
    @DisplayName("ни одно направление не выходит за пределы ёмкостей")
    void transfersNeverOverflow() {
        for (int bucket = 0; bucket <= CAPACITY; bucket++) {
            for (int block = 0; block <= CAPACITY; block++) {
                int collect = FluxGooBucketRules.amountToCollect(bucket, block, CAPACITY);
                int pour = FluxGooBucketRules.amountToPour(bucket, block, CAPACITY);
                assertTrue(bucket + collect <= CAPACITY);
                assertTrue(block - collect >= 0);
                assertTrue(bucket - pour >= 0);
                assertTrue(block + pour <= CAPACITY);
            }
        }
    }
}
