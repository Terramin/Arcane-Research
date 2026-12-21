package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;

public final class WandProjectileRender {
    public static final Identifier PARTICLES =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/particles.png");
    private static final int FULL_LIGHT = 0xF000F0;

    private WandProjectileRender() {
    }

    public static void billboard(PoseStack poseStack, MultiBufferSource buffer, Quaternionf camera,
                                 float u0, float u1, float v0, float v1, float scale, float alpha) {
        poseStack.pushPose();
        poseStack.rotate(camera);
        poseStack.scale(scale, scale, scale);
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.additiveTexturedNoCull(PARTICLES));
        consumer.addVertex(matrix, -0.5F, -0.5F, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, 0.5F, -0.5F, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, 0.5F, 0.5F, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, -0.5F, 0.5F, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
        poseStack.popPose();
    }
}
