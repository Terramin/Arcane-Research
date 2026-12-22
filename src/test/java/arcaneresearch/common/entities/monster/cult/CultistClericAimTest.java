package arcaneresearch.common.entities.monster.cult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import arcaneresearch.common.lib.utils.EntityMath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Cultist cleric ritual aim")
class CultistClericAimTest {

    @Test
    @DisplayName("vertical delta follows the original Thaumcraft precedence")
    void eyeHeightIsAddedAfterSubtractingTheEntityPosition() {
        double dy = EntityMath.cultistAimDeltaY(70.0, 64.0, 1.62);
        assertEquals(70.0 + 1.5 - 64.0 + 1.62, dy, 1.0E-9);
        assertEquals(9.12, dy, 1.0E-6);
        assertNotEquals(70.0 + 1.5 - (64.0 + 1.62), dy, 1.0E-6);
    }
}
