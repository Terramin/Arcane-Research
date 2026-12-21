package arcaneresearch.common.lib.scan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Сканирование: анимация руки")
class ScanHandAnimationTest {

    @Test
    void swingIsSuppressedWhileUsing() {
        ScanHandAnimation animation = new ScanHandAnimation();
        assertEquals(0.0F, animation.swing(0, true, true, 0.5F), 1.0E-4F);
        assertEquals(0.0F, animation.swing(1, true, true, 0.9F), 1.0E-4F);
    }

    @Test
    void swingStaysQuietForTheWindowAfterUse() {
        ScanHandAnimation animation = new ScanHandAnimation();
        animation.swing(0, true, true, 0.5F);
        // Use released at tick 1, still inside the quiet window.
        assertEquals(0.0F, animation.swing(1, false, false, 0.7F), 1.0E-4F);
        assertEquals(0.0F, animation.swing(ScanHandAnimation.SWING_QUIET_TICKS, false, false, 0.7F), 1.0E-4F);
        assertEquals(0.7F, animation.swing(ScanHandAnimation.SWING_QUIET_TICKS + 1, false, false, 0.7F), 1.0E-4F);
    }
}
