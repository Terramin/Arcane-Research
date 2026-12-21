package arcaneresearch.client.renderers.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.BakedModelWrapper;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.init.ModItems;

import java.util.List;

/**
 * The Thaumometer meter of the Extradimensional Monitor. Shared by the block
 * entity renderer and the item renderer so both look identical.
 */
@OnlyIn(Dist.CLIENT)
public final class RiftMonitorMeter {
    private static ItemStack thaumometer;

    private RiftMonitorMeter() {
    }

    /** Where the meter sits inside the monitor, in block-local coordinates. */
    public static final float X = 0.5f;
    public static final float Y = 0.875f;
    public static final float Z = 0.5f;
    public static final float SCALE = 0.25f;

    private static ItemStack thaumometer() {
        if (thaumometer == null) {
            thaumometer = new ItemStack(ModItems.THAUMOMETER.get());
        }
        return thaumometer;
    }

    /** Renders the meter at its resting position, exactly as the idle block does. */
    public static void renderAtRest(PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay, Level level) {
        poseStack.pushPose();
        poseStack.translate(X, Y, Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        render(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

    /**
     * Renders the Thaumometer item model. The caller positions it in
     * block-local space (resting: 0.5, 0.875, 0.5, scale 0.25). We render the
     * actual item model (same path as the deconstruction table) so the lens
     * translucency behaves correctly in both block and item contexts.
     */
    public static void render(PoseStack poseStack, MultiBufferSource buffer,
                              int packedLight, int packedOverlay, Level level) {
        // ItemRenderer centres the model with a -0.5 shift before drawing;
        // cancel it so the meter stays exactly where the caller placed it.
        poseStack.translate(0.5, 0.5, 0.5);
        Minecraft.getInstance().getItemRenderer().renderStatic(thaumometer(), ItemDisplayContext.NONE,
                packedLight, packedOverlay, poseStack, buffer, level, 0);
    }

    /** Resting meter that tests depth but does not write it (block hologram). */
    public static void renderAtRestNoDepth(PoseStack poseStack, MultiBufferSource buffer,
                                           int packedLight, int packedOverlay, Level level) {
        poseStack.pushPose();
        poseStack.translate(X, Y, Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        renderNoDepth(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

    /**
     * Same as {@link #render} but without depth writes: the hologram drawn
     * afterwards always blends over the meter instead of being rejected where
     * the meter (e.g. its golden rim) sticks out in front of it.
     */
    public static void renderNoDepth(PoseStack poseStack, MultiBufferSource buffer,
                                     int packedLight, int packedOverlay, Level level) {
        ItemStack stack = thaumometer();
        Minecraft mc = Minecraft.getInstance();
        BakedModel base = mc.getItemRenderer().getModel(stack, level, null, 0);
        BakedModel noDepth = new BakedModelWrapper<>(base) {
            @Override
            public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
                return List.of(ArcaneRenderTypes.itemTranslucentNoDepthWrite());
            }

            @Override
            public List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
                return List.of(this);
            }

            @Override
            public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack,
                                             boolean applyLeftHandTransform) {
                // ItemRenderer replaces the model with whatever applyTransform
                // returns, and the default implementation returns the wrapped
                // model (losing our render type overrides). Apply the transform
                // but keep this wrapper.
                originalModel.applyTransform(context, poseStack, applyLeftHandTransform);
                return this;
            }
        };
        poseStack.translate(0.5, 0.5, 0.5);
        mc.getItemRenderer().render(stack, ItemDisplayContext.NONE, false, poseStack, buffer,
                packedLight, packedOverlay, noDepth);
    }
}
