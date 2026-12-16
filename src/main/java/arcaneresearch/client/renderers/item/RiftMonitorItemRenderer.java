package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.client.renderers.tile.RiftMonitorMeter;

 
public final class RiftMonitorItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    public RiftMonitorItemRenderer() {
    }

    
        @Override
    public void submit(@org.jetbrains.annotations.Nullable ItemSpecialArg argument, PoseStack poseStack,
                       net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        ItemStack stack = argument == null ? ItemStack.EMPTY : argument.stack();
        ItemDisplayContext context = argument == null ? ItemDisplayContext.NONE : argument.context();
        this.renderByItem(stack, context, poseStack, buffer,
                lightCoords, overlayCoords);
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
        Minecraft mc = Minecraft.getInstance();
        
        
        
        
        RiftMonitorMeter.renderAtRest(poseStack, buffer, packedLight, packedOverlay, mc.level);
    }
}
