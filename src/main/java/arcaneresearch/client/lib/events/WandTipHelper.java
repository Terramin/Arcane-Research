package arcaneresearch.client.lib.events;

import javax.annotation.Nullable;

import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.client.renderers.item.WandPose;
import arcaneresearch.client.renderers.item.WandTipTracker;
import arcaneresearch.client.renderers.item.WandUseAnimation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

/**
 * Resolves where the wand's focus tip is in world space.
 *
 * <p>Coordinate spaces:
 * <ul>
 *   <li>{@code HAND}: the item renderer's pose space after the hand transform.
 *       Probe points are expressed in it ({@code mirror * 0.5, tipY, 0.5}).</li>
 *   <li>{@code CAMERA}: view space. The hand pose is already camera-relative on
 *       1.20.1; captured tip matrices live here.</li>
 *   <li>{@code WORLD}: {@code CAMERA} rotated by the camera rotation and translated
 *       by the camera position.</li>
 * </ul>
 */
@OnlyIn(Dist.CLIENT)
public final class WandTipHelper {

    public static final float TIP_DZ_SIDE = -0.12F;
    public static final float TIP_DZ_BEAM = -0.16F;
    public static final float TIP_DX_BEAM = 0.25F;
    public static final float TIP_DY_BEAM = 0.04F;

    /**
     * 180-degree view convention between the hand pose space and the camera space.
     * 1.20.1's camera-relative hand pose is rotated 180 degrees around Y, so X and Z
     * are negated. Kept as one switch so an in-game A/B can flip it without touching
     * the math.
     */
    static final boolean NEGATE_VIEW_XZ = true;

    private WandTipHelper() {
    }

    /** Hand, arm, mirror sign and stack resolved once per {@link #tipWorld} call. */
    private record TipContext(InteractionHand hand, HumanoidArm arm, int side, ItemStack stack) {
    }

    public static boolean isRightHand(Player player) {
        return isRightHand(player, resolveContext(player));
    }

    public static float charge(Player player) {
        if (!player.isUsingItem()) {
            return 0.0F;
        }
        ItemStack use = player.getUseItem();
        if (!(use.getItem() instanceof IFocusHost)) {
            return 0.0F;
        }
        float elapsed = (float) use.getUseDuration() - (float) player.getUseItemRemainingTicks();
        float f = elapsed / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        return Mth.clamp(f, 0.0F, 1.0F);
    }

    public static Vec3 tipWorld(Player player, float partialTicks) {
        return tipWorld(player, partialTicks, 0.0F, 0.0F, 0.0F);
    }

    public static Vec3 tipWorld(Player player, float partialTicks,
                                float modelDx, float modelDy, float modelDz) {
        TipContext ctx = resolveContext(player);
        if (holdsCaster(player, ctx)) {
            return arcaneresearch.common.items.casters.CasterAim.origin(player);
        }

        Minecraft mc = Minecraft.getInstance();
        if (isFirstPerson(mc, player)) {
            Vec3 live = liveTip(player, ctx, modelDx, modelDy, modelDz);
            if (live != null) {
                return live;
            }
            Vec3 solved = solveTip(player, ctx, partialTicks, modelDx, modelDy, modelDz);
            if (solved != null) {
                return solved;
            }
        } else {
            return thirdPersonTip(player, ctx, partialTicks);
        }

        return fallbackTip(player, partialTicks);
    }

    private static boolean isFirstPerson(Minecraft mc, Player player) {
        return mc.options.getCameraType().isFirstPerson() && mc.cameraEntity == player;
    }

    @Nullable
    private static TipContext resolveContext(Player player) {
        InteractionHand hand = resolveHeldWandHand(player);
        if (hand == null) {
            return null;
        }
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        return new TipContext(hand, arm, arm == HumanoidArm.RIGHT ? 1 : -1, player.getItemInHand(hand));
    }

    private static boolean holdsCaster(Player player, @Nullable TipContext ctx) {
        if (ctx == null) {
            return isCaster(player.getMainHandItem()) || isCaster(player.getOffhandItem());
        }
        // 1.20.1 checked both hands: a caster in either hand wins over the tip hand.
        InteractionHand other = ctx.hand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        return isCaster(ctx.stack()) || isCaster(player.getItemInHand(other));
    }

    private static boolean isCaster(ItemStack stack) {
        return stack.getItem() instanceof IFocusHost host && host.isCaster();
    }

