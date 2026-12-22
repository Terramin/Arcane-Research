package arcaneresearch.client.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aspect notification alpha curve")
class NotificationAlphaTest {

    private static final float EPSILON = 1.0e-6F;

    @Test
    @DisplayName("the fade-in rises linearly to full opacity")
    void fadeIn() {
        assertEquals(0.0F, NotificationAlpha.at(0.0D), EPSILON);
        assertEquals(0.5F, NotificationAlpha.at(NotificationAlpha.FADE_IN_END / 2.0D), EPSILON);
        assertEquals(1.0F, NotificationAlpha.at(NotificationAlpha.FADE_IN_END), EPSILON);
    }

    @Test
    @DisplayName("the middle of the flight is fully opaque")
    void plateau() {
        assertEquals(1.0F, NotificationAlpha.at(0.5D), EPSILON);
        assertEquals(1.0F, NotificationAlpha.at(NotificationAlpha.FADE_OUT_START), EPSILON);
    }

    @Test
    @DisplayName("the fade-out falls linearly to zero")
    void fadeOut() {
        double middle = NotificationAlpha.FADE_OUT_START + NotificationAlpha.FADE_OUT_SPAN / 2.0D;
        assertEquals(0.5F, NotificationAlpha.at(middle), EPSILON);
        assertEquals(0.0F, NotificationAlpha.at(1.0D), EPSILON);
    }

    @Test
    @DisplayName("simulation: monotone in, monotone out, always within [0, 1]")
    void simulation() {
        List<Float> samples = new ArrayList<>();
        for (int i = 0; i <= 1000; i++) {
            samples.add(NotificationAlpha.at(i / 1000.0D));
        }
        for (float sample : samples) {
            assertTrue(sample >= 0.0F && sample <= 1.0F, "out of range: " + sample);
        }
        int fadeInEnd = (int) Math.round(NotificationAlpha.FADE_IN_END * 1000);
        for (int i = 1; i <= fadeInEnd; i++) {
            assertTrue(samples.get(i) >= samples.get(i - 1), "fade-in must not dip at " + i);
        }
        int fadeOutStart = (int) Math.ceil(NotificationAlpha.FADE_OUT_START * 1000);
        for (int i = fadeOutStart + 1; i < samples.size(); i++) {
            assertTrue(samples.get(i) <= samples.get(i - 1), "fade-out must not rise at " + i);
        }
        assertEquals(1.0F, samples.get(500), EPSILON);
    }
}
