package arcaneresearch.client.renderers.item;

import javax.annotation.Nullable;

import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.wands.IFocusHostWand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

/**
 * Wand hand pose primitives and capture entry points.
 *
 * <p>Pose composition lives in {@link WandPose}; this class owns the numeric
 * building blocks (offset, base pose, model basis, wave) and the probe values.
 * Captures are stored in {@link WandTipTracker}.
 */
public final class WandUseAnimation {

    private static final float POSE_OFFSET_X = -0.28284F + 0.08F;
    private static final float POSE_OFFSET_Y = -0.5225F + 0.08F;
    private static final float POSE_OFFSET_Z = -0.28284F;
    private static final float BASE_SCALE = 0.8F;
    private static final float ITEM_SCALE = 0.4F;
    private static final float WAVE_ROLL_PERIOD = 10.0F;
    private static final float WAVE_PITCH_PERIOD = 15.0F;
    private static final float WAVE_DEGREES = 10.0F;

    private static final float WAVE_PIVOT_Y = -1.0F;

    public static final IClientItemExtensions HAND_EXTENSION = new IClientItemExtensions() {
        @Override
        public boolean applyCustomHandTransform(PoseStack poseStack,
                                                PlayerRenderState playerRenderState,
                                                HumanoidArm arm, ItemStack stack, float partialTick,
                                                float equipProgress, float swingProgress) {
            AvatarRenderState avatar = playerRenderState.avatarRenderState;
            if (avatar == null) {
                return false;
            }
            InteractionHand hand = arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            return applyHandPose(poseStack, avatar, arm, stack, hand, mirror,
                    partialTick, equipProgress, swingProgress);
        }
    };

    private WandUseAnimation() {
    }

    public record AnimState(boolean using, float u, float tilt, ItemStack focusStack) {
    }

    public static AnimState resolveState(LocalPlayer player, ItemStack handStack, InteractionHand hand,
                                         float partialTick) {
        ItemStack useStack = player.getUseItem();
        boolean using = player.isUsingItem() && !useStack.isEmpty()
                && useStack.getItem() instanceof IFocusHost
                && player.getUsedItemHand() == hand && player.getUseItemRemainingTicks() > 0;
        if (!using) {
            return null;
        }
        int elapsedTicks = useStack.getUseDuration(player) - player.getUseItemRemainingTicks();
        float elapsed = (float) elapsedTicks + partialTick;
        return new AnimState(true, elapsed, waveTilt(elapsed), useStack);
    }

    public static AnimState resolveState(boolean isUsing, ItemStack useStack, InteractionHand useItemHand,
                                         InteractionHand hand, float ticksUsing) {
        boolean using = isUsing && !useStack.isEmpty()
                && useStack.getItem() instanceof IFocusHost
                && useItemHand == hand;
        if (!using) {
            return null;
        }
        return new AnimState(true, ticksUsing, waveTilt(ticksUsing), useStack);
    }

    /** Wave envelope. Single source for the resolveState records and {@link WandPose}. */
    public static float waveTilt(float ticksUsing) {
        return 60.0F * Math.min(ticksUsing, 3.0F) / 3.0F;
    }

    public static void applyPoseOffset(PoseStack pose, float mirror) {
        pose.translate(mirror * POSE_OFFSET_X, POSE_OFFSET_Y, POSE_OFFSET_Z);
    }

    public static void applyBasePose(PoseStack pose, int i, boolean using,
                                     float equipProgress, float swingProgress, float useTicks) {
        float mirror = i;
        if (!using) {
            applyMissSway(pose, mirror, swingProgress);
        }
        applyCarryPose(pose, mirror, equipProgress, swingProgress);
        if (using) {
            applyDrawPose(pose, mirror, useTicks);
        }
    }

    private static void applyMissSway(PoseStack pose, float mirror, float swing) {
        float lateral = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        float vertical = Mth.sin(Mth.sqrt(swing) * Mth.PI * 2.0F);
        float forward = Mth.sin(swing * Mth.PI);
        pose.translate(mirror * -lateral * 0.4F, vertical * 0.2F, -forward * 0.2F);
    }

