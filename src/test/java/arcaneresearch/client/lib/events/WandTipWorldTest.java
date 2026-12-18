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
    @DisplayName("вперёд по камере остаётся впереди игрока (yaw 0 смотрит на +Z)")
    void viewForwardStaysInFrontOfThePlayer() {
        Vec3 world = WandTipHelper.viewToWorld(
                new Vector3f(0.0F, 0.0F, -1.0F), cameraRotation(0.0F), Vec3.ZERO);
        assertEquals(0.0D, world.x, EPS);
        assertEquals(0.0D, world.y, EPS);
        assertEquals(1.0D, world.z, EPS);
    }

    @Test
    @DisplayName("правая ось камеры при yaw 0 уходит в -X, верх не меняется")
    void viewRightAndUpFollowTheCamera() {
        Quaternionf rotation = cameraRotation(0.0F);
        Vec3 right = WandTipHelper.viewToWorld(new Vector3f(1.0F, 0.0F, 0.0F), rotation, Vec3.ZERO);
        assertEquals(-1.0D, right.x, EPS);
        assertEquals(0.0D, right.y, EPS);
        assertEquals(0.0D, right.z, EPS);

        Vec3 up = WandTipHelper.viewToWorld(new Vector3f(0.0F, 1.0F, 0.0F), rotation, Vec3.ZERO);
        assertEquals(0.0D, up.x, EPS);
        assertEquals(1.0D, up.y, EPS);
        assertEquals(0.0D, up.z, EPS);
    }

    @Test
    @DisplayName("позиция камеры прибавляется как смещение")
    void cameraPositionIsAddedAsOffset() {
        Vec3 camera = new Vec3(10.0D, 64.0D, -3.0D);
        Vec3 world = WandTipHelper.viewToWorld(
                new Vector3f(0.0F, 0.0F, -1.0F), cameraRotation(90.0F), camera);
        assertEquals(9.0D, world.x, EPS);
        assertEquals(64.0D, world.y, EPS);
        assertEquals(-3.0D, world.z, EPS);
    }

    @Test
    @DisplayName("точка перед камерой не переворачивается за спину")
    void pointInFrontIsNotFlippedBehind() {
        for (float yaw = 0.0F; yaw < 360.0F; yaw += 45.0F) {
            Vec3 world = WandTipHelper.viewToWorld(
                    new Vector3f(0.0F, 0.0F, -1.0F), cameraRotation(yaw), Vec3.ZERO);
            Vector3f forward = new Vector3f(0.0F, 0.0F, -1.0F).rotate(cameraRotation(yaw));
            assertTrue(world.dot(new Vec3(forward.x, forward.y, forward.z)) > 0.9D,
                    "yaw " + yaw + " converted " + world);
        }
    }
}
