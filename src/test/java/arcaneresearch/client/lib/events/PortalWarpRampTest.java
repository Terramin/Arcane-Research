package arcaneresearch.client.lib.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Портал: рамка усиления экранного эффекта")
class PortalWarpRampTest {

    @Test
    @DisplayName("150 ms ramp-in, 900 ms hold, 700 ms ramp-out")
    void rampMatchesOriginalTiming() {
        assertEquals(0.0F, PortalWarpFx.strengthAt(0L), 1.0e-6F);
        assertEquals(0.5F, PortalWarpFx.strengthAt(75L), 1.0e-6F);
        assertEquals(1.0F, PortalWarpFx.strengthAt(150L), 1.0e-6F);
        assertEquals(1.0F, PortalWarpFx.strengthAt(600L), 1.0e-6F);
        assertEquals(1.0F, PortalWarpFx.strengthAt(1050L), 1.0e-6F);
        assertEquals(0.5F, PortalWarpFx.strengthAt(1400L), 1.0e-6F);
        assertEquals(0.0F, PortalWarpFx.strengthAt(1750L), 1.0e-6F);
        assertTrue(PortalWarpFx.strengthAt(1200L) > PortalWarpFx.strengthAt(1400L));
        assertEquals(0.0F, PortalWarpFx.strengthAt(5000L), 1.0e-6F);
    }
}
