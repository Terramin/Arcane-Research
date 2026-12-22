package arcaneresearch.common.entities.monster;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.common.lib.utils.EntityMath;
import net.minecraft.world.entity.EntityDimensions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Giant brainy zombie eye height")
class GiantBrainyZombieEyeHeightTest {

    private static final float EPSILON = 1.0E-5F;

    @Test
    @DisplayName("adult eye height is 1.74 * scale")
    void adultEyeHeightScalesWithAnger() {
        assertEquals(1.74F, EntityMath.giantBrainyZombieEyeHeight(false, 1.0F), EPSILON);
        assertEquals(3.48F, EntityMath.giantBrainyZombieEyeHeight(false, 2.0F), EPSILON);
    }

    @Test
    @DisplayName("baby eye height keeps the 1.20.1 -0.81 offset after scaling")
    void babyEyeHeightMatches1201Formula() {
        assertEquals(0.93F, EntityMath.giantBrainyZombieEyeHeight(true, 1.0F), EPSILON);
        assertEquals(2.67F, EntityMath.giantBrainyZombieEyeHeight(true, 2.0F), EPSILON);
    }

    @Test
    @DisplayName("pre-scaled eye height restores the target after dimension scaling")
    void preScaledEyeHeightCancelsTheDimensionScale() {
        for (boolean baby : new boolean[]{false, true}) {
            for (float scale : new float[]{1.0F, 2.0F}) {
                float expected = EntityMath.giantBrainyZombieEyeHeight(baby, scale);
                EntityDimensions dimensions = EntityDimensions.scalable(0.6F, 1.95F)
                        .withEyeHeight(EntityMath.preScaleEyeHeight(baby, scale))
                        .scale(scale);
                assertEquals(expected, dimensions.eyeHeight(), EPSILON,
                        "baby=" + baby + " scale=" + scale);
            }
        }
    }
}
