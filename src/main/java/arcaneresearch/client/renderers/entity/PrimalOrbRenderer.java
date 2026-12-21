package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.projectile.EntityPrimalOrb;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class PrimalOrbRenderer extends EntityRenderer<EntityPrimalOrb> {
    public PrimalOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull EntityPrimalOrb entity) {
        return WandProjectileRender.PARTICLES;
    }

    @Override
    public void render(@NotNull EntityPrimalOrb orb, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        float fade = orb.tickCount / 80.0F;
        float grow = Math.max(0.001F, Math.min(orb.tickCount, 10) / 10.0F);
        Random random = new Random(orb.getId());
        int alpha = Math.max(0, (int) (255.0F * (1.0F - fade)));
        VertexConsumer tendrils = buffer.getBuffer(ArcaneRenderTypes.orbTendrils());
        poseStack.pushPose();
        for (int i = 0; i < 12; i++) {
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + fade * 360.0F));
            Matrix4f matrix = poseStack.last().pose();
            float length = (random.nextFloat() * 20.0F + 5.0F) / (30.0F / grow);
            float width = (random.nextFloat() * 2.0F + 1.0F) / (30.0F / grow);
            tendrils.vertex(matrix, 0.0F, 0.0F, 0.0F).color(255, 255, 255, alpha).endVertex();
            tendrils.vertex(matrix, -0.866F * width, length, -0.5F * width)
                    .color(255, 0, 255, 0).endVertex();
            tendrils.vertex(matrix, 0.866F * width, length, -0.5F * width)
                    .color(255, 0, 255, 0).endVertex();
        }
        poseStack.popPose();

        float u0 = (orb.tickCount % 13) / 16.0F;
        float u1 = u0 + 0.0624375F;
        WandProjectileRender.billboard(poseStack, buffer, this.entityRenderDispatcher.cameraOrientation(),
                u0, u1, 0.125F, 0.125F + 0.0624375F, 0.5F, 0.8F);
    }
}
