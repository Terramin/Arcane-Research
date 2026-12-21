package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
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
import net.minecraft.util.RandomSource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.projectile.EntityEldritchOrb;
public class EldritchOrbRenderer extends EntityRenderer<EntityEldritchOrb, AREntityRenderState> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/base_particles.png");
    private final RandomSource random = RandomSource.create();
    public EldritchOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    
    public Identifier getTextureLocation(EntityEldritchOrb entity) {
        return TEXTURE;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityEldritchOrb entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityEldritchOrb) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords, camera.orientation);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityEldritchOrb entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight, org.joml.Quaternionf cameraOrientation) {
        random.setSeed(187L);
        poseStack.pushPose();
        float age = entity.tickCount + partialTicks;
        float scale = Math.min(entity.tickCount, 10) / 10.0f;
        renderTendrils(poseStack, buffer, age, scale);
        renderOrbSprite(entity, poseStack, buffer, age, cameraOrientation);
        poseStack.popPose();
    }
    private void renderTendrils(PoseStack poseStack, MultiBufferSource buffer,
                                float age, float scale) {
        VertexConsumer vertexConsumer = buffer.getBuffer(
                arcaneresearch.client.renderers.ArcaneRenderTypes.orbTendrils());
        float spin = age / 80.0F * 360.0F;
        for (int i = 0; i < 12; i++) {
            poseStack.pushPose();
            poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0f));
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
            poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0f));
            poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0f));
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
            poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0f + spin));
            float length = (random.nextFloat() * 20.0f + 5.0f) / 30.0f * scale;
            float width = (random.nextFloat() * 2.0f + 1.0f) / 30.0f * scale;
            Matrix4f matrix = poseStack.last().pose();
            
            
            float ax = (float) (-0.866 * width);
            float bx = (float) (0.866 * width);
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(255, 255, 255, 255);
            vertexConsumer.addVertex(matrix, ax, length, -0.5f * width).setColor(64, 64, 64, 255);
            vertexConsumer.addVertex(matrix, bx, length, -0.5f * width).setColor(64, 64, 64, 255);
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(255, 255, 255, 255);
            vertexConsumer.addVertex(matrix, bx, length, -0.5f * width).setColor(64, 64, 64, 255);
            vertexConsumer.addVertex(matrix, 0, length, 1.0f * width).setColor(64, 64, 64, 255);
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(255, 255, 255, 255);
            vertexConsumer.addVertex(matrix, 0, length, 1.0f * width).setColor(64, 64, 64, 255);
            vertexConsumer.addVertex(matrix, ax, length, -0.5f * width).setColor(64, 64, 64, 255);
            poseStack.popPose();
        }
    }
    private void renderOrbSprite(EntityEldritchOrb entity, PoseStack poseStack,
                                 MultiBufferSource buffer, float age, org.joml.Quaternionf cameraOrientation) {
        poseStack.pushPose();
        poseStack.rotate(cameraOrientation);
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.75f, 0.75f, 0.75f);
        VertexConsumer vertexConsumer = buffer.getBuffer(
                RenderTypes.entityTranslucentEmissive(TEXTURE));
        int frame = entity.tickCount % 13;
        float u0 = frame / 64.0f;
        float u1 = u0 + 1.0f / 64.0f;
        float v0 = 3.0f / 64.0f;
        float v1 = v0 + 1.0f / 64.0f;
        float size = 0.5f;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        PoseStack.Pose normal = pose;
        vertexConsumer.addVertex(matrix, -size, -size, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u0, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(normal, 0, 1, 0)
                ;
        vertexConsumer.addVertex(matrix, size, -size, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(normal, 0, 1, 0)
                ;
        vertexConsumer.addVertex(matrix, size, size, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u1, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(normal, 0, 1, 0)
                ;
        vertexConsumer.addVertex(matrix, -size, size, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u0, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(normal, 0, 1, 0)
                ;
        poseStack.popPose();
    }
}
