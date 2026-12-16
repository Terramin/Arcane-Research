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
import arcaneresearch.common.entities.projectile.EntityShockOrb;
import org.jetbrains.annotations.NotNull;

public class ShockOrbRenderer extends EntityRenderer<EntityShockOrb, AREntityRenderState> {
    public ShockOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    
    public @NotNull Identifier getTextureLocation(@NotNull EntityShockOrb entity) {
        return WandProjectileRender.PARTICLES;
    }

    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityShockOrb entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityShockOrb) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(@NotNull EntityShockOrb orb, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        float u0 = (1 + orb.tickCount % 6) / 8.0F;
        float u1 = u0 + 0.125F;
        float bob = Mth.sin(orb.tickCount / 5.0F) * 0.2F + 0.2F;
        WandProjectileRender.billboard(poseStack, buffer, Minecraft.getInstance().gameRenderer.mainCamera().rotation(),
                u0, u1, 0.875F, 1.0F, 1.0F + bob, 0.8F);
    }
}
