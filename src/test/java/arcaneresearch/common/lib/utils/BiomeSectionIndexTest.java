package arcaneresearch.common.lib.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Биомы 1.20.1: 4x4x4 квартовые ячейки внутри 16-блочного среза")
class BiomeSectionIndexTest {

    @Test
    @DisplayName("каждые 4 блока оси попадают в одну квартовую ячейку")
    void fourBlocksShareOneQuartCell() {
        for (int cell = 0; cell < 4; cell++) {
            for (int block = cell * 4; block < cell * 4 + 4; block++) {
                assertEquals(cell, BiomeSectionIndex.quartIndex(block), "block " + block);
            }
        }
    }

    @Test
    @DisplayName("координаты за границей среза заворачиваются через &15")
    void coordinatesWrapAtSectionBoundaries() {
        assertEquals(0, BiomeSectionIndex.quartIndex(16));
        assertEquals(1, BiomeSectionIndex.quartIndex(20));
        assertEquals(3, BiomeSectionIndex.quartIndex(-1));
        assertEquals(0, BiomeSectionIndex.quartIndex(-16));
        assertEquals(3, BiomeSectionIndex.quartIndex(-17));
    }

    @Test
    @DisplayName("срез 16x16x16 покрыт ровно 64 квартовыми ячейками")
    void oneSectionHasSixtyFourCells() {
        Set<Integer> cells = new HashSet<>();
        for (int y = 0; y < 4; y++) {
            for (int z = 0; z < 4; z++) {
                for (int x = 0; x < 4; x++) {
                    cells.add((y << 4) | (z << 2) | x);
                }
            }
        }
        assertEquals(64, cells.size());
    }
}
