package arcaneresearch.client.renderers.item;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import arcaneresearch.common.items.casters.ItemCaster;
import java.util.function.Consumer;
public class CasterItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    public CasterItemRenderer() {
    }
    public static void registerClientItemExtensions(Consumer<IClientItemExtensions> consumer) {
        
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
        ItemStack focusStack = getFocusStack(stack);
        if (focusStack != null && !focusStack.isEmpty()) {
            renderFocusOnGauntlet(focusStack, displayContext, poseStack, buffer, packedLight, packedOverlay);
        }
    }
    private void renderFocusOnGauntlet(ItemStack focusStack, ItemDisplayContext displayContext,
                                       PoseStack poseStack, MultiBufferSource buffer,
                                       int packedLight, int packedOverlay) {
        poseStack.pushPose();
        float cx = 8.0f / 16.0f;
        float cy = 4.5f / 16.0f;
        float cz = 10.25f / 16.0f;
        switch (displayContext) {
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                poseStack.translate(0.0625f, -0.125f, 0.0625f);
                poseStack.rotate(Axis.XP.rotationDegrees(-90));
                poseStack.rotate(Axis.ZP.rotationDegrees(180));
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                poseStack.translate(0.125f, -0.0625f, 0.3125f);
                poseStack.rotate(Axis.XP.rotationDegrees(-90));
                poseStack.rotate(Axis.ZP.rotationDegrees(180));
                poseStack.scale(0.6f, 0.6f, 0.6f);
            }
            case GUI -> {
                poseStack.translate(-0.375f, -0.3125f, 0.0f);
                poseStack.rotate(Axis.YP.rotationDegrees(180));
                poseStack.rotate(Axis.XP.rotationDegrees(90));
                poseStack.scale(0.75f, 0.75f, 0.75f);
            }
            case GROUND -> {
                poseStack.translate(0.0f, -0.5f, 0.0f);
                poseStack.rotate(Axis.YP.rotationDegrees(180));
                poseStack.rotate(Axis.XP.rotationDegrees(90));
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
            case FIXED -> {
                poseStack.translate(0.0f, -0.5f, 0.0f);
                poseStack.rotate(Axis.YP.rotationDegrees(180));
                poseStack.rotate(Axis.XP.rotationDegrees(90));
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
            default -> {
                poseStack.translate(cx, cy, cz);
                poseStack.rotate(Axis.XP.rotationDegrees(90));
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
        }
        ARItemRenderHelper.submitItem(buffer, poseStack, focusStack, ItemDisplayContext.FIXED, packedLight, packedOverlay, Minecraft.getInstance().level, 0);
        poseStack.popPose();
    }
    private ItemStack getFocusStack(ItemStack casterStack) {
        if (casterStack.getItem() instanceof ItemCaster caster) {
            return caster.getFocusStack(casterStack);
        }
        return ItemStack.EMPTY;
    }
}