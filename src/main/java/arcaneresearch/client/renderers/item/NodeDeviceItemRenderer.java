package arcaneresearch.client.renderers.item;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.client.renderers.tile.StabilizerRenderer;
import arcaneresearch.common.items.aura.ItemNodeDevice;
import arcaneresearch.client.renderers.tile.NodeConverterRenderer;
public class NodeDeviceItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private final ItemNodeDevice.Kind kind;
    public NodeDeviceItemRenderer(ItemNodeDevice.Kind kind) {
        this.kind = kind;
    }
    
        @Override
    public void submit(@org.jetbrains.annotations.Nullable ItemSpecialArg argument, PoseStack poseStack,
                       net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector,
                MultiBufferSource.Policy.STRICT_PER_RUN);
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
public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        poseStack.pushPose();
        if (displayContext == ItemDisplayContext.GROUND) {
            poseStack.translate(0.0D, 0.15D, 0.0D);
        }
        poseStack.translate(0.5D, 0.5D, 0.5D);
        applyDisplay(displayContext, poseStack);
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        switch (kind) {
            case ADVANCED -> {
                poseStack.translate(0.0D, 0.125D, 0.0D);
                StabilizerRenderer.renderDevice(poseStack, buffer,
                        20, 2, packedLight, packedOverlay, false);
            }
            case TRANSDUCER, CONVERTER -> {
                poseStack.translate(0.0D, -0.1D, 0.0D);
                NodeConverterRenderer.renderDevice(poseStack, buffer,
                        20, 0, packedLight, packedOverlay);
            }
            case RELAY -> {
                
                
                
                poseStack.translate(0.5D, 0.17D, 0.5D);
                arcaneresearch.client.renderers.tile.VisRelayRenderer.renderDevice(
                        poseStack, buffer, 0xFFFFFF, packedLight, packedOverlay);
            }
            default -> {
                poseStack.translate(0.0D, 0.125D, 0.0D);
                StabilizerRenderer.renderDevice(poseStack, buffer,
                        20, 1, packedLight, packedOverlay, false);
            }
        }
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
