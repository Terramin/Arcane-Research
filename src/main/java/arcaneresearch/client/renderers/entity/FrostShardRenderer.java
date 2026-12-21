package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.projectile.EntityFrostShard;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class FrostShardRenderer extends EntityRenderer<EntityFrostShard> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/frostshard.png");
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "models/obj/orb.obj");

    public FrostShardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull EntityFrostShard entity) {
        return TEXTURE;
    }

    @Override
    public void render(@NotNull EntityFrostShard shard, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) {
            return;
        }
        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.objTranslucent(TEXTURE));
        Random rnd = new Random(shard.getId());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, shard.yRotO, shard.getYRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, shard.xRotO, shard.getXRot())));
        float base = shard.getDamage() * 0.1F;
        poseStack.scale(base + rnd.nextFloat() * 0.1F,
                base + rnd.nextFloat() * 0.1F,
                base + rnd.nextFloat() * 0.1F);
        model.renderGroup(poseStack, consumer, "orb", packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
