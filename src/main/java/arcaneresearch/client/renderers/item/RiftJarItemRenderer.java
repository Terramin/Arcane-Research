package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.RiftGeometry;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;

import java.util.ArrayList;
import java.util.List;

 



public final class RiftJarItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private final RiftGeometry geometry = new RiftGeometry();
    private int cachedSeed = Integer.MIN_VALUE;
    private int cachedSize = Integer.MIN_VALUE;
    private FluxRiftReconstructor cachedRift;

    public RiftJarItemRenderer() {
    }

     
    private FluxRiftReconstructor riftFor(ItemStack stack) {
        if (!BlockRiftJarItem.hasRift(stack)) {
            return null;
        }
        int seed = BlockRiftJarItem.getRiftSeed(stack);
        int size = BlockRiftJarItem.getRiftSize(stack);
        if (cachedRift == null || seed != cachedSeed || size != cachedSize) {
            cachedSeed = seed;
            cachedSize = size;
            cachedRift = new FluxRiftReconstructor(seed, size);
        }
        return cachedRift;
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
        FluxRiftReconstructor rift = riftFor(stack);
        if (rift != null && rift.getPoints().length > 2) {
            float time = (mc.level != null ? mc.level.getGameTime()
                    : mc.player != null ? mc.player.tickCount : 0) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            poseStack.pushPose();
            try {
                poseStack.translate(0.5, 0.375, 0.5);
                RiftGeometry.applyJarScale(poseStack, rift);
                geometry.render(poseStack, buffer, rift, 0.0f, time, 6);
            } finally {
                poseStack.popPose();
            }
        }
    }
}

