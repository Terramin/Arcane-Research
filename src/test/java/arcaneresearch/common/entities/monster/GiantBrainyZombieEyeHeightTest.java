package arcaneresearch.common.entities.monster;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.common.lib.utils.EntityMath;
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
}
