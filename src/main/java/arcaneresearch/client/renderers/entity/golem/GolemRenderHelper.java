package arcaneresearch.client.renderers.entity.golem;

import arcaneresearch.common.golems.EntityArcaneresearchGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

/**
 * Transforms for rendering golem parts outside the vanilla model pipeline.
 */
public final class GolemRenderHelper {

    /** Vanilla {@code LivingEntityRenderer} default corpse fall angle. */
    private static final float FLIP_DEGREES = 90.0f;

    private GolemRenderHelper() {
    }

    /**
     * Applies the rotations {@code LivingEntityRenderer#setupRotations} would apply to the golem:
     * the death fall and the body yaw. The golem renders its parts outside the vanilla model
     * pipeline, so it has to reproduce them manually.
     */
    public static void applyBodyRotation(PoseStack poseStack, EntityArcaneresearchGolem golem,
                                         float partialTicks, float bodyYaw) {
        if (golem.deathTime > 0) {
            float fall = ((float) golem.deathTime + partialTicks - 1.0f) / 20.0f * 1.6f;
            fall = Mth.sqrt(fall);
            if (fall > 1.0f) {
                fall = 1.0f;
            }
            poseStack.mulPose(Axis.ZP.rotationDegrees(fall * FLIP_DEGREES));
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - bodyYaw));
    }
}
