package arcaneresearch.client.renderers.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Поза жезла: единая цепочка совпадает со старой последовательностью")
class WandPoseTest {

    private static final float EPS = 1.0E-5F;

    private static WandPose.WandPoseInput input(float mirror, boolean using,
                                               float equip, float swing, float ticksUsing) {
        return new WandPose.WandPoseInput(
                mirror > 0.0F ? HumanoidArm.RIGHT : HumanoidArm.LEFT,
                InteractionHand.MAIN_HAND, mirror, null, null,
                using, equip, swing, 0.25F, ticksUsing);
    }

    /** The pre-refactor 26.4 solve order: bob, offset, base, model basis, wave. */
    private static PoseStack legacyBeforeOffset(WandPose.WandPoseInput in, float bobX, float bobY) {
        PoseStack pose = new PoseStack();
        pose.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(bobX)));
        pose.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(bobY)));
        WandUseAnimation.applyPoseOffset(pose, in.mirror());
        appendBody(pose, in);
        return pose;
    }

    /** The pre-refactor 1.20.1 solve order: offset, bob, base, model basis, wave. */
    private static PoseStack legacyAfterOffset(WandPose.WandPoseInput in, float bobX, float bobY) {
        PoseStack pose = new PoseStack();
        WandUseAnimation.applyPoseOffset(pose, in.mirror());
        // 1.20.1 uses mulPose(Quaternionf); 26.4 only has rotate(Quaternionfc) for that.
        pose.rotate(Axis.XP.rotationDegrees(bobX));
        pose.rotate(Axis.YP.rotationDegrees(bobY));
        appendBody(pose, in);
        return pose;
    }

    private static void appendBody(PoseStack pose, WandPose.WandPoseInput in) {
        int side = in.arm() == HumanoidArm.RIGHT ? 1 : -1;
        WandUseAnimation.applyBasePose(pose, side, in.using(), in.equip(), in.swing(), in.ticksUsing());
        if (in.stack() != null) {
            WandUseAnimation.applyModelBasis(pose, in.mirror(), in.stack());
        }
        if (in.using()) {
            WandUseAnimation.applyWaveBlock(pose, in.mirror(), in.ticksUsing(),
                    WandUseAnimation.waveTilt(in.ticksUsing()), in.useStack());
        }
    }

    private static void assertPoseEquals(Matrix4f expected, Matrix4f actual, String message) {
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
                assertEquals(expected.get(row, column), actual.get(row, column), EPS,
                        message + " [" + row + "," + column + "]");
            }
        }
    }

    @Test
    @DisplayName("порядок bob-до-offset (26.4) совпадает со старой цепочкой")
    void bobBeforeOffsetMatchesTheLegacyChain() {
        float[][] cases = {
                {1.0F, 0.0F, 0.0F, 0.0F, 0.5F},
                {-1.0F, 1.0F, 0.4F, 0.7F, 2.5F},
                {1.0F, 1.0F, 0.25F, 0.9F, 12.0F},
                {-1.0F, 0.0F, 1.0F, 0.1F, 3.0F},
        };
        for (float[] c : cases) {
            WandPose.WandPoseInput in = input(c[0], c[1] != 0.0F, c[2], c[3], c[4]);
            float bobX = 7.5F;
            float bobY = -4.25F;
            PoseStack expected = legacyBeforeOffset(in, bobX, bobY);
            PoseStack actual = new PoseStack();
            WandPose.apply(actual, in, bobX, bobY, true);
            assertPoseEquals(expected.last().pose(), actual.last().pose(),
                    "mirror=" + c[0] + " using=" + c[1] + " ticks=" + c[4]);
        }
    }

    @Test
    @DisplayName("порядок offset-до-bob (1.20.1) сохраняется отдельной веткой")
    void bobAfterOffsetMatchesTheLegacyChain() {
        WandPose.WandPoseInput in = input(-1.0F, true, 0.4F, 0.7F, 2.5F);
        float bobX = 7.5F;
        float bobY = -4.25F;
        PoseStack expected = legacyAfterOffset(in, bobX, bobY);
        PoseStack actual = new PoseStack();
        WandPose.apply(actual, in, bobX, bobY, false);
        assertPoseEquals(expected.last().pose(), actual.last().pose(), "after-offset order");
    }

    @Test
    @DisplayName("порядок bob важен: две ветки дают разные матрицы")
    void bobOrderChangesTheMatrix() {
        WandPose.WandPoseInput in = input(1.0F, false, 0.3F, 0.5F, 1.0F);
        PoseStack before = new PoseStack();
        WandPose.apply(before, in, 12.0F, 5.0F, true);
        PoseStack after = new PoseStack();
        WandPose.apply(after, in, 12.0F, 5.0F, false);
        boolean differs = false;
        for (int row = 0; row < 4 && !differs; row++) {
            for (int column = 0; column < 4; column++) {
                if (Math.abs(before.last().pose().get(row, column)
                        - after.last().pose().get(row, column)) > EPS) {
                    differs = true;
                    break;
                }
            }
        }
        org.junit.jupiter.api.Assertions.assertTrue(differs, "bob must be ordered explicitly");
    }

    @Test
    @DisplayName("проекция точки совпадает с JOML Vector4f без аллокации")
    void projectionMatchesJoml() {
        Matrix4f matrix = new Matrix4f()
                .translate(0.3F, -1.2F, 4.5F)
                .rotateY((float) Math.toRadians(37.0F))
                .rotateX((float) Math.toRadians(-11.0F))
                .scale(0.7F, 1.3F, 0.4F);
        float[] points = {0.0F, 0.5F, -1.25F, 3.0F};
        for (float x : points) {
            for (float y : points) {
                for (float z : points) {
                    Vector4f expected = new Vector4f(x, y, z, 1.0F).mul(matrix);
                    Vector3f actual = new Vector3f();
                    WandPose.project(matrix, x, y, z, actual);
                    assertEquals(expected.x, actual.x, 0.0F, "x");
                    assertEquals(expected.y, actual.y, 0.0F, "y");
                    assertEquals(expected.z, actual.z, 0.0F, "z");
                }
            }
        }
    }
}
