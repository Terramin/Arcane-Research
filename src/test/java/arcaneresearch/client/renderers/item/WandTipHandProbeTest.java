package arcaneresearch.client.renderers.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Кончик жезла: проба руки проецируется реальной матрицей рендера")
class WandTipHandProbeTest {

    private static final float EPS = 1.0E-5F;
    private static final Object OWNER = new Object();

    @BeforeEach
    void resetTracker() {
        WandTipTracker.instance().invalidate();
    }

    @Test
    @DisplayName("проба руки проецируется в точку исходной матрицы")
    void handProbeUsesTheCapturedMatrix() {
        Matrix4f hand = new Matrix4f()
                .translate(0.2F, -0.3F, -0.8F)
                .rotateY((float) Math.toRadians(35.0F))
                .rotateX((float) Math.toRadians(-12.0F))
                .scale(0.4F, 0.4F, 0.4F);
        float probeY = 0.5625F;
        for (HumanoidArm arm : HumanoidArm.values()) {
            float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            WandUseAnimation.captureHandTip(OWNER, arm, hand, probeY, null);

            Vector3f actual = new Vector3f();
            assertTrue(WandTipTracker.instance().project(arm, OWNER, 0.0F, 0.0F, 0.0F, actual));

            Vector3f expected = hand.transformPosition(new Vector3f(mirror * 0.5F, probeY, 0.5F));
            assertEquals(expected.x, actual.x, EPS, arm + " x");
            assertEquals(expected.y, actual.y, EPS, arm + " y");
            assertEquals(expected.z, actual.z, EPS, arm + " z");
        }
    }

    @Test
    @DisplayName("правый и левый кончики хранятся независимо")
    void tipsAreStoredPerArm() {
        Matrix4f right = new Matrix4f().translate(1.0F, 2.0F, 3.0F);
        Matrix4f left = new Matrix4f().translate(-4.0F, 5.0F, -6.0F);
        WandUseAnimation.captureHandTip(OWNER, HumanoidArm.RIGHT, right, 0.0F, null);
        WandUseAnimation.captureHandTip(OWNER, HumanoidArm.LEFT, left, 0.0F, null);

        Vector3f out = new Vector3f();
        assertTrue(WandTipTracker.instance().project(HumanoidArm.RIGHT, OWNER, 0.0F, 0.0F, 0.0F, out));
        assertEquals(1.5F, out.x, EPS);
        assertEquals(2.0F, out.y, EPS);
        assertEquals(3.5F, out.z, EPS);

        assertTrue(WandTipTracker.instance().project(HumanoidArm.LEFT, OWNER, 0.0F, 0.0F, 0.0F, out));
        assertEquals(-4.5F, out.x, EPS);
        assertEquals(5.0F, out.y, EPS);
        assertEquals(-5.5F, out.z, EPS);
    }
}
