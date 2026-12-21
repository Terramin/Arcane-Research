package arcaneresearch.client.renderers.entity;

import arcaneresearch.client.renderers.ArcaneRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.EntitySpecialItem;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class SpecialItemRenderer extends EntityRenderer<ItemEntity> {
    private static final ResourceLocation BLANK =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/blank.png");

    private final ItemRenderer itemRenderer;
    private final Random random = new Random(245L);

    public SpecialItemRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    @Override
    public ResourceLocation getTextureLocation(ItemEntity entity) {
        return BLANK;
    }

    @Override
    public void render(ItemEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float bobOffs = entity instanceof EntitySpecialItem special ? special.bobOffs : 0.0F;
        float bob = Mth.sin((entity.getAge() + partialTicks) / 10.0F + bobOffs) * 0.1F + 0.1F;

        // Tendrils: same as original (offset bob + 0.15F, seed 245L)
        poseStack.pushPose();
        poseStack.translate(0.0D, bob + 0.15F, 0.0D);
        renderGlowingTendrils(entity, partialTicks, poseStack, buffer);
        poseStack.popPose();

        // Item: render like vanilla EntityItem (original delegated to RenderItem.doRender)
        ItemStack itemStack = entity.getItem();
        if (!itemStack.isEmpty()) {
            BakedModel bakedModel = this.itemRenderer.getModel(itemStack, entity.level(), null, entity.getId());
            float modelYScale = bakedModel.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y();
            poseStack.pushPose();
            poseStack.translate(0.0D, bob + 0.25F * modelYScale, 0.0D);
            poseStack.mulPose(Axis.YP.rotation(entity.getSpin(partialTicks)));
            this.itemRenderer.render(itemStack, ItemDisplayContext.GROUND, false, poseStack, buffer,
                    packedLight, OverlayTexture.NO_OVERLAY, bakedModel);
            poseStack.popPose();
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderGlowingTendrils(ItemEntity entity, float partialTicks,
                                       PoseStack poseStack, MultiBufferSource buffer) {
        random.setSeed(245L);
        int count = Minecraft.getInstance().options.graphicsMode().get().getId() >= 1 ? 10 : 5;
        float age = entity.getAge() / 500.0F;
        VertexConsumer vertexConsumer =
                buffer.getBuffer(ArcaneRenderTypes.orbTendrils());
        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + age * 360.0F));
            float scale = Math.min(entity.getAge(), 10) / 10.0F;
            float length = (random.nextFloat() * 20.0F + 5.0F) / 30.0F * scale;
            float width = (random.nextFloat() * 2.0F + 1.0F) / 30.0F * scale;
            Matrix4f matrix = poseStack.last().pose();
            vertexConsumer.vertex(matrix, 0.0F, 0.0F, 0.0F)
                    .color(255, 255, 255, 255)
                    .endVertex();
            vertexConsumer.vertex(matrix, (float) (-0.866 * width), length, (float) (-0.5 * width))
                    .color(255, 0, 255, 0)
                    .endVertex();
            vertexConsumer.vertex(matrix, (float) (0.866 * width), length, (float) (-0.5 * width))
                    .color(255, 0, 255, 0)
                    .endVertex();
            vertexConsumer.vertex(matrix, 0.0F, length, width)
                    .color(255, 0, 255, 0)
                    .endVertex();
            vertexConsumer.vertex(matrix, (float) (-0.866 * width), length, (float) (-0.5 * width))
                    .color(255, 0, 255, 0)
                    .endVertex();
            poseStack.popPose();
        }
    }
}
