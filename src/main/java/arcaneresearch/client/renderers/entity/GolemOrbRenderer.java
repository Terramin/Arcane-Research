package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.projectile.EntityGolemOrb;
public class GolemOrbRenderer extends EntityRenderer<EntityGolemOrb, AREntityRenderState> {
    private static final Identifier PARTICLES =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/base_particles.png");
    public GolemOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    
    public Identifier getTextureLocation(EntityGolemOrb entity) {
        return PARTICLES;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityGolemOrb entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityGolemOrb) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityGolemOrb entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        float bob = Mth.sin(entity.tickCount / 5.0F) * 0.2F + 0.2F;
        float scale = 1.0F + bob;
        poseStack.scale(scale, scale, scale);
        float f2 = (1 + entity.tickCount % 6) / 32.0F;
        float f3 = f2 + 0.03125F;
        float f4 = entity.isRed() ? 0.1875F : 0.21875F;
        float f5 = f4 + 0.03125F;
        float half = 0.5F;
        float height = 1.0F;
        VertexConsumer builder = buffer.getBuffer(RenderTypes.entityTranslucent(PARTICLES));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        PoseStack.Pose normal = pose;
        int light = 0xF000F0;
        float a = 0.8F;
        builder.addVertex(matrix, -half, -half, 0.0F).setColor(1.0F, 1.0F, 1.0F, a)
                .setUv(f2, f5).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F);
        builder.addVertex(matrix, height - half, -half, 0.0F).setColor(1.0F, 1.0F, 1.0F, a)
                .setUv(f3, f5).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F);
        builder.addVertex(matrix, height - half, height - half, 0.0F).setColor(1.0F, 1.0F, 1.0F, a)
                .setUv(f3, f4).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F);
        builder.addVertex(matrix, -half, height - half, 0.0F).setColor(1.0F, 1.0F, 1.0F, a)
                .setUv(f2, f4).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(normal, 0.0F, 1.0F, 0.0F);
        poseStack.popPose();
    }
}