    private static void applyCarryPose(PoseStack pose, float mirror, float equip, float swing) {
        pose.translate(mirror * 0.7F * BASE_SCALE, -0.65F * BASE_SCALE - equip * 0.6F, -0.9F * BASE_SCALE);
        pose.rotateDegrees(Axis.YP, mirror * 45.0F);
        float snap = Mth.sin(swing * swing * Mth.PI);
        float arc = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        pose.rotateDegrees(Axis.YP, mirror * -snap * 20.0F);
        pose.rotateDegrees(Axis.ZP, mirror * -arc * 20.0F);
        pose.rotateDegrees(Axis.XP, -arc * 80.0F);
        pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
    }

    private static void applyDrawPose(PoseStack pose, float mirror, float useTicks) {
        float drawTicks = Math.max(0.0F, useTicks - 1.0F);
        float draw = drawTicks / 20.0F;
        draw = Math.min(1.0F, (draw * draw + draw * 2.0F) / 3.0F);
        pose.rotateDegrees(Axis.ZP, mirror * -18.0F);
        pose.rotateDegrees(Axis.YP, mirror * -12.0F);
        pose.rotateDegrees(Axis.XP, -8.0F);
        pose.translate(mirror * -0.9F, 0.2F, 0.0F);
        if (draw > 0.1F) {
            pose.translate(0.0F, Mth.sin((drawTicks - 0.1F) * 1.3F) * 0.01F * (draw - 0.1F), 0.0F);
        }
        pose.translate(0.0F, 0.0F, draw * 0.1F);
        pose.rotateDegrees(Axis.ZP, mirror * -335.0F);
        pose.rotateDegrees(Axis.YP, mirror * -50.0F);
        pose.translate(0.0F, 0.5F, 0.0F);
        pose.scale(1.0F, 1.0F, 1.0F + draw * 0.2F);
        pose.translate(0.0F, -0.5F, 0.0F);
        pose.rotateDegrees(Axis.YP, mirror * 50.0F);
        pose.rotateDegrees(Axis.ZP, mirror * 335.0F);
    }

    public static void applyModelBasis(PoseStack pose, float mirror, ItemStack stack) {
        boolean staff = stack.getItem() instanceof IFocusHostWand wand && wand.isStaff(stack);
        pose.translate(mirror * -0.5F, -0.5F, -0.5F);
        if (staff) {
            pose.translate(0.0F, 0.5F, 0.0F);
        }
        pose.translate(mirror * 0.5F, 1.5F, 0.5F);
        pose.scale(1.0F, 1.1F, 1.0F);
    }

    public static void applyWaveBlock(PoseStack pose, float mirror, float u, float tilt, ItemStack focusStack) {

        float envelope = Math.clamp(tilt / 60.0F, 0.0F, 1.0F);
        FocusItem.WandFocusAnimation animation = FocusItem.WandFocusAnimation.WAVE;
        try {
            if (focusStack != null && !focusStack.isEmpty()) {
                ItemStack focusItemStack = focusStack;
                if (focusStack.getItem() instanceof IFocusHost host) {
                    focusItemStack = host.getFocusStack(focusStack);
                }
                if (!focusItemStack.isEmpty() && focusItemStack.getItem() instanceof FocusItem focus) {
                    animation = focus.getAnimation(focusItemStack);
                }
            }
        } catch (Exception ignored) {
        }
        boolean charge = animation == FocusItem.WandFocusAnimation.CHARGE;

        pose.translate(0.0F, WAVE_PIVOT_Y, 0.0F);
        pose.rotateDegrees(Axis.XP, 10.0F);
        pose.rotateDegrees(Axis.ZN, mirror * 10.0F);
        pose.rotateDegrees(Axis.XN, tilt);
        float rollPeriod = charge ? 0.8F : WAVE_ROLL_PERIOD;
        float pitchPeriod = charge ? 0.7F : WAVE_PITCH_PERIOD;
        float degrees = charge ? 1.0F : WAVE_DEGREES;
        pose.rotateDegrees(Axis.ZN, mirror * Mth.sin(u / rollPeriod) * degrees * envelope);
        pose.rotateDegrees(Axis.XP, Mth.sin(u / pitchPeriod) * degrees * envelope);
        pose.translate(0.0F, -WAVE_PIVOT_Y, 0.0F);
    }

