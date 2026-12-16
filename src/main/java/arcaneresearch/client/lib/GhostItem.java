package arcaneresearch.client.lib;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;




public final class GhostItem {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private GhostItem() {
    }
    public static void render(ItemStack stack, ItemDisplayContext context, float alpha,
                              PoseStack poseStack, SubmitNodeCollector collector,
                              Level level, int packedLight) {
        if (stack.isEmpty()) {
            return;
        }
        try {
            ItemStackRenderState state = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver()
                    .updateForTopItem(state, stack, context, level, null, 0);
            state.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, 0);
        } catch (Throwable t) {
            LOGGER.warn("arcaneresearch: ghost item render failed", t);
        }
    }
}
