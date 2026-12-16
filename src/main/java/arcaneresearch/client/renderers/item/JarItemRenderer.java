package arcaneresearch.client.renderers.item;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.renderers.JarLabelRenderer;
import arcaneresearch.common.blocks.essentia.BlockJarItem;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

 






public final class JarItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);

    public JarItemRenderer() {
    }

    @Override
    public void submit(@org.jetbrains.annotations.Nullable ItemSpecialArg argument, PoseStack poseStack,
                       net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        ItemStack stack = argument == null ? ItemStack.EMPTY : argument.stack();
        ItemDisplayContext context = argument == null ? ItemDisplayContext.NONE : argument.context();
        this.renderByItem(stack, context, poseStack, buffer, lightCoords, overlayCoords);
        buffer.endBatch();
    }

    @Override
    public void getExtents(java.util.function.Consumer<org.joml.Vector3fc> output) {
    }

    @Override
    public ItemSpecialArg extractArgument(ItemStack stack) {
        return new ItemSpecialArg(stack, ItemDisplayContext.NONE);
    }

    public void renderByItem(ItemStack stack, ItemDisplayContext transform, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        float lift = JarItemGroundOffset.lift(transform);
        if (lift != 0.0F) {
            poseStack.translate(0.0F, lift, 0.0F);
        }
        
        
        int yaw = JarItemLabelSide.yawDegrees(transform);

        Aspect filter = BlockJarItem.getFilter(stack);
        if (filter == null) {
            return;
        }

        
        
        
        
        JarLabelPlacement.Placement place = JarLabelPlacement.fallback(false);
        String source = "fallback:no-face";

        LOGGER.once("item.jarlabel." + transform.name() + '.' + source, LogLevel.DEBUG,
                "jar label ctx={} side={} yaw={} aspect={} placement={} source={}",
                transform, JarItemLabelSide.name(yaw), yaw, filter.getTag(), place, source);

        poseStack.pushPose();
        try {
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.rotate(Axis.YP.rotationDegrees(yaw));
            JarLabelRenderer.renderPlaced(place.x(), place.y(), place.z(), place.half(),
                    null, filter, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }
}
