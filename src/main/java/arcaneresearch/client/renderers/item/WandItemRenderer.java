package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public final class WandItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    public WandItemRenderer() {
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
        WandItemModelRenderer.WandArg arg = WandItemModelRenderer.extract(stack);
        if (arg == null) {
            return;
        }
        poseStack.pushPose();
        WandItemModelRenderer.applySubmitTransform(poseStack);
        if (displayContext.firstPerson()) {
            net.minecraft.world.entity.HumanoidArm arm = displayContext.leftHand()
                    ? net.minecraft.world.entity.HumanoidArm.LEFT
                    : net.minecraft.world.entity.HumanoidArm.RIGHT;
            WandItemModelRenderer.captureTip(arg, poseStack, arm);
        }
        if (arg.rod().isStaff() && displayContext == ItemDisplayContext.GUI) {
            float k = 0.654523F;
            poseStack.scale(k, k, k);
            poseStack.translate(-0.749999F, -0.734566F, 0.651060F);
        }
        WandItemModelRenderer.draw(arg, poseStack, buffer, packedLight, true);
        poseStack.popPose();
    }
}