    /**
     * Applies the full hand pose and captures the tip probe. The {@code PoseStack}
     * ends with the final centering translate the item renderer expects.
     */
    public static boolean applyHandPose(PoseStack pose, HumanoidRenderState avatar, HumanoidArm arm,
                                        ItemStack handStack, InteractionHand hand, float mirror,
                                        float partialTick, float equipProgress, float swingProgress) {
        if (handStack.isEmpty() || !(handStack.getItem() instanceof IFocusHost)) {
            return false;
        }
        AnimState st = resolveState(avatar.isUsingItem, handStack, avatar.useItemHand, hand,
                avatar.ticksUsingItem);
        WandPose.apply(pose, new WandPose.WandPoseInput(arm, hand, mirror, handStack,
                st != null ? st.focusStack() : handStack, st != null,
                equipProgress, swingProgress, partialTick,
                st != null ? st.u() : avatar.ticksUsingItem));
        captureTip(pose, arm, handStack,
                new WandTipTracker.Snapshot(equipProgress, swingProgress, mirror, handStack));
        pose.translate(mirror * 0.5F, 0.5F, 0.5F);
        return true;
    }

    private static void captureTip(PoseStack pose, HumanoidArm arm, ItemStack stack,
                                   WandTipTracker.Snapshot snapshot) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IFocusHost)) {
            return;
        }
        Matrix4fc cameraSpace = toCameraSpace(arm, pose.last().pose(), cameraRotation());
        captureHandTip(Minecraft.getInstance().player, arm, cameraSpace, tipModelY(stack), snapshot);
    }

    /** Hand probe capture without camera normalization (tests, and the capture above). */
    static void captureHandTip(Object owner, HumanoidArm arm, Matrix4fc matrix, float probeY,
                               @Nullable WandTipTracker.Snapshot snapshot) {
        WandTipTracker.instance().capture(owner, arm, WandTipTracker.Source.HAND, matrix,
                arm == HumanoidArm.RIGHT ? 0.5F : -0.5F, probeY, 0.5F, snapshot);
    }

    /** Model probe capture: normalizes the submitted model pose back into the hand frame. */
    static void captureModelTip(Object owner, HumanoidArm arm, Matrix4fc matrix, float tipY,
                                @Nullable WandTipTracker.Snapshot snapshot) {
        float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        // The wand model is submitted through WandItemModelRenderer.applySubmitTransform, a
        // 180 degree X flip after the hand pose's centering translate. Normalize the matrix back
        // into the hand frame so this probe and the hand probe share the same space
        // (mirror * 0.5, 0.5 - tipY, 0.5); otherwise the beam offsets
        // (TIP_DX/DY/DZ_BEAM) get their Y and Z applied in the opposite direction.
        Matrix4fc normalized = new Matrix4f(matrix)
                .rotateX((float) Math.PI)
                .translate(-mirror * 0.5F, -0.5F, -0.5F);
        WandTipTracker.instance().capture(owner, arm, WandTipTracker.Source.MODEL, normalized,
                mirror * 0.5F, 0.5F - tipY, 0.5F, snapshot);
    }

    public static boolean projectTip(Player player, InteractionHand hand,
                                     float modelDx, float modelDy, float modelDz,
                                     Vector3f out) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        return WandTipTracker.instance().project(arm, player, modelDx, modelDy, modelDz, out);
    }

    /**
     * 26.4 first-person poses are pre-multiplied with the inverse camera rotation;
     * undo it so captures live in camera-relative space. The result is per-slot
     * scratch: copy it before the next call for the same arm.
     */
    public static Matrix4fc toCameraSpace(HumanoidArm arm, Matrix4fc pose, Quaternionfc cameraRotation) {
        return WandTipTracker.instance().toCameraSpace(arm, pose, cameraRotation);
    }

    private static Quaternionf cameraRotation() {
        return Minecraft.getInstance().gameRenderer.mainCamera().rotation();
    }

    public static float tipModelY(ItemStack stack) {
        boolean staff = false;
        boolean sceptre = false;
        boolean hasFocus = false;
        if (stack.getItem() instanceof IFocusHostWand wand) {
            staff = wand.isStaff(stack);
            sceptre = wand.isSceptre(stack);
            hasFocus = wand.getFocus(stack) != null;
        } else if (stack.getItem() instanceof IFocusHost focusHost) {
            hasFocus = focusHost.getFocus(stack) != null;
        }
        return handProbeY(staff, sceptre, hasFocus);
    }

    public static float handProbeY(boolean staff, boolean sceptre, boolean hasFocus) {
        return 0.5F - WandItemModelRenderer.tipModelY(staff, sceptre, hasFocus);
    }
}
