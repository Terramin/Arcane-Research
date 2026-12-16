package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
public class ArcaneresearchProjectileRenderer<T extends Entity> extends EntityRenderer<T, AREntityRenderState> {
    private final Identifier texture;
    private final float size;
    private final int color;
    private final boolean emissive;
    public ArcaneresearchProjectileRenderer(EntityRendererProvider.Context context,
                                        Identifier texture, float size, int color, boolean emissive) {
        super(context);
        this.texture = texture;
        this.size = size;
        this.color = color;
        this.emissive = emissive;
        this.shadowRadius = 0.0F;
    }
    
    public Identifier getTextureLocation(T entity) {
        return texture;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(T entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((T) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(T entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
        float spin = (entity.tickCount + partialTicks) * 10.0F;
        poseStack.rotate(Axis.ZP.rotationDegrees(spin));
        RenderType renderType = emissive ?
                RenderTypes.entityTranslucentEmissive(texture) :
                RenderTypes.entityTranslucent(texture);
        VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = 255;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        PoseStack.Pose normal = pose;
        int light = emissive ? 0xF000F0 : packedLight;
        vertexConsumer.addVertex(matrix, -size, -size, 0.0F)
                .setColor(r, g, b, a)
                .setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        vertexConsumer.addVertex(matrix, size, -size, 0.0F)
                .setColor(r, g, b, a)
                .setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        vertexConsumer.addVertex(matrix, size, size, 0.0F)
                .setColor(r, g, b, a)
                .setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        vertexConsumer.addVertex(matrix, -size, size, 0.0F)
                .setColor(r, g, b, a)
                .setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        poseStack.popPose();
    }
    public static class Factory {
        private static final Identifier ORB_TEXTURE =
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/orb.png");
        private static final Identifier DART_TEXTURE =
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/dart.png");
        public static <T extends Entity> ArcaneresearchProjectileRenderer<T> orb(
                EntityRendererProvider.Context context, int color) {
            return new ArcaneresearchProjectileRenderer<>(context, ORB_TEXTURE, 0.25F, color, true);
        }
        public static <T extends Entity> ArcaneresearchProjectileRenderer<T> dart(
                EntityRendererProvider.Context context) {
            return new ArcaneresearchProjectileRenderer<>(context, DART_TEXTURE, 0.15F, 0xFFFFFF, false);
        }
        public static <T extends Entity> ArcaneresearchProjectileRenderer<T> magic(
                EntityRendererProvider.Context context, int color) {
            return new ArcaneresearchProjectileRenderer<>(context, ORB_TEXTURE, 0.2F, color, true);
        }
    }
}
