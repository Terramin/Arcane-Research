package arcaneresearch.client.renderers.item;

import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.wands.IFocusHostWand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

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
    public static float lastEquipMain = 0.0F;
    public static float lastEquipOff = 0.0F;
    public static float lastSwingMain = 0.0F;
    public static float lastSwingOff = 0.0F;

    public static final IClientItemExtensions HAND_EXTENSION = new IClientItemExtensions() {
        @Override
        public boolean applyCustomHandTransform(PoseStack poseStack,
                                                net.minecraft.client.renderer.state.level.PlayerRenderState playerRenderState,
                                                HumanoidArm arm, ItemStack stack, float partialTick,
                                                float equipProgress, float swingProgress) {
            net.minecraft.client.renderer.entity.state.AvatarRenderState avatar = playerRenderState.avatarRenderState;
            if (avatar == null) {
                return false;
            }
            InteractionHand hand = arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
            boolean result = applyHandPose(poseStack, avatar, arm, stack, hand, mirror,
                    partialTick, equipProgress, swingProgress);
            if (hand == InteractionHand.MAIN_HAND) {
                lastEquipMain = equipProgress;
                lastSwingMain = swingProgress;
            } else {
                lastEquipOff = equipProgress;
                lastSwingOff = swingProgress;
            }
            return result;
        }
    };

    private static final Tip TIP_RIGHT = new Tip();
    private static final Tip TIP_LEFT = new Tip();
    private static final long TIP_MAX_AGE_NS = 250_000_000L;

    public static final class Tip {
        private final org.joml.Matrix4f matrix = new org.joml.Matrix4f();
        private float probeX;
        private float probeY = 1.16F;
        private float probeZ;
        private long stamp;
        private boolean valid;

        public boolean fresh() {
            return this.valid && System.nanoTime() - this.stamp <= TIP_MAX_AGE_NS;
        }

        public boolean project(float modelDx, float modelDy, float modelDz, org.joml.Vector3f out) {
            if (!fresh()) {
                return false;
            }
            org.joml.Vector4f p = new org.joml.Vector4f(this.probeX + modelDx,
                    this.probeY + modelDy, this.probeZ + modelDz, 1.0F);
            this.matrix.transform(p);
            out.set(p.x, p.y, p.z);
            return true;
        }
    }

    public static boolean projectTip(Player player, InteractionHand hand,
                                     float modelDx, float modelDy, float modelDz,
                                     org.joml.Vector3f out) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        return projectTip(arm, modelDx, modelDy, modelDz, out);
    }

    public static boolean projectTip(HumanoidArm arm, float modelDx, float modelDy, float modelDz,
                                     org.joml.Vector3f out) {
        return tip(arm).project(modelDx, modelDy, modelDz, out);
    }

    private static Tip tip(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT ? TIP_RIGHT : TIP_LEFT;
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

    private static void captureTip(PoseStack pose, HumanoidArm arm, ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IFocusHost)) {
            return;
        }
        captureHandTip(toCameraSpace(pose.last().pose(), cameraRotation()),
                tipModelY(stack), arm);
    }

    /**
     * The 26.4 first-person renderer pre-multiplies the hand pose with the inverse camera
     * rotation ({@code GameRenderer.renderItemInHand}), while the projection helpers expect
     * the 1.20.1 camera-relative pose. Undo that rotation so the captured matrix and the
     * probe offsets live in the same space as {@code WandTipHelper.solveTip}.
     */
    public static org.joml.Matrix4f toCameraSpace(org.joml.Matrix4fc pose,
                                                  org.joml.Quaternionfc cameraRotation) {
        return new org.joml.Matrix4f()
                .rotation(cameraRotation.conjugate(new org.joml.Quaternionf()))
                .mul(pose);
    }

    private static org.joml.Quaternionf cameraRotation() {
        return Minecraft.getInstance().gameRenderer.mainCamera().rotation();
    }

    static void captureHandTip(org.joml.Matrix4fc matrix, float probeY, HumanoidArm arm) {
        Tip target = tip(arm);
        target.matrix.set(matrix);
        target.probeX = arm == HumanoidArm.RIGHT ? 0.5F : -0.5F;
        target.probeY = probeY;
        target.probeZ = 0.5F;
        target.stamp = System.nanoTime();
        target.valid = true;
    }

    public static void captureModelTip(org.joml.Matrix4fc matrix, float tipY, HumanoidArm arm) {
        Tip target = tip(arm);
        float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        // The wand model is submitted through WandItemModelRenderer.applySubmitTransform, a
        // 180 degree X flip after the hand pose's centering translate. Normalize the matrix back
        // into the hand frame so this probe and the hand probe share the 1.20.1 WandTipHelper
        // space (mirror * 0.5, 0.5 - tipY, 0.5); otherwise the beam offsets
        // (TIP_DX/DY/DZ_BEAM) get their Y and Z applied in the opposite direction.
        target.matrix.set(matrix)
                .rotateX((float) Math.PI)
                .translate(-mirror * 0.5F, -0.5F, -0.5F);
        target.probeX = mirror * 0.5F;
        target.probeY = 0.5F - tipY;
        target.probeZ = 0.5F;
        target.stamp = System.nanoTime();
        target.valid = true;
    }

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
        return new AnimState(true, elapsed,
                60.0F * Math.min(elapsed, 3.0F) / 3.0F, useStack);
    }

    public static AnimState resolveState(boolean isUsing, ItemStack useStack, InteractionHand useItemHand,
                                         InteractionHand hand, float ticksUsing) {
        boolean using = isUsing && !useStack.isEmpty()
                && useStack.getItem() instanceof IFocusHost
                && useItemHand == hand;
        if (!using) {
            return null;
        }
        return new AnimState(true, ticksUsing,
                60.0F * Math.min(ticksUsing, 3.0F) / 3.0F, useStack);
    }

    public static void applyPoseOffset(PoseStack pose, float mirror) {
        pose.translate(mirror * POSE_OFFSET_X, POSE_OFFSET_Y, POSE_OFFSET_Z);
    }

    public static boolean applyHandPose(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack handStack,
                                        InteractionHand hand, float mirror,
                                        float partialTick, float equipProgress, float swingProgress) {
        if (handStack.isEmpty() || !(handStack.getItem() instanceof IFocusHost)) {
            return false;
        }
        applyPoseOffset(pose, mirror);
        applyPoseChain(pose, player, arm, handStack, hand, mirror, partialTick, equipProgress, swingProgress);

        captureTip(pose, arm, handStack);

        
        
        pose.translate(mirror * 0.5F, 0.5F, 0.5F);
        return true;
    }

    public static boolean applyHandPose(PoseStack pose,
                                        net.minecraft.client.renderer.entity.state.HumanoidRenderState avatar,
                                        HumanoidArm arm, ItemStack handStack,
                                        InteractionHand hand, float mirror,
                                        float partialTick, float equipProgress, float swingProgress) {
        if (handStack.isEmpty() || !(handStack.getItem() instanceof IFocusHost)) {
            return false;
        }
        applyPoseOffset(pose, mirror);
        applyPoseChain(pose, avatar, arm, handStack, hand, mirror, equipProgress, swingProgress);
        captureTip(pose, arm, handStack);
        pose.translate(mirror * 0.5F, 0.5F, 0.5F);
        return true;
    }

    public static void applyPoseChain(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack handStack,
                                      InteractionHand hand, float mirror,
                                      float partialTick, float equipProgress, float swingProgress) {
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        AnimState st = resolveState(player, handStack, hand, partialTick);
        boolean usingNow = st != null && st.using;
        applyBasePose(pose, player, arm, i, usingNow, player.getUseItem(), equipProgress, swingProgress, partialTick);
        applyModelBasis(pose, mirror, handStack);
        if (st != null) {
            applyWaveBlock(pose, mirror, st.u(), st.tilt(), st.focusStack());
        }
    }

    public static void applyPoseChain(PoseStack pose,
                                      net.minecraft.client.renderer.entity.state.HumanoidRenderState avatar,
                                      HumanoidArm arm, ItemStack handStack,
                                      InteractionHand hand, float mirror,
                                      float equipProgress, float swingProgress) {
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        AnimState st = resolveState(avatar.isUsingItem, handStack, avatar.useItemHand, hand,
                avatar.ticksUsingItem);
        boolean usingNow = st != null && st.using;
        applyBasePose(pose, i, usingNow, equipProgress, swingProgress, avatar.ticksUsingItem);
        applyModelBasis(pose, mirror, handStack);
        if (st != null) {
            applyWaveBlock(pose, mirror, st.u(), st.tilt(), st.focusStack());
        }
    }

    public static void applyBasePose(PoseStack pose, LocalPlayer player, HumanoidArm arm, int i, boolean using,
                                     net.minecraft.world.item.ItemStack useStack,
                                     float equipProgress, float swingProgress, float partialTick) {
        applyBasePose(pose, i, using, equipProgress, swingProgress,
                player.getTicksUsingItem() + partialTick);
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
        pose.rotate(Axis.YP.rotationDegrees(mirror * 45.0F));
        float snap = Mth.sin(swing * swing * Mth.PI);
        float arc = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        pose.rotate(Axis.YP.rotationDegrees(mirror * -snap * 20.0F));
        pose.rotate(Axis.ZP.rotationDegrees(mirror * -arc * 20.0F));
        pose.rotate(Axis.XP.rotationDegrees(-arc * 80.0F));
        pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
    }

    private static void applyDrawPose(PoseStack pose, float mirror, float useTicks) {
        float drawTicks = Math.max(0.0F, useTicks - 1.0F);
        float draw = drawTicks / 20.0F;
        draw = Math.min(1.0F, (draw * draw + draw * 2.0F) / 3.0F);
        pose.rotate(Axis.ZP.rotationDegrees(mirror * -18.0F));
        pose.rotate(Axis.YP.rotationDegrees(mirror * -12.0F));
        pose.rotate(Axis.XP.rotationDegrees(-8.0F));
        pose.translate(mirror * -0.9F, 0.2F, 0.0F);
        if (draw > 0.1F) {
            pose.translate(0.0F, Mth.sin((drawTicks - 0.1F) * 1.3F) * 0.01F * (draw - 0.1F), 0.0F);
        }
        pose.translate(0.0F, 0.0F, draw * 0.1F);
        pose.rotate(Axis.ZP.rotationDegrees(mirror * -335.0F));
        pose.rotate(Axis.YP.rotationDegrees(mirror * -50.0F));
        pose.translate(0.0F, 0.5F, 0.0F);
        pose.scale(1.0F, 1.0F, 1.0F + draw * 0.2F);
        pose.translate(0.0F, -0.5F, 0.0F);
        pose.rotate(Axis.YP.rotationDegrees(mirror * 50.0F));
        pose.rotate(Axis.ZP.rotationDegrees(mirror * 335.0F));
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
        pose.rotate(Axis.XP.rotationDegrees(10.0F));
        pose.rotate(Axis.ZN.rotationDegrees(mirror * 10.0F));
        pose.rotate(Axis.XN.rotationDegrees(tilt));
        float rollPeriod = charge ? 0.8F : WAVE_ROLL_PERIOD;
        float pitchPeriod = charge ? 0.7F : WAVE_PITCH_PERIOD;
        float degrees = charge ? 1.0F : WAVE_DEGREES;
        pose.rotate(Axis.ZN.rotationDegrees(mirror * Mth.sin(u / rollPeriod) * degrees * envelope));
        pose.rotate(Axis.XP.rotationDegrees(Mth.sin(u / pitchPeriod) * degrees * envelope));
        pose.translate(0.0F, -WAVE_PIVOT_Y, 0.0F);
    }
}
