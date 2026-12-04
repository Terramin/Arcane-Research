package arcaneresearch.client.renderers.tile;

import arcaneresearch.common.tiles.aura.EldritchNothingTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * TC 1.7.10 TileEldritchNothingRenderer rendered end-portal/tunnel faces on exposed sides.
 * In 1.20.1 we use vanilla end portal render type for faithful look and much lower cost.
 */
@OnlyIn(Dist.CLIENT)
public class EldritchNothingRenderer implements BlockEntityRenderer<EldritchNothingTile> {

    public EldritchNothingRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull EldritchNothingTile te, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (te.getLevel() == null) return;

        VertexConsumer vc = buffer.getBuffer(RenderType.endPortal());
        Matrix4f m = poseStack.last().pose();
        BlockPos pos = te.getBlockPos();

        for (Direction dir : Direction.values()) {
            BlockPos np = pos.relative(dir);
            BlockState ns = te.getLevel().getBlockState(np);
            // Cull like a normal block: no face against solid-render neighbors or same void block.
            if (ns.getBlock() == te.getBlockState().getBlock()) continue;
            if (ns.isSolidRender(te.getLevel(), np)) continue;
            renderFace(m, vc, dir);
        }
    }

    private static void renderFace(Matrix4f m, VertexConsumer vc, Direction dir) {
        // Slight inset avoids z-fighting with adjacent blocks.
        final float o = 0.001F;
        switch (dir) {
            case DOWN -> quad(m, vc, 0, o, 0, 1, o, 0, 1, o, 1, 0, o, 1); // outward -Y
            case UP -> quad(m, vc, 0, 1 - o, 1, 1, 1 - o, 1, 1, 1 - o, 0, 0, 1 - o, 0); // outward +Y
            case NORTH -> quad(m, vc, 1, 1, o, 1, 0, o, 0, 0, o, 0, 1, o);
            case SOUTH -> quad(m, vc, 0, 1, 1 - o, 0, 0, 1 - o, 1, 0, 1 - o, 1, 1, 1 - o);
            case WEST -> quad(m, vc, o, 1, 0, o, 0, 0, o, 0, 1, o, 1, 1);
            case EAST -> quad(m, vc, 1 - o, 1, 1, 1 - o, 0, 1, 1 - o, 0, 0, 1 - o, 1, 0);
        }
    }

    private static void quad(Matrix4f m, VertexConsumer vc,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4) {
        vc.vertex(m, x1, y1, z1).endVertex();
        vc.vertex(m, x2, y2, z2).endVertex();
        vc.vertex(m, x3, y3, z3).endVertex();
        vc.vertex(m, x4, y4, z4).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull EldritchNothingTile tile) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
