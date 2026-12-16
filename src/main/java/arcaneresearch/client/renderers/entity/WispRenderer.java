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
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.entities.monster.EntityWisp;
public class WispRenderer extends EntityRenderer<EntityWisp, AREntityRenderState> {
    private static final Identifier PARTICLES_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/base_particles.png");
    private static final Identifier NODE_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/auranodes.png");
    public WispRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    
    public Identifier getTextureLocation(EntityWisp entity) {
        return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityWisp entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityWisp) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityWisp entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.isDeadOrDying()) {
            return;
        }
        int color = 0;
        Aspect aspect = entity.getAspect();
        if (aspect != null) {
            color = aspect.getColor();
        }
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        poseStack.pushPose();
        poseStack.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
        int frame = entity.tickCount % 16;
        VertexConsumer particles = buffer.getBuffer(RenderTypes.entityTranslucentEmissive(PARTICLES_TEXTURE));
        renderQuad(poseStack, particles, 0.4F, 1.0F, 1.0F, 1.0F, 1.0F, 64, 512 + frame, packedLight);
        renderQuad(poseStack, particles, 0.75F, 1.0F, 1.0F, 1.0F, 0.25F, 64, 320 + frame, packedLight);
        VertexConsumer node = buffer.getBuffer(RenderTypes.entityTranslucentEmissive(NODE_TEXTURE));
        renderQuad(poseStack, node, 0.75F, red, green, blue, 0.5F, 32, 800 + frame, packedLight);
        poseStack.popPose();
    }
    private void renderQuad(PoseStack poseStack, VertexConsumer vertexConsumer,
                            float size, float red, float green, float blue, float alpha,
                            int grid, int frame, int packedLight) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        PoseStack.Pose normal = pose;
        int xm = frame % grid;
        int ym = frame / grid;
        float u0 = xm / (float) grid;
        float u1 = u0 + 1.0F / grid;
        float v0 = ym / (float) grid;
        float v1 = v0 + 1.0F / grid;
        int light = 0xF000F0;
        vertexConsumer.addVertex(matrix, -size, -size, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        vertexConsumer.addVertex(matrix, size, -size, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u0, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        vertexConsumer.addVertex(matrix, size, size, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u0, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
        vertexConsumer.addVertex(matrix, -size, size, 0.0F)
                .setColor(red, green, blue, alpha)
                .setUv(u1, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F)
                ;
    }
}
