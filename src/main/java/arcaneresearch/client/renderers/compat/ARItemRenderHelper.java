package arcaneresearch.client.renderers.compat;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import arcaneresearch.client.renderers.compat.MultiBufferSource;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

 
public final class ARItemRenderHelper {
    private ARItemRenderHelper() {
    }

    public static void submitItem(SubmitNodeCollector collector, PoseStack poseStack, ItemStack stack,
                                  ItemDisplayContext displayContext, int lightCoords, int overlayCoords,
                                  @Nullable Level level, int seed) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver()
                .updateForTopItem(state, stack, displayContext, level, null, seed);
        state.submit(poseStack, collector, lightCoords, overlayCoords, 0);
    }

    public static void submitItem(SubmitNodeCollector collector, PoseStack poseStack, ItemStack stack,
                                  ItemDisplayContext displayContext, int lightCoords, @Nullable Level level) {
        submitItem(collector, poseStack, stack, displayContext, lightCoords, OverlayTexture.NO_OVERLAY, level, 0);
    }

    public static void submitItem(MultiBufferSource buffer, PoseStack poseStack, ItemStack stack,
                                  ItemDisplayContext displayContext, int lightCoords, int overlayCoords,
                                  @Nullable Level level, int seed) {
        if (buffer instanceof MultiBufferSource.BufferSource source) {
            submitItem(source.collector(), poseStack, stack, displayContext, lightCoords, overlayCoords, level, seed);
        }
    }
}
