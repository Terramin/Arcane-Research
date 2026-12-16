package arcaneresearch.client.renderers.item;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import arcaneresearch.common.items.tools.elemental.ElementalSwordItem;
public final class SwordBlockAnimation {
    public static final IClientItemExtensions HAND_EXTENSION = new IClientItemExtensions() {
        @Override
        public boolean applyCustomHandTransform(PoseStack poseStack,
                                                net.minecraft.client.renderer.state.level.PlayerRenderState playerRenderState,
                                                HumanoidArm arm, ItemStack stack, float partialTick,
                                                float equipProcess, float swingProcess) {
            if (stack.isEmpty() || !(stack.getItem() instanceof ElementalSwordItem)) {
                return false;
            }
            net.minecraft.client.renderer.entity.state.AvatarRenderState avatar = playerRenderState.avatarRenderState;
            if (avatar == null || !avatar.isUsingItem
                    || avatar.useItemHand.asArm(avatar.mainArm) != arm) {
                return false;
            }
            int i = arm == HumanoidArm.RIGHT ? 1 : -1;
            poseStack.translate((float) i * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
            poseStack.translate((float) i * -0.5F, 0.2F, 0.0F);
            poseStack.rotate(Axis.YP.rotationDegrees((float) i * 30.0F));
            poseStack.rotate(Axis.XP.rotationDegrees(-80.0F));
            poseStack.rotate(Axis.YP.rotationDegrees((float) i * 60.0F));
            return true;
        }
    };
    private SwordBlockAnimation() {
    }
}
