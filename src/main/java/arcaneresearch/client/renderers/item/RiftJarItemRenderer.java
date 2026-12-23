package arcaneresearch.client.renderers.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.RiftGeometry;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders the Rift in a Jar item: the rift inside the jar first, then the jar
 * geometry itself (the original draws them in that order too).
 */
@OnlyIn(Dist.CLIENT)
public final class RiftJarItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final RiftGeometry geometry = new RiftGeometry();
    private int cachedSeed = Integer.MIN_VALUE;
    private int cachedSize = Integer.MIN_VALUE;
    private FluxRiftReconstructor cachedRift;

    public RiftJarItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    /** Rebuilds the rift only when the stack's seed/size actually change. */
    private FluxRiftReconstructor riftFor(ItemStack stack) {
        if (!BlockRiftJarItem.hasRift(stack)) {
            return null;
        }
        int seed = BlockRiftJarItem.getRiftSeed(stack);
        int size = BlockRiftJarItem.getRiftSize(stack);
        if (cachedRift == null || seed != cachedSeed || size != cachedSize) {
            cachedSeed = seed;
            cachedSize = size;
            cachedRift = new FluxRiftReconstructor(seed, size);
        }
        return cachedRift;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext transform, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        FluxRiftReconstructor rift = riftFor(stack);
        if (rift != null && rift.getPoints().length > 2) {
            float time = (mc.level != null ? mc.level.getGameTime()
                    : mc.player != null ? mc.player.tickCount : 0) + mc.getFrameTime();
            poseStack.pushPose();
            try {
                poseStack.translate(0.5, 0.375, 0.5);
                RiftGeometry.applyJarScale(poseStack, rift);
                geometry.render(poseStack, buffer, rift,
                        BlockRiftJarItem.getStability(stack), time, 6);
            } finally {
                poseStack.popPose();
            }
        }
        BakedModel wrapped = mc.getItemRenderer().getModel(stack, mc.level, mc.player, 0);
        BakedModel base = wrapped instanceof JarItemModel jar ? jar.base() : wrapped;
        renderJarModel(base, stack, poseStack, buffer, packedLight, packedOverlay);
    }

    private static void renderJarModel(BakedModel base, ItemStack stack, PoseStack poseStack,
                                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        ItemOverrides overrides = base.getOverrides();
        BakedModel model = overrides == null ? base
                : overrides.resolve(base, stack, mc.level, mc.player, 0);
        if (model == null) {
            model = base;
        }
        RandomSource random = RandomSource.create();
        for (BakedModel pass : model.getRenderPasses(stack, true)) {
            List<BakedQuad> quads = new ArrayList<>();
            for (Direction side : Direction.values()) {
                random.setSeed(42L);
                quads.addAll(pass.getQuads(null, side, random));
            }
            random.setSeed(42L);
            quads.addAll(pass.getQuads(null, null, random));
            if (quads.isEmpty()) {
                continue;
            }
            for (RenderType type : pass.getRenderTypes(stack, true)) {
                mc.getItemRenderer().renderQuadList(poseStack, buffer.getBuffer(type), quads,
                        stack, packedLight, packedOverlay);
                break;
            }
        }
    }
}
