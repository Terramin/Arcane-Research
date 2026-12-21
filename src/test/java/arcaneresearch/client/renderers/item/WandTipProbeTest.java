package arcaneresearch.client.renderers.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Кончик жезла: точка вылета луча берётся из реальной матрицы рендера")
class WandTipProbeTest {

    private static final float EPS = 1.0E-5F;
    private static final Object OWNER = new Object();

    @BeforeEach
    void resetTracker() {
        WandTipTracker.instance().invalidate();
    }

    @Test
    @DisplayName("проба модели проецируется той же матрицей, что рисует жезл")
    void modelProbeUsesTheSubmittedMatrix() {
        Matrix4f matrix = new Matrix4f()
                .translate(0.25F, -0.5F, 0.75F)
                .rotateX((float) Math.toRadians(35.0F))
                .rotateY((float) Math.toRadians(-20.0F))
                .scale(0.5F, 0.9F, 0.5F);
        float tipY = -0.1875F;
        WandUseAnimation.captureModelTip(OWNER, HumanoidArm.RIGHT, matrix, tipY, null);

        Vector3f actual = new Vector3f();
        assertTrue(WandTipTracker.instance().project(
                HumanoidArm.RIGHT, OWNER, 0.0F, 0.0F, 0.0F, actual));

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
        WandUseAnimation.captureModelTip(OWNER, HumanoidArm.RIGHT, right, 0.5F, null);
        WandUseAnimation.captureModelTip(OWNER, HumanoidArm.LEFT, left, 0.5F, null);

        Vector3f out = new Vector3f();
        assertTrue(WandTipTracker.instance().project(HumanoidArm.RIGHT, OWNER, 0.0F, 0.0F, 0.0F, out));
        assertEquals(1.0F, out.x, EPS);
        assertEquals(2.5F, out.y, EPS);
        assertEquals(3.0F, out.z, EPS);

        assertTrue(WandTipTracker.instance().project(HumanoidArm.LEFT, OWNER, 0.0F, 0.0F, 0.0F, out));
        assertEquals(-4.0F, out.x, EPS);
        assertEquals(5.5F, out.y, EPS);
        assertEquals(-6.0F, out.z, EPS);
    }

    @Test
    @DisplayName("поза руки приводится к пространству камеры перед захватом кончика")
    void capturedPoseIsNormalizedToCameraSpace() {
        Quaternionf camera = new Quaternionf().rotationYXZ(0.7F, -0.35F, 0.2F);
        Matrix4f hand = new Matrix4f()
                .translate(0.2F, -0.3F, -0.8F)
                .rotateY((float) Math.toRadians(35.0F))
                .scale(0.4F, 0.4F, 0.4F);
        // The 26.4 hand renderer passes inverse(cameraRotation) * hand to the item pose.
        Matrix4f rendered = new Matrix4f().rotation(camera).mul(hand);
        Vector3f probe = new Vector3f(0.5F, 0.5625F, 0.5F);

        Vector3f expected = hand.transformPosition(new Vector3f(probe));
        // The normalized matrix is per-slot scratch; consume it before anything else.
        Vector3f actual = WandUseAnimation.toCameraSpace(HumanoidArm.RIGHT, rendered, camera)
                .transformPosition(new Vector3f(probe));
        assertEquals(expected.x, actual.x, EPS);
        assertEquals(expected.y, actual.y, EPS);
        assertEquals(expected.z, actual.z, EPS);
    }

    @Test
    @DisplayName("кончик учитывает все нарисованные части: скипетр на посохе длиннее посоха")
    void tipCoversEveryDrawnPart() {
        assertTrue(WandItemModelRenderer.tipModelY(true, true, false)
                < WandItemModelRenderer.tipModelY(true, false, false));
        assertTrue(WandItemModelRenderer.tipModelY(false, true, false)
                < WandItemModelRenderer.tipModelY(false, false, false));
        assertTrue(WandItemModelRenderer.tipModelY(false, false, true)
                < WandItemModelRenderer.tipModelY(false, false, false));
        assertTrue(WandItemModelRenderer.tipModelY(true, false, true)
                < WandItemModelRenderer.tipModelY(true, false, false));
    }

    @Test
    @DisplayName("проба предмета совпадает с пробой руки для жезла, посоха и скипетра")
    void itemProbeMatchesHandProbeForEveryWandVariant() {
        Matrix4f hand = new Matrix4f()
                .translate(0.2F, -0.3F, -0.8F)
                .rotateY((float) Math.toRadians(35.0F))
                .rotateX((float) Math.toRadians(-12.0F))
                .scale(0.4F, 0.4F, 0.4F);

        for (boolean staff : new boolean[]{false, true}) {
            for (boolean sceptre : new boolean[]{false, true}) {
                for (boolean focus : new boolean[]{false, true}) {
                    float modelTipY = WandItemModelRenderer.tipModelY(staff, sceptre, focus);
                    float handProbeY = WandUseAnimation.handProbeY(staff, sceptre, focus);
                    String variant = "staff=" + staff + " sceptre=" + sceptre + " focus=" + focus;

                    for (HumanoidArm arm : HumanoidArm.values()) {
                        float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

                        WandUseAnimation.captureHandTip(
                                OWNER, arm, hand, handProbeY, null);
                        Vector3f fromHand = new Vector3f();
                        assertTrue(WandTipTracker.instance().project(
                                arm, OWNER, 0.0F, 0.0F, 0.0F, fromHand));

                        Matrix4f item = new Matrix4f(hand)
                                .translate(mirror * 0.5F, 0.5F, 0.5F)
                                .translate(-0.5F, -0.5F, -0.5F)
                                .translate(0.5F, 0.5F, 0.5F)
                                .rotateX((float) Math.PI);
                        WandUseAnimation.captureModelTip(OWNER, arm, item, modelTipY, null);
                        Vector3f fromItem = new Vector3f();
                        assertTrue(WandTipTracker.instance().project(
                                arm, OWNER, 0.0F, 0.0F, 0.0F, fromItem));

                        Vector3f expected = hand.transformPosition(
                                new Vector3f(mirror * 0.5F, handProbeY, 0.5F));
                        assertEquals(expected.x, fromHand.x, EPS, variant + " hand x");
                        assertEquals(expected.y, fromHand.y, EPS, variant + " hand y");
                        assertEquals(expected.z, fromHand.z, EPS, variant + " hand z");
                        assertEquals(fromHand.x, fromItem.x, EPS, variant + " item x");
                        assertEquals(fromHand.y, fromItem.y, EPS, variant + " item y");
                        assertEquals(fromHand.z, fromItem.z, EPS, variant + " item z");
                    }
                }
            }
        }
    }
}
