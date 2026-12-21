package arcaneresearch.discovered.scan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.common.lib.scan.ScanKind;
import arcaneresearch.common.lib.scan.ScanResolver;
import arcaneresearch.common.lib.scan.ScanTarget;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Сканирование: стабильные ключи целей")
class ScanTargetsTest {

    @Test
    void blockAndNodeKeysIncludeCoordinates() {
        BlockPos pos = new BlockPos(3, -4, 5);

        assertEquals("B:3,-4,5", ScanTarget.block(pos).steadyKey());
        assertEquals("N:3,-4,5", ScanTarget.node(pos).steadyKey());
    }

    @Test
    void missingTargetsProduceEmptyKeys() {
        assertEquals("", ScanTarget.none().steadyKey());
        assertEquals("SKY", ScanTarget.sky().steadyKey());
        assertTrue(ScanTarget.block(null).isNone());
        assertTrue(ScanTarget.node(null).isNone());
        assertTrue(ScanTarget.entity(null).isNone());
    }

    @Test
    void scanRangeIsNineBlocks() {
        assertEquals(9.0D, ScanTargets.RANGE);
        assertEquals(9.0D, ScanResolver.RANGE);
    }

    @Test
    void kindsCarryOnlyTheirOwnData() {
        BlockPos pos = new BlockPos(1, 2, 3);
        ScanTarget block = ScanTarget.block(pos);
        assertEquals(ScanKind.BLOCK, block.kind());
        assertEquals(pos, block.pos());
        assertNull(block.entity());
    }
}
