package arcaneresearch.common.lib.network.misc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PacketBiomeChange: индексы 16x16x16, а не кварты")
class PacketBiomeChangeTest {

    @Test
    @DisplayName("координата блока переходит в локальный индекс 0..15")
    void blockCoordinatesMapToTheFullSection() {
        assertEquals(0, PacketBiomeChange.biomeLocalIndex(0));
        assertEquals(15, PacketBiomeChange.biomeLocalIndex(15));
        assertEquals(0, PacketBiomeChange.biomeLocalIndex(16));
        assertEquals(5, PacketBiomeChange.biomeLocalIndex(37));
        assertEquals(15, PacketBiomeChange.biomeLocalIndex(-1));
        assertEquals(0, PacketBiomeChange.biomeLocalIndex(-16));
        assertEquals(15, PacketBiomeChange.biomeLocalIndex(-17));
    }

    @Test
    @DisplayName("все 16 блоков оси получают разные индексы (нет квартового сжатия)")
    void allSixteenBlocksAlongAnAxisAreDistinct() {
        Set<Integer> indices = new HashSet<>();
        for (int block = 0; block < 16; block++) {
            indices.add(PacketBiomeChange.biomeLocalIndex(block));
        }
        assertEquals(16, indices.size());
    }
}
