package arcaneresearch.client.lib.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Перевод кончика из пространства камеры в мир")
class WandTipWorldTest {

    private static final double EPS = 1.0E-5D;

    private static Quaternionf cameraRotation(float yawDegrees) {
        return new Quaternionf().rotationYXZ(
                (float) Math.PI - (float) Math.toRadians(yawDegrees), 0.0F, 0.0F);
    }

    @Test
    @DisplayName("1.20.1: пространство взгляда разворачивается на 180 градусов")
    void viewSpaceIsNegated() {
        assertTrue(WandTipHelper.NEGATE_VIEW_XZ,
                "1.20.1 camera space is rotated 180 degrees from the hand pose; flip only after an in-game A/B");
        Vec3 world = WandTipHelper.viewToWorld(
                new Vector3f(1.0F, 2.0F, 3.0F), new Quaternionf(), Vec3.ZERO);
        assertEquals(-1.0D, world.x, EPS);
        assertEquals(2.0D, world.y, EPS);
        assertEquals(-3.0D, world.z, EPS);
    }

    @Test
    @DisplayName("позиция камеры прибавляется как смещение")
    void cameraPositionIsAddedAsOffset() {
        Vec3 camera = new Vec3(10.0D, 64.0D, -3.0D);
        Vec3 world = WandTipHelper.viewToWorld(
                new Vector3f(0.0F, 0.0F, -1.0F), cameraRotation(90.0F), camera);
        assertEquals(11.0D, world.x, EPS);
        assertEquals(64.0D, world.y, EPS);
        assertEquals(-3.0D, world.z, EPS);
    }

    @Test
    @DisplayName("верх не меняется при повороте камеры вокруг Y")
    void viewUpFollowsTheCamera() {
        Vec3 up = WandTipHelper.viewToWorld(
                new Vector3f(0.0F, 1.0F, 0.0F), cameraRotation(63.0F), Vec3.ZERO);
        assertEquals(0.0D, up.x, EPS);
        assertEquals(1.0D, up.y, EPS);
        assertEquals(0.0D, up.z, EPS);
    }
}
