package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.common.entities.projectile.EntityShockOrb;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class ShockOrbRenderer extends EntityRenderer<EntityShockOrb> {
    public ShockOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull EntityShockOrb entity) {
        return WandProjectileRender.PARTICLES;
    }

    @Override
    public void render(@NotNull EntityShockOrb orb, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        float u0 = (1 + orb.tickCount % 6) / 8.0F;
        float u1 = u0 + 0.125F;
        float bob = Mth.sin(orb.tickCount / 5.0F) * 0.2F + 0.2F;
        WandProjectileRender.billboard(poseStack, buffer, this.entityRenderDispatcher.cameraOrientation(),
                u0, u1, 0.875F, 1.0F, 1.0F + bob, 0.8F);
    }
}
