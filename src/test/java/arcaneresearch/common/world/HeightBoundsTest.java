package arcaneresearch.common.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.common.lib.utils.Utils;
import net.minecraft.world.level.LevelHeightAccessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Высота мира: getMaxY() включительно, а не getMaxBuildHeight()")
class HeightBoundsTest {

    private static final LevelHeightAccessor OVERWORLD_LIKE = LevelHeightAccessor.create(-64, 384);

    @Test
    @DisplayName("getMaxY() - последний блок, доступный для установки")
    void maxYIsTheLastPlaceableBlock() {
        assertEquals(319, OVERWORLD_LIKE.getMaxY());
        assertTrue(OVERWORLD_LIKE.isInsideBuildHeight(OVERWORLD_LIKE.getMaxY()));
        assertFalse(OVERWORLD_LIKE.isInsideBuildHeight(OVERWORLD_LIKE.getMaxY() + 1),
                "getMaxY() + 1 is the exclusive 1.20.1 getMaxBuildHeight()");
    }

    @Test
    @DisplayName("clampToBuildHeight не теряет верхний блок")
    void clampKeepsTheUpperBoundary() {
        assertEquals(319, Utils.clampToBuildHeight(OVERWORLD_LIKE, 319));
        assertEquals(319, Utils.clampToBuildHeight(OVERWORLD_LIKE, 320));
        assertEquals(319, Utils.clampToBuildHeight(OVERWORLD_LIKE, 1000));
        assertEquals(-64, Utils.clampToBuildHeight(OVERWORLD_LIKE, -64));
        assertEquals(-64, Utils.clampToBuildHeight(OVERWORLD_LIKE, -65));
        assertEquals(0, Utils.clampToBuildHeight(OVERWORLD_LIKE, 0));
    }
}
