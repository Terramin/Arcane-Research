package arcaneresearch.client.renderers.tile;

import arcaneresearch.common.blocks.misc.Funnel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Renders the jar sitting inside the essentia funnel. */
public final class FunnelRenderer implements BlockEntityRenderer<Funnel.FunnelBlockEntity> {
    public FunnelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(Funnel.FunnelBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light, int overlay) {
        ItemStack stack = entity.getTheItem();
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.125D, 0.5D);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND,
                light, overlay, poseStack, buffer, entity.getLevel(),
                (int) entity.getBlockPos().asLong());
        poseStack.popPose();
    }
}
