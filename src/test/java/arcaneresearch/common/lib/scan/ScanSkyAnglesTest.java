package arcaneresearch.common.lib.scan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Сканирование: углы неба")
class ScanSkyAnglesTest {

    @Test
    void attributeAngleToBodyAngle() {
        // 0 = zenith, 90 = west horizon, 270 = east horizon.
        assertEquals(90, ScanSkyAngles.bodyAngleFromAttribute(0.0F));
        assertEquals(180, ScanSkyAngles.bodyAngleFromAttribute(90.0F));
        assertEquals(0, ScanSkyAngles.bodyAngleFromAttribute(270.0F));
        assertEquals(90, ScanSkyAngles.bodyAngleFromAttribute(360.0F));
        assertEquals(90, ScanSkyAngles.bodyAngleFromAttribute(-360.0F));
    }

    @Test
    void elevation() {
        assertEquals(90.0F, ScanSkyAngles.elevation(0.0F), 1.0E-4F);
        assertEquals(0.0F, ScanSkyAngles.elevation(90.0F), 1.0E-4F);
        assertEquals(-90.0F, ScanSkyAngles.elevation(180.0F), 1.0E-4F);
        assertEquals(0.0F, ScanSkyAngles.elevation(270.0F), 1.0E-4F);
        assertEquals(90.0F, ScanSkyAngles.elevation(360.0F), 1.0E-4F);
    }

    @Test
    void legacyAngleMatchesAttributeAtCardinalPoints() {
        // 1.20.1: sunrise 0, noon 6000, sunset 12000, midnight 18000.
        assertEquals(ScanSkyAngles.bodyAngleFromAttribute(270.0F),
                ScanSkyAngles.bodyAngleFromLegacy(0L));
        assertEquals(ScanSkyAngles.bodyAngleFromAttribute(0.0F),
                ScanSkyAngles.bodyAngleFromLegacy(6000L));
        assertEquals(ScanSkyAngles.bodyAngleFromAttribute(90.0F),
                ScanSkyAngles.bodyAngleFromLegacy(12000L));
        // Midnight: the visible body is the moon at the zenith (attribute
        // 360 = 0 mod 360), not the sun, which is at the nadir (180).
        assertEquals(ScanSkyAngles.bodyAngleFromAttribute(360.0F),
                ScanSkyAngles.bodyAngleFromLegacy(18000L));
        assertEquals(270, ScanSkyAngles.bodyAngleFromAttribute(180.0F));
        assertFalse(ScanSkyAngles.legacyNight(12000L));
        assertTrue(ScanSkyAngles.legacyNight(18000L));
    }

    @Test
    void alignmentTolerances() {
        // Zenith: the historical rule checks |wrap(playerYaw + 90)| < 10, so
        // the east-facing player (yaw 270) aligns; facing south (yaw 0) does not.
        assertTrue(ScanSkyAngles.aligned(270.0F, -90.0F, 90));
        assertFalse(ScanSkyAngles.aligned(0.0F, -90.0F, 90));
        assertFalse(ScanSkyAngles.aligned(90.0F, -90.0F, 90));
        // West horizon: yaw 90 (west), level pitch.
        assertTrue(ScanSkyAngles.aligned(90.0F, 0.0F, 180));
        assertFalse(ScanSkyAngles.aligned(0.0F, 0.0F, 180));
        // East horizon: yaw 270 (east), level pitch.
        assertTrue(ScanSkyAngles.aligned(270.0F, 0.0F, 0));
        // 45 degrees up towards the west.
        assertTrue(ScanSkyAngles.aligned(90.0F, -45.0F, 135));
        assertFalse(ScanSkyAngles.aligned(90.0F, -60.0F, 135));
    }

    @Test
    void starDirections() {
        assertEquals(0, ScanSkyAngles.starDirection(Direction.NORTH));
        assertEquals(1, ScanSkyAngles.starDirection(Direction.SOUTH));
        assertEquals(2, ScanSkyAngles.starDirection(Direction.WEST));
        assertEquals(3, ScanSkyAngles.starDirection(Direction.EAST));
    }
}
