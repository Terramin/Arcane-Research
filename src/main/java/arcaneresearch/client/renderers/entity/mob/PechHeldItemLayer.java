package arcaneresearch.client.renderers.entity.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.client.models.entity.PechModel;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import arcaneresearch.common.entities.monster.EntityPech;

public class PechHeldItemLayer extends RenderLayer<ARLivingEntityRenderState, PechModel> {
    private final ItemModelResolver itemModelResolver;

    public PechHeldItemLayer(RenderLayerParent<ARLivingEntityRenderState, PechModel> renderer,
                             ItemModelResolver itemModelResolver) {
        super(renderer);
        this.itemModelResolver = itemModelResolver;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight,
                       ARLivingEntityRenderState state, float yRot, float xRot) {
        EntityPech entity = (EntityPech) state.entity;
        boolean flag = entity.getMainArm() == HumanoidArm.RIGHT;
        ItemStack itemstack = flag ? entity.getOffhandItem() : entity.getMainHandItem();
        ItemStack itemstack2 = flag ? entity.getMainHandItem() : entity.getOffhandItem();
        if (!itemstack.isEmpty() || !itemstack2.isEmpty()) {
            poseStack.pushPose();
            if (state.isBaby) {
                poseStack.translate(0.0F, 0.625F, 0.0F);
                poseStack.rotate(Axis.XP.rotationDegrees(20.0F));
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }
            renderHeldItem(entity, itemstack2, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    HumanoidArm.RIGHT, poseStack, submitNodeCollector, packedLight, state);
            renderHeldItem(entity, itemstack, ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                    HumanoidArm.LEFT, poseStack, submitNodeCollector, packedLight, state);
            poseStack.popPose();
        }
    }

    private void renderHeldItem(net.minecraft.world.entity.LivingEntity entity, ItemStack stack, ItemDisplayContext transform,
                                HumanoidArm side, PoseStack poseStack,
                                SubmitNodeCollector submitNodeCollector, int packedLight,
                                ARLivingEntityRenderState state) {
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        getParentModel().translateToHand(state, side, poseStack);
        poseStack.translate(0.0F, -0.1F, 0.0625F);
        if (stack.getItem() instanceof BowItem) {
            poseStack.translate(-0.075F, -0.1F, 0.0F);
        }
        if (entity.isShiftKeyDown()) {
            poseStack.translate(0.0F, 0.2F, 0.0F);
        }
        poseStack.rotate(Axis.XP.rotationDegrees(-90.0F));
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
        boolean left = side == HumanoidArm.LEFT;
        poseStack.translate(left ? -0.0625F : 0.0625F, 0.125F, -0.625F);
        ItemStackRenderState itemState = new ItemStackRenderState();
        this.itemModelResolver.updateForLiving(itemState, stack, transform, entity);
        itemState.submit(poseStack, submitNodeCollector, packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }

    @SuppressWarnings("unused")
    private boolean shouldCombineTextures() {
        return false;
    }
}
