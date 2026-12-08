package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.common.entities.projectile.EntityEmber;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class EmberRenderer extends EntityRenderer<EntityEmber> {
    public EmberRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull EntityEmber entity) {
        return WandProjectileRender.PARTICLES;
    }

    @Override
    public void render(@NotNull EntityEmber ember, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        int duration = Math.max(1, ember.duration);
        float progress = Mth.clamp(ember.tickCount / (float) duration, 0.0F, 1.0F);
        int frame = Mth.clamp((int) (8.0F * progress), 0, 7);
        float u0 = (7 + frame) / 16.0F;
        float u1 = u0 + 0.0625F;
        WandProjectileRender.billboard(poseStack, buffer, this.entityRenderDispatcher.cameraOrientation(),
                u0, u1, 0.5625F, 0.625F, 0.25F + progress, 0.9F);
    }
}
