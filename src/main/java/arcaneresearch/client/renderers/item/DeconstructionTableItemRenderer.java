package arcaneresearch.client.renderers.item;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.client.renderers.DeconstructionTablePlacement;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.init.ModItems;

 
public final class DeconstructionTableItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);

    private ItemStack thaumometer;

    public DeconstructionTableItemRenderer() {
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
        if (thaumometer == null) {
            thaumometer = new ItemStack(ModItems.THAUMOMETER.get());
        }
        LOGGER.once("deconstruction.item.thaumometer." + transform.name(), LogLevel.DEBUG,
                "deconstruction table item thaumometer ctx={} at={},{},{} scale={}",
                transform, DeconstructionTablePlacement.X, DeconstructionTablePlacement.Y,
                DeconstructionTablePlacement.Z, DeconstructionTablePlacement.SCALE);

        poseStack.pushPose();
        try {

            poseStack.translate(DeconstructionTablePlacement.X, DeconstructionTablePlacement.Y,
                    DeconstructionTablePlacement.Z);
            poseStack.scale(DeconstructionTablePlacement.SCALE, DeconstructionTablePlacement.SCALE,
                    DeconstructionTablePlacement.SCALE);
            ARItemRenderHelper.submitItem(buffer, poseStack, thaumometer, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, mc.level, 0);
        } finally {
            poseStack.popPose();
        }
    }
}