    private static InteractionHand resolveHeldWandHand(Player player) {
        if (player.getMainHandItem().getItem() instanceof IFocusHost) {
            return InteractionHand.MAIN_HAND;
        }
        if (player.getOffhandItem().getItem() instanceof IFocusHost) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    private static boolean isRightHand(Player player, @Nullable TipContext ctx) {
        InteractionHand hand = ctx != null ? ctx.hand() : player.getUsedItemHand();
        return (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
    }

    private static Vec3 thirdPersonTip(Player player, @Nullable TipContext ctx, float partialTicks) {
        Vec3 look = player.getViewVector(partialTicks);
        double rightX = -look.z;
        double rightZ = look.x;
        double rightLengthSqr = rightX * rightX + rightZ * rightZ;
        if (rightLengthSqr < 1.0E-6D) {
            rightX = 1.0D;
            rightZ = 0.0D;
        } else {
            double rightLength = Math.sqrt(rightLengthSqr);
            rightX /= rightLength;
            rightZ /= rightLength;
        }
        double side = isRightHand(player, ctx) ? 0.32D : -0.32D;
        // Same left-to-right double arithmetic as the old Vec3 chain, but one Vec3.
        // right.y is always zero, so it contributes nothing before the +0.1 offset.
        return new Vec3(
                player.getX() + look.x * 0.55D + rightX * side,
                player.getY() + player.getEyeHeight() * 0.8D + look.y * 0.55D + 0.1D,
                player.getZ() + look.z * 0.55D + rightZ * side);
    }

    @Nullable
    private static Vec3 liveTip(Player player, @Nullable TipContext ctx,
                                float modelDx, float modelDy, float modelDz) {
        if (ctx == null) {
            return null;
        }
        Vec3 world = projectToWorld(player, ctx.hand(), modelDx, modelDy, modelDz);
        if (world != null) {
            return world;
        }
        InteractionHand other = ctx.hand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        return projectToWorld(player, other, modelDx, modelDy, modelDz);
    }

    @Nullable
    private static Vec3 projectToWorld(Player player, InteractionHand hand,
                                       float modelDx, float modelDy, float modelDz) {
        Vector3f view = new Vector3f();
        if (!WandUseAnimation.projectTip(player, hand, modelDx, modelDy, modelDz, view)) {
            return null;
        }
        return cameraSpaceToWorld(view);
    }

    /**
     * Rotates a {@code CAMERA} vector into {@code WORLD} and adds the camera position.
     * The vector is consumed (rotated in place): every caller owns it.
     */
    static Vec3 viewToWorld(Vector3f view, Quaternionfc cameraRotation, Vec3 cameraPosition) {
        if (NEGATE_VIEW_XZ) {
            view.x = -view.x;
            view.z = -view.z;
        }
        view.rotate(cameraRotation);
        return cameraPosition.add(view.x, view.y, view.z);
    }

    private static Vec3 cameraSpaceToWorld(Vector3f view) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        return viewToWorld(view, camera.rotation(), camera.getPosition());
    }

    @Nullable
    private static Vec3 solveTip(Player player, @Nullable TipContext ctx, float partialTicks,
                                 float modelDx, float modelDy, float modelDz) {
        if (!(player instanceof LocalPlayer local) || ctx == null) {
            return null;
        }
        InteractionHand hand = ctx.hand();
        ItemStack handStack = ctx.stack();
        HumanoidArm arm = ctx.arm();
        float mirror = (float) ctx.side();

        WandUseAnimation.AnimState state = WandUseAnimation.resolveState(local, handStack, hand, partialTicks);
        WandTipTracker.Snapshot snapshot = WandTipTracker.instance().snapshot(arm, local);
        float equip = snapshot != null ? snapshot.equip() : 0.0F;
        float swing = snapshot != null ? snapshot.swing() : swing(local, hand, partialTicks);
        boolean using = state != null;
        ItemStack useStack = state != null ? state.focusStack() : local.getUseItem();
        float ticksUsing = state != null ? state.u() : local.getTicksUsingItem() + partialTicks;

        PoseStack pose = new PoseStack();
        float bobX = Mth.lerp(partialTicks, local.xBobO, local.xBob);
        float bobY = Mth.lerp(partialTicks, local.yBobO, local.yBob);
        float bobRotX = (local.getViewXRot(partialTicks) - bobX) * 0.1F;
        float bobRotY = (local.getViewYRot(partialTicks) - bobY) * 0.1F;
        // 1.20.1 solves the hand offset before the view bob.
        WandPose.apply(pose, new WandPose.WandPoseInput(arm, hand, mirror, handStack, useStack, using,
                equip, swing, partialTicks, ticksUsing), bobRotX, bobRotY, false);

        Vector3f point = new Vector3f();
        WandPose.project(pose.last().pose(), mirror * 0.5F + modelDx,
                WandUseAnimation.tipModelY(handStack) + modelDy, 0.5F + modelDz, point);
        return cameraSpaceToWorld(point);
    }

    private static float swing(Player player, InteractionHand hand, float partialTicks) {
        InteractionHand swinging = player.swingingArm == null
                ? InteractionHand.MAIN_HAND : player.swingingArm;
        return swinging == hand ? player.getAttackAnim(partialTicks) : 0.0F;
    }

    private static Vec3 fallbackTip(Player player, float partialTicks) {
        Vec3 eye = player.getEyePosition(partialTicks);
        Vec3 look = player.getViewVector(partialTicks);
        return eye.add(look.scale(1.0D));
    }
}
