package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/**
 * The single implementation of the wand hand pose chain:
 * offset -> (view bob) -> base pose -> model basis -> wave block.
 *
 * <p>The chain is replayed from plain values ({@link WandPoseInput}) so the hand
 * renderer, the tip solver and unit tests all compose exactly the same pose. The
 * numeric primitives stay in {@link WandUseAnimation}; this class only orders them.
 *
 * <p>Coordinate space: {@code HAND} - the item renderer's pose space after the hand
 * transform. Probe points (mirror * 0.5, tipY, 0.5) are expressed in it.
 */
@OnlyIn(Dist.CLIENT)
public final class WandPose {

    /**
     * Everything the chain needs, as plain values.
     *
     * @param stack       the wand stack (model basis, staff detection); null skips the
     *                    model basis so pure pose tests need no item state
     * @param useStack    the stack being used (wave animation lookup)
     * @param using       whether the use animation is active
     * @param equip       equip progress of this hand
     * @param swing       swing progress of this hand
     * @param partialTick partial tick (kept for callers that need it later)
     * @param ticksUsing  use ticks; the wave phase and the draw pose both derive from it
     */
    public record WandPoseInput(HumanoidArm arm, InteractionHand hand, float mirror, ItemStack stack,
                                ItemStack useStack, boolean using, float equip, float swing,
                                float partialTick, float ticksUsing) {
    }

    private WandPose() {
    }

    /** Composes the chain without view bob (hand renderer). */
    public static void apply(PoseStack pose, WandPoseInput in) {
        apply(pose, in, 0.0F, 0.0F, true);
    }

    /**
     * Composes the chain with the view bob rotations.
     *
     * @param bobBeforeOffset true when the bob is applied before the hand offset (26.4),
     *                        false when after it (1.20.1). Each project keeps its order.
     */
    public static void apply(PoseStack pose, WandPoseInput in, float bobRotX, float bobRotY,
                             boolean bobBeforeOffset) {
        if (bobBeforeOffset) {
            applyViewBob(pose, bobRotX, bobRotY);
            WandUseAnimation.applyPoseOffset(pose, in.mirror());
        } else {
            WandUseAnimation.applyPoseOffset(pose, in.mirror());
            applyViewBob(pose, bobRotX, bobRotY);
        }
        int side = in.arm() == HumanoidArm.RIGHT ? 1 : -1;
        WandUseAnimation.applyBasePose(pose, side, in.using(), in.equip(), in.swing(), in.ticksUsing());
        if (in.stack() != null) {
            WandUseAnimation.applyModelBasis(pose, in.mirror(), in.stack());
        }
        if (in.using()) {
            WandUseAnimation.applyWaveBlock(pose, in.mirror(), in.ticksUsing(),
                    WandUseAnimation.waveTilt(in.ticksUsing()), in.useStack());
        }
    }

    private static void applyViewBob(PoseStack pose, float rotX, float rotY) {
        if (rotX == 0.0F && rotY == 0.0F) {
            return;
        }
        pose.mulPose(Axis.XP.rotationDegrees(rotX));
        pose.mulPose(Axis.YP.rotationDegrees(rotY));
    }

    /**
     * Projects a point through an affine matrix. Pure math, no Minecraft state.
     *
     * <p>Delegates to {@link org.joml.Math#fma} - the exact primitive JOML's
     * {@code Vector4f.mulAffine} uses - with the same nesting and {@code w = 1},
     * so the result is bit-identical to {@code new Vector4f(x, y, z, 1.0F).mul(matrix)}
     * without the allocation, whatever the {@code joml.useMathFma} setting.
     */
    public static void project(Matrix4fc matrix, float x, float y, float z, Vector3f out) {
        out.set(
                fma(matrix.m00(), x, fma(matrix.m10(), y, fma(matrix.m20(), z, matrix.m30()))),
                fma(matrix.m01(), x, fma(matrix.m11(), y, fma(matrix.m21(), z, matrix.m31()))),
                fma(matrix.m02(), x, fma(matrix.m12(), y, fma(matrix.m22(), z, matrix.m32()))));
    }

    private static float fma(float a, float b, float c) {
        return org.joml.Math.fma(a, b, c);
    }
}
