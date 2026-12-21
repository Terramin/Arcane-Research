package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.construct.EntityTurretFocus;

@OnlyIn(Dist.CLIENT)
public final class TurretFocusRender {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "models/obj/turret.obj");

    private TurretFocusRender() {
    }

    public static void render(EntityTurretFocus turret, float partialTicks, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, ResourceLocation texture) {
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) {
            return;
        }
        VertexConsumer solid = buffer.getBuffer(ArcaneRenderTypes.objSolid(texture));
        poseStack.pushPose();
        poseStack.pushPose();
        translateFromOrientation(poseStack, turret.getFacing().ordinal());
        model.renderGroup(poseStack, solid, "base", packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        poseStack.pushPose();
        float r = 1.0F;
        float g = 1.0F;
        float b = 1.0F;
        if (turret.hurtTime > 0) {
            g = 0.5F;
            b = 0.5F;
            float jiggle = turret.hurtTime / 500.0F;
            poseStack.translate(turret.getRandom().nextGaussian() * jiggle,
                    turret.getRandom().nextGaussian() * jiggle,
                    turret.getRandom().nextGaussian() * jiggle);
        }
        poseStack.translate(0.0, 0.5, 0.0);
        float yaw = Mth.lerp(partialTicks, turret.yHeadRotO, turret.yHeadRot);
        float pitch = Mth.lerp(partialTicks, turret.xRotO, turret.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        model.renderGroup(poseStack, solid, "ball", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);

        ItemStack focusStack = turret.getMainHandItem();
        if (focusStack.getItem() instanceof FocusItem focus) {
            int color = focus.getFocusColor(focusStack);
            float fr = ((color >> 16) & 0xFF) / 255.0F;
            float fg = ((color >> 8) & 0xFF) / 255.0F;
            float fb = (color & 0xFF) / 255.0F;
            VertexConsumer glow = buffer.getBuffer(ArcaneRenderTypes.objTranslucent(texture));
            model.renderGroup(poseStack, glow, "focus", packedLight, OverlayTexture.NO_OVERLAY,
                    fr, fg, fb, 0.9F);
        }
        poseStack.popPose();
        poseStack.popPose();
    }

    private static void translateFromOrientation(PoseStack poseStack, int orientation) {
        poseStack.translate(0.0, 0.5, 0.0);
        switch (orientation) {
            case 0 -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            case 2 -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case 3 -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            case 4 -> poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            case 5 -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            default -> {
            }
        }
        poseStack.translate(0.0, -0.5, 0.0);
    }
}
