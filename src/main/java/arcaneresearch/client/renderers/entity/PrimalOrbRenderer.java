package arcaneresearch.client.renderers.entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.projectile.EntityPrimalOrb;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class PrimalOrbRenderer extends EntityRenderer<EntityPrimalOrb, AREntityRenderState> {
    public PrimalOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    
    public @NotNull Identifier getTextureLocation(@NotNull EntityPrimalOrb entity) {
        return WandProjectileRender.PARTICLES;
    }

    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityPrimalOrb entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityPrimalOrb) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(@NotNull EntityPrimalOrb orb, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        float fade = orb.tickCount / 80.0F;
        float grow = Math.max(0.001F, Math.min(orb.tickCount, 10) / 10.0F);
        Random random = new Random(orb.getId());
        int alpha = Math.max(0, (int) (255.0F * (1.0F - fade)));
        VertexConsumer tendrils = buffer.getBuffer(ArcaneRenderTypes.orbTendrils());
        poseStack.pushPose();
        for (int i = 0; i < 12; i++) {
            poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + fade * 360.0F));
            Matrix4f matrix = poseStack.last().pose();
            float length = (random.nextFloat() * 20.0F + 5.0F) / (30.0F / grow);
            float width = (random.nextFloat() * 2.0F + 1.0F) / (30.0F / grow);
            tendrils.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, alpha);
            tendrils.addVertex(matrix, -0.866F * width, length, -0.5F * width)
                    .setColor(255, 0, 255, 0);
            tendrils.addVertex(matrix, 0.866F * width, length, -0.5F * width)
                    .setColor(255, 0, 255, 0);
        }
        poseStack.popPose();

        float u0 = (orb.tickCount % 13) / 16.0F;
        float u1 = u0 + 0.0624375F;
        WandProjectileRender.billboard(poseStack, buffer, Minecraft.getInstance().gameRenderer.mainCamera().rotation(),
                u0, u1, 0.125F, 0.125F + 0.0624375F, 0.5F, 0.8F);
    }
}
