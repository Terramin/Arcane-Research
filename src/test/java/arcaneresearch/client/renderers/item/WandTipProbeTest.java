package arcaneresearch.client.renderers.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Кончик жезла: точка вылета луча берётся из реальной матрицы рендера")
class WandTipProbeTest {

    private static final float EPS = 1.0E-5F;

    @Test
    @DisplayName("проба модели проецируется той же матрицей, что рисует жезл")
    void modelProbeUsesTheSubmittedMatrix() {
        Matrix4f matrix = new Matrix4f()
                .translate(0.25F, -0.5F, 0.75F)
                .rotateX((float) Math.toRadians(35.0F))
                .rotateY((float) Math.toRadians(-20.0F))
                .scale(0.5F, 0.9F, 0.5F);
        float tipY = -0.1875F;
        WandUseAnimation.captureModelTip(matrix, tipY, HumanoidArm.RIGHT);

        Vector3f actual = new Vector3f();
        assertTrue(WandUseAnimation.projectTip(HumanoidArm.RIGHT, 0.0F, 0.0F, 0.0F, actual));

        Vector3f expected = matrix.transformPosition(new Vector3f(0.0F, tipY, 0.0F));
        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
        assertEquals(expected.z, actual.z, EPS);
    }

    @Test
    @DisplayName("правый и левый кончики хранятся независимо")
    void tipsAreStoredPerArm() {
        Matrix4f right = new Matrix4f().translate(1.0F, 2.0F, 3.0F);
        Matrix4f left = new Matrix4f().translate(-4.0F, 5.0F, -6.0F);
        WandUseAnimation.captureModelTip(right, 0.5F, HumanoidArm.RIGHT);
        WandUseAnimation.captureModelTip(left, 0.5F, HumanoidArm.LEFT);

        Vector3f out = new Vector3f();
        assertTrue(WandUseAnimation.projectTip(HumanoidArm.RIGHT, 0.0F, 0.0F, 0.0F, out));
        assertEquals(1.0F, out.x, EPS);
        assertEquals(2.5F, out.y, EPS);
        assertEquals(3.0F, out.z, EPS);

        assertTrue(WandUseAnimation.projectTip(HumanoidArm.LEFT, 0.0F, 0.0F, 0.0F, out));
        assertEquals(-4.0F, out.x, EPS);
        assertEquals(5.5F, out.y, EPS);
        assertEquals(-6.0F, out.z, EPS);
    }
}
