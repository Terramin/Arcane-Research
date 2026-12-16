package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.client.renderers.tile.RiftMoverModels;

 
public class RiftMoverItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private final RiftMoverModels.Kind kind;

    public RiftMoverItemRenderer(RiftMoverModels.Kind kind) {
        this.kind = kind;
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
public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        applyDisplay(displayContext, poseStack);
        poseStack.translate(-0.5, -0.5, -0.5);
        RiftMoverModels.render(poseStack, buffer, kind, false, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void applyDisplay(ItemDisplayContext context, PoseStack poseStack) {
        switch (context) {
            case GUI -> {
                poseStack.rotate(com.mojang.math.Axis.XP.rotationDegrees(30.0F));
                poseStack.rotate(com.mojang.math.Axis.YP.rotationDegrees(225.0F));
                poseStack.scale(0.625F, 0.625F, 0.625F);
            }
            case FIXED -> poseStack.scale(0.5F, 0.5F, 0.5F);
            case GROUND -> poseStack.scale(0.25F, 0.25F, 0.25F);
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                poseStack.rotate(com.mojang.math.Axis.XP.rotationDegrees(75.0F));
                poseStack.rotate(com.mojang.math.Axis.YP.rotationDegrees(45.0F));
                poseStack.scale(0.375F, 0.375F, 0.375F);
            }
            case FIRST_PERSON_RIGHT_HAND -> {
                poseStack.rotate(com.mojang.math.Axis.YP.rotationDegrees(45.0F));
                poseStack.scale(0.4F, 0.4F, 0.4F);
            }
            case FIRST_PERSON_LEFT_HAND -> {
                poseStack.rotate(com.mojang.math.Axis.YP.rotationDegrees(225.0F));
                poseStack.scale(0.4F, 0.4F, 0.4F);
            }
            case HEAD -> poseStack.scale(0.625F, 0.625F, 0.625F);
            default -> poseStack.scale(0.625F, 0.625F, 0.625F);
        }
    }
}
