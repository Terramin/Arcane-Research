package arcaneresearch.client.fx.particles;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Particle tint: item/block colour multiplication")
class ParticleTintTest {

    private static final float EPSILON = 1.0e-6F;

    @Test
    @DisplayName("a white tint leaves the base colour untouched")
    void whiteTintIsNeutral() {
        assertEquals(0.6F, ParticleTint.red(0.6F, 0xFFFFFFFF), EPSILON);
        assertEquals(0.6F, ParticleTint.green(0.6F, 0xFFFFFFFF), EPSILON);
        assertEquals(0.6F, ParticleTint.blue(0.6F, 0xFFFFFFFF), EPSILON);
    }

    @Test
    @DisplayName("each channel is multiplied by its own tint channel")
    void channelsAreIndependent() {
        assertEquals(0.0F, ParticleTint.red(1.0F, 0xFF00FFFF), EPSILON);
        assertEquals(1.0F, ParticleTint.green(1.0F, 0xFF00FF00), EPSILON);
        assertEquals(1.0F, ParticleTint.blue(1.0F, 0xFF0000FF), EPSILON);
        assertEquals(128 / 255.0F, ParticleTint.red(1.0F, 0xFF800000), EPSILON);
    }

    @Test
    @DisplayName("the tint alpha is ignored, only RGB matters")
    void alphaIsIgnored() {
        assertEquals(ParticleTint.red(0.6F, 0x00123456), ParticleTint.red(0.6F, 0xFF123456), EPSILON);
        assertEquals(ParticleTint.green(0.6F, 0x00123456), ParticleTint.green(0.6F, 0xFF123456), EPSILON);
        assertEquals(ParticleTint.blue(0.6F, 0x00123456), ParticleTint.blue(0.6F, 0xFF123456), EPSILON);
    }

    @Test
    @DisplayName("rgb() strips the alpha channel")
    void rgbStripsAlpha() {
        assertEquals(0x123456, ParticleTint.rgb(0xFF123456));
        assertEquals(0xFFFFFF, ParticleTint.rgb(-1));
    }
}
