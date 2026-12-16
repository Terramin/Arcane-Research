package arcaneresearch.client.renderers;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.renderers.item.JarLabelPlacement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

 






public final class JarLabelRenderer {
    private static final Identifier LABEL_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/label.png");
    private static final RenderType LABEL_TYPE = RenderTypes.entityTranslucent(LABEL_TEXTURE);
    private static final Map<Identifier, RenderType> ICON_TYPES = new ConcurrentHashMap<>();
    private static final int LIGHT_FULL = 0x00F000F0;

     
    private static final float ICON_RATIO = 0.48F;
     
    private static final float ICON_FORWARD = 0.005F;

    private JarLabelRenderer() {
    }

     
    public static void render(int yawDegrees, @Nullable Float crookedDegrees, Aspect aspect,
                              PoseStack poseStack, MultiBufferSource buffer, int paperLight) {
        poseStack.pushPose();
        try {
            poseStack.rotate(Axis.YP.rotationDegrees(yawDegrees));
            JarLabelPlacement.Placement place = JarLabelPlacement.fallback(false);
            renderPlaced(place.x(), place.y(), place.z(), place.half(),
                    crookedDegrees, aspect, poseStack, buffer, paperLight);
        } finally {
            poseStack.popPose();
        }
    }

     



    public static void renderPlaced(float x, float y, float z, float halfSize,
                                    @Nullable Float crookedDegrees, Aspect aspect,
                                    PoseStack poseStack, MultiBufferSource buffer, int paperLight) {
        poseStack.pushPose();
        try {
            poseStack.translate(x, y, z);
            if (crookedDegrees != null) {
                poseStack.rotate(Axis.ZP.rotationDegrees(crookedDegrees));
            }
            drawQuad(buffer.getBuffer(LABEL_TYPE), poseStack, halfSize,
                    1.0F, 1.0F, 1.0F, paperLight);

            Identifier image = aspect.getImage();
            if (image == null) {
                return;
            }
            poseStack.translate(0.0F, 0.0F, ICON_FORWARD);
            VertexConsumer iconConsumer = buffer.getBuffer(
                    ICON_TYPES.computeIfAbsent(image, RenderTypes::entityTranslucent));
            int color = aspect.getColor();
            float r = ((color >> 16) & 0xFF) / 255.0F;
            float g = ((color >> 8) & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            drawQuad(iconConsumer, poseStack, halfSize * ICON_RATIO, r, g, b, LIGHT_FULL);
        } finally {
            poseStack.popPose();
        }
    }

     
    private static void drawQuad(VertexConsumer consumer, PoseStack poseStack, float size,
                                 float r, float g, float b, int light) {
        Matrix4f matrix = poseStack.last().pose();
        consumer.addVertex(matrix, -size, -size, 0).setColor(r, g, b, 1.0F)
                .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        consumer.addVertex(matrix, size, -size, 0).setColor(r, g, b, 1.0F)
                .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        consumer.addVertex(matrix, size, size, 0).setColor(r, g, b, 1.0F)
                .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        consumer.addVertex(matrix, -size, size, 0).setColor(r, g, b, 1.0F)
                .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
    }
}
