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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import arcaneresearch.common.entities.projectile.EntityGolemDart;
public class GolemDartRenderer extends EntityRenderer<EntityGolemDart, AREntityRenderState> {
    private static final Identifier ARROW_TEXTURE =
            Identifier.parse("textures/entity/projectiles/arrow.png");
    public GolemDartRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    private static void quad(VertexConsumer builder, Matrix4f matrix, PoseStack.Pose normal,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float x4, float y4, float z4, float u4, float v4,
                             float nx, float ny, float nz, int packedLight) {
        builder.addVertex(matrix, x1, y1, z1).setColor(255, 255, 255, 255).setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(normal, nx, ny, nz);
        builder.addVertex(matrix, x2, y2, z2).setColor(255, 255, 255, 255).setUv(u2, v2)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(normal, nx, ny, nz);
        builder.addVertex(matrix, x3, y3, z3).setColor(255, 255, 255, 255).setUv(u3, v3)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(normal, nx, ny, nz);
        builder.addVertex(matrix, x4, y4, z4).setColor(255, 255, 255, 255).setUv(u4, v4)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(normal, nx, ny, nz);
    }
    
    public Identifier getTextureLocation(EntityGolemDart entity) {
        return ARROW_TEXTURE;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityGolemDart entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityGolemDart) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityGolemDart entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F;
        float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.rotate(Axis.YP.rotationDegrees(yaw));
        poseStack.rotate(Axis.ZP.rotationDegrees(pitch));
        float shake = (float) ((AbstractArrow) entity).shakeTime - partialTicks;
        if (shake > 0.0F) {
            float wobble = -Mth.sin(shake * 3.0F) * shake;
            poseStack.rotate(Axis.ZP.rotationDegrees(wobble));
        }
        poseStack.rotate(Axis.XP.rotationDegrees(45.0F));
        poseStack.scale(0.033F, 0.033F, 0.033F);
        poseStack.translate(-4.0F, 0.0F, 0.0F);
        VertexConsumer builder = buffer.getBuffer(RenderTypes.entityCutout(ARROW_TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        PoseStack.Pose normal = pose;
        float f2 = 0.0F;
        float f3 = 0.5F;
        float f4 = 0.0F;
        float f5 = 5.0F / 32.0F;
        float f6 = 0.0F;
        float f7 = 0.15625F;
        float f8 = 5.0F / 32.0F;
        float f9 = 10.0F / 32.0F;
        quad(builder, matrix, normal,
                -7.0F, -2.0F, -2.0F, f6, f8,
                -7.0F, -2.0F, 2.0F, f7, f8,
                -7.0F, 2.0F, 2.0F, f7, f9,
                -7.0F, 2.0F, -2.0F, f6, f9,
                1.0F, 0.0F, 0.0F, packedLight);
        quad(builder, matrix, normal,
                -7.0F, 2.0F, -2.0F, f6, f8,
                -7.0F, 2.0F, 2.0F, f7, f8,
                -7.0F, -2.0F, 2.0F, f7, f9,
                -7.0F, -2.0F, -2.0F, f6, f9,
                -1.0F, 0.0F, 0.0F, packedLight);
        for (int i = 0; i < 4; ++i) {
            poseStack.pushPose();
            poseStack.rotate(Axis.XP.rotationDegrees(90.0F * i));
            PoseStack.Pose bodyPose = poseStack.last();
            Matrix4f bodyMatrix = bodyPose.pose();
            PoseStack.Pose bodyNormal = bodyPose;
            quad(builder, bodyMatrix, bodyNormal,
                    -8.0F, -2.0F, 0.0F, f2, f4,
                    8.0F, -2.0F, 0.0F, f3, f4,
                    8.0F, 2.0F, 0.0F, f3, f5,
                    -8.0F, 2.0F, 0.0F, f2, f5,
                    0.0F, 0.0F, 1.0F, packedLight);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
