package arcaneresearch.client.renderers.entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import net.minecraft.util.LightCoordsUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
public class CultistPortalRenderer extends EntityRenderer<EntityCultistPortalLesser, AREntityRenderState> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/cultist_portal.png");
    public CultistPortalRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    
    public Identifier getTextureLocation(EntityCultistPortalLesser entity) {
        return TEXTURE;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityCultistPortalLesser entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityCultistPortalLesser) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityCultistPortalLesser entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (!entity.isActive()) {
            return;
        }
        renderPortal(entity, entity.activeCounter, entity.hurtTime, entity.pulse,
                entity.getHealth(), entity.getMaxHealth(), entity.getBbHeight(),
                partialTicks, poseStack, buffer);
    }
    protected void renderPortal(Entity entity, int activeCounter, int hurtTime, int pulse,
                                float health, float maxHealth, float height,
                                float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {
        poseStack.pushPose();
        long time = System.nanoTime() / 50000000L;
        float scaley = 1.4F;
        int activeFrames = (int) Math.min(50.0F, activeCounter + partialTicks);
        if (hurtTime > 0) {
            double hurtWobble = Math.sin(hurtTime * 72 * Math.PI / 180.0);
            scaley -= (float) (hurtWobble / 4.0);
            activeFrames += (int) (6.0 * hurtWobble);
        }
        if (pulse > 0) {
            double pulseWobble = Math.sin(pulse * 36 * Math.PI / 180.0);
            scaley += (float) (pulseWobble / 4.0);
            activeFrames += (int) (12.0 * pulseWobble);
        }
        float scale = activeFrames / 50.0F * 1.25F;
        float healthPercent = 1.0F - health / maxHealth;
        float m = healthPercent / 3.0F;
        float bob = Mth.sin(activeCounter / (5.0F - 12.0F * m)) * m + m;
        float bob2 = Mth.sin(activeCounter / (6.0F - 15.0F * m)) * m + m;
        float alpha = 1.0F - bob;
        scaley -= bob / 4.0F;
        scale -= bob2 / 3.0F;
        poseStack.translate(0.0, height / 2.0F, 0.0);
        poseStack.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
        int frame = 15 - (int) (time % 16);
        float minU = frame / 16.0F;
        float maxU = minU + 0.0625F;
        float minV = 0.0F;
        float maxV = 1.0F;
        RenderType renderType = ArcaneRenderTypes.translucentPortalDepthWrite(TEXTURE);
        VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        PoseStack.Pose normal = pose;
        int light = net.minecraft.util.LightCoordsUtil.pack(14, 0);
        vertex(vertexConsumer, matrix, normal, -scale, -scaley, 0, maxU, minV, alpha, light);
        vertex(vertexConsumer, matrix, normal, -scale, scaley, 0, maxU, maxV, alpha, light);
        vertex(vertexConsumer, matrix, normal, scale, scaley, 0, minU, maxV, alpha, light);
        vertex(vertexConsumer, matrix, normal, scale, -scaley, 0, minU, minV, alpha, light);
        poseStack.popPose();
    }
    private void vertex(VertexConsumer consumer, Matrix4f matrix, PoseStack.Pose normal,
                        float x, float y, float z, float u, float v, float alpha, int light) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(1.0F, 1.0F, 1.0F, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(normal, 0.0F, 0.0F, -1.0F)
                ;
    }
}
