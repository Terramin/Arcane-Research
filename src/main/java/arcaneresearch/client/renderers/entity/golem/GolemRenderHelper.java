package arcaneresearch.client.renderers.entity.golem;

import arcaneresearch.common.golems.EntityArcaneresearchGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

 


public final class GolemRenderHelper {

     
    private static final float FLIP_DEGREES = 90.0f;

    private GolemRenderHelper() {
    }

     




    public static void applyBodyRotation(PoseStack poseStack, EntityArcaneresearchGolem golem,
                                         float partialTicks, float bodyYaw) {
        if (golem.deathTime > 0) {
            float fall = ((float) golem.deathTime + partialTicks - 1.0f) / 20.0f * 1.6f;
            fall = Mth.sqrt(fall);
            if (fall > 1.0f) {
                fall = 1.0f;
            }
            poseStack.rotate(Axis.ZP.rotationDegrees(fall * FLIP_DEGREES));
        }
        poseStack.rotate(Axis.YP.rotationDegrees(180.0f - bodyYaw));
    }
}
