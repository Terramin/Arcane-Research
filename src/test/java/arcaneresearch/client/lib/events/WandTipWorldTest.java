package arcaneresearch.client.lib.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.client.renderers.item.WandUseAnimation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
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
    @DisplayName("26.4: пространство взгляда не разворачивается на 180 градусов")
    void viewSpaceIsNotNegated() {
        assertFalse(WandTipHelper.NEGATE_VIEW_XZ,
                "26.4 camera space matches the hand pose space; flip only after an in-game A/B");
        Vec3 world = WandTipHelper.viewToWorld(
                new Vector3f(1.0F, 2.0F, 3.0F), new Quaternionf(), Vec3.ZERO);
        assertEquals(1.0D, world.x, EPS);
        assertEquals(2.0D, world.y, EPS);
        assertEquals(3.0D, world.z, EPS);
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
    @DisplayName("захваченная поза после нормализации даёт кончик у жезла в мире")
    void normalizedCaptureRoundTripsToTheWandTip() {
        Quaternionf camera = cameraRotation(37.0F);
        Matrix4f hand = new Matrix4f()
                .translate(0.15F, -0.35F, -0.9F)
                .rotateY((float) Math.toRadians(45.0F))
                .scale(0.4F, 0.4F, 0.4F);
        // Captured during the 26.4 hand render: inverse(cameraRotation) * hand.
        Matrix4f captured = new Matrix4f().rotation(camera).mul(hand);
        Vector3f probe = new Vector3f(0.5F, 0.5625F, 0.5F);
        Vector3f cameraSpace = WandUseAnimation.toCameraSpace(HumanoidArm.RIGHT, captured, camera)
                .transformPosition(new Vector3f(probe));

        Vec3 cameraPos = new Vec3(10.0D, 64.0D, -3.0D);
        Vec3 world = WandTipHelper.viewToWorld(cameraSpace, camera, cameraPos);
        Vector3f expected = hand.transformPosition(new Vector3f(probe)).rotate(camera);
        assertEquals(cameraPos.x + expected.x, world.x, EPS);
        assertEquals(cameraPos.y + expected.y, world.y, EPS);
        assertEquals(cameraPos.z + expected.z, world.z, EPS);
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
