package arcaneresearch.client.renderers.entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import arcaneresearch.common.entities.projectile.EntityEmber;
import org.jetbrains.annotations.NotNull;

public class EmberRenderer extends EntityRenderer<EntityEmber, AREntityRenderState> {
    public EmberRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    
    public @NotNull Identifier getTextureLocation(@NotNull EntityEmber entity) {
        return WandProjectileRender.PARTICLES;
    }

    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityEmber entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityEmber) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(@NotNull EntityEmber ember, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        int duration = Math.max(1, ember.duration);
        float progress = Math.clamp(ember.tickCount / (float) duration, 0.0F, 1.0F);
        int frame = Math.clamp((int) (8.0F * progress), 0, 7);
        float u0 = (7 + frame) / 16.0F;
        float u1 = u0 + 0.0625F;
        WandProjectileRender.billboard(poseStack, buffer, Minecraft.getInstance().gameRenderer.mainCamera().rotation(),
                u0, u1, 0.5625F, 0.625F, 0.25F + progress, 0.9F);
    }
}
