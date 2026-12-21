package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;

@OnlyIn(Dist.CLIENT)
public final class WandProjectileRender {
    public static final ResourceLocation PARTICLES =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/particles.png");
    private static final int FULL_LIGHT = 0xF000F0;

    private WandProjectileRender() {
    }

    public static void billboard(PoseStack poseStack, MultiBufferSource buffer, Quaternionf camera,
                                 float u0, float u1, float v0, float v1, float scale, float alpha) {
        poseStack.pushPose();
        poseStack.mulPose(camera);
        poseStack.scale(scale, scale, scale);
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.additiveTexturedNoCull(PARTICLES));
        consumer.vertex(matrix, -0.5F, -0.5F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha)
                .uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix, 0.5F, -0.5F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha)
                .uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix, 0.5F, 0.5F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha)
                .uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix, -0.5F, 0.5F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha)
                .uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_LIGHT)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        poseStack.popPose();
    }
}
