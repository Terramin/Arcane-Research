package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.client.renderers.tile.RiftMonitorMeter;

/** Item model of the Extradimensional Monitor with the thaumometer meter on top. */
@OnlyIn(Dist.CLIENT)
public final class RiftMonitorItemRenderer extends BlockEntityWithoutLevelRenderer {
    public RiftMonitorItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transform, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel base = mc.getItemRenderer().getModel(stack, mc.level, mc.player, 0);
        if (base instanceof CustomRendererItemModel wrapper) {
            base = wrapper.base();
        }
        ItemOverrides overrides = base.getOverrides();
        if (overrides != null) {
            BakedModel resolved = overrides.resolve(base, stack, mc.level, mc.player, 0);
            if (resolved != null) {
                base = resolved;
            }
        }
        for (BakedModel pass : base.getRenderPasses(stack, true)) {
            for (RenderType type : pass.getRenderTypes(stack, true)) {
                mc.getItemRenderer().renderModelLists(pass, stack, packedLight, packedOverlay,
                        poseStack, buffer.getBuffer(type));
            }
        }

        // Same placement as the meter in the block entity renderer.
        RiftMonitorMeter.renderAtRest(poseStack, buffer, packedLight, packedOverlay, mc.level);
    }
}
