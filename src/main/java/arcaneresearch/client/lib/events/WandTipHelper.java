package arcaneresearch.client.lib.events;

import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.client.renderers.item.WandUseAnimation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class WandTipHelper {

    public static final float TIP_DZ_SIDE = -0.12F;
    public static final float TIP_DZ_BEAM = -0.16F;
    public static final float TIP_DX_BEAM = 0.25F;
    public static final float TIP_DY_BEAM = 0.04F;

    private WandTipHelper() {
    }

    public static boolean isRightHand(Player player) {
        InteractionHand hand = resolveHeldWandHand(player);
        if (hand == null) {
            hand = player.getUsedItemHand();
        }
        return (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
    }

    public static float charge(Player player) {
        if (!player.isUsingItem()) {
            return 0.0F;
        }
        ItemStack use = player.getUseItem();
        if (!(use.getItem() instanceof IFocusHost)) {
            return 0.0F;
        }
        float elapsed = (float) use.getUseDuration(player) - (float) player.getUseItemRemainingTicks();
        float f = elapsed / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        return Math.clamp(f, 0.0F, 1.0F);
    }

    public static Vec3 tipWorld(Player player, float partialTicks) {
        return tipWorld(player, partialTicks, 0.0F, 0.0F, 0.0F);
    }

    public static Vec3 tipWorld(Player player, float partialTicks,
                                float modelDx, float modelDy, float modelDz) {
        if (holdsCaster(player)) {
            return arcaneresearch.common.items.casters.CasterAim.origin(player);
        }

        Minecraft mc = Minecraft.getInstance();
        if (isFirstPerson(mc, player)) {
            Vec3 live = liveTip(player, modelDx, modelDy, modelDz);
            if (live != null) {
                return live;
            }
            Vec3 solved = solveTip(player, partialTicks, modelDx, modelDy, modelDz);
            if (solved != null) {
                return solved;
            }
        } else {
            return thirdPersonTip(player, partialTicks);
        }

        return fallbackTip(player, partialTicks);
    }

    private static boolean isFirstPerson(Minecraft mc, Player player) {
        return mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() == player;
    }

    private static boolean holdsCaster(Player player) {
        InteractionHand hand = resolveHeldWandHand(player);
        return hand != null && isCaster(player.getItemInHand(hand));
    }

    private static boolean isCaster(ItemStack stack) {
        return stack.getItem() instanceof IFocusHost host && host.isCaster();
    }

    private static InteractionHand resolveHeldWandHand(Player player) {
        // The hand actually using the focus wins: with a wand in the off hand and
        // another focus host (or caster) in the main hand, the old main-hand-first
        // order anchored the off-hand beam to the wrong hand.
        if (player.isUsingItem()) {
            InteractionHand useHand = player.getUsedItemHand();
            if (player.getItemInHand(useHand).getItem() instanceof IFocusHost) {
                return useHand;
            }
        }
        if (player.getMainHandItem().getItem() instanceof IFocusHost) {
            return InteractionHand.MAIN_HAND;
        }
        if (player.getOffhandItem().getItem() instanceof IFocusHost) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    private static Vec3 thirdPersonTip(Player player, float partialTicks) {
        Vec3 look = player.getViewVector(partialTicks);
        Vec3 right = new Vec3(-look.z, 0.0D, look.x);
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        double side = isRightHand(player) ? 0.32D : -0.32D;
        Vec3 base = new Vec3(player.getX(), player.getY() + player.getEyeHeight() * 0.8D, player.getZ());
        return base.add(look.scale(0.55D)).add(right.scale(side)).add(0.0D, 0.1D, 0.0D);
    }

    private static Vec3 liveTip(Player player, float modelDx, float modelDy, float modelDz) {
        InteractionHand hand = resolveHeldWandHand(player);
        if (hand == null) {
            return null;
        }
        // Never borrow the opposite hand's cached tip: it is half a block away and
        // made the off-hand (left) beam start beside the wand.
        return viewToWorld(player, hand, modelDx, modelDy, modelDz);
    }

    private static Vec3 viewToWorld(Player player, InteractionHand hand,
                                    float modelDx, float modelDy, float modelDz) {
        Vector3f view = new Vector3f();
        if (!WandUseAnimation.projectTip(player, hand, modelDx, modelDy, modelDz, view)) {
            return null;
        }
        return cameraSpaceToWorld(view);
    }

    static Vec3 viewToWorld(Vector3f view, org.joml.Quaternionf cameraRotation, Vec3 cameraPosition) {
        Vector3f transformed = new Vector3f(view).rotate(cameraRotation);
        return cameraPosition.add(transformed.x, transformed.y, transformed.z);
    }

    private static Vec3 cameraSpaceToWorld(Vector3f view) {
        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
        return viewToWorld(view, camera.rotation(), camera.position());
    }

    private static Vec3 solveTip(Player player, float partialTicks,
                                 float modelDx, float modelDy, float modelDz) {
        if (!(player instanceof LocalPlayer local)) {
            return null;
        }

        InteractionHand hand = resolveHeldWandHand(player);
        if (hand == null) {
            return null;
        }

        ItemStack handStack = player.getItemInHand(hand);
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float mirror = (float) side;

        WandUseAnimation.AnimState state = WandUseAnimation.resolveState(local, handStack, hand, partialTicks);
        PoseStack pose = new PoseStack();

        float bobX = Mth.lerp(partialTicks, local.xBobO, local.xBob);
        float bobY = Mth.lerp(partialTicks, local.yBobO, local.yBob);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees((local.getViewXRot(partialTicks) - bobX) * 0.1F)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees((local.getViewYRot(partialTicks) - bobY) * 0.1F)));
        WandUseAnimation.applyPoseOffset(pose, mirror);

        float equip = hand == InteractionHand.MAIN_HAND ? WandUseAnimation.lastEquipMain : WandUseAnimation.lastEquipOff;
        var swingDescription = player.getCurrentSwing();
        InteractionHand swinging = swingDescription == null ? InteractionHand.MAIN_HAND : swingDescription.hand();
        float swing = swinging == hand ? player.getSwingAnimation(partialTicks) : 0.0F;

        ItemStack useStack = local.getUseItem();
        boolean using = state != null && state.using();
        WandUseAnimation.applyBasePose(pose, local, arm, side, using, useStack, equip, swing, partialTicks);
        WandUseAnimation.applyModelBasis(pose, mirror, handStack);
        if (state != null) {
            WandUseAnimation.applyWaveBlock(pose, mirror, state.u(), state.tilt(), state.focusStack());
        }

        Matrix4f matrix = new Matrix4f(pose.last().pose());
        float tipY = WandUseAnimation.tipModelY(handStack);
        Vector4f point = new Vector4f(mirror * 0.5F + modelDx, tipY + modelDy,
                0.5F + modelDz, 1.0F);
        matrix.transform(point);
        return cameraSpaceToWorld(new Vector3f(point.x, point.y, point.z));
    }

    private static Vec3 fallbackTip(Player player, float partialTicks) {
        Vec3 eye = player.getEyePosition(partialTicks);
        Vec3 look = player.getViewVector(partialTicks);
        return eye.add(look.scale(1.0D));
    }
}
