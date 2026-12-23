package arcaneresearch.client.renderers.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.RiftGeometry;
import arcaneresearch.common.blocks.essentia.BlockRiftJar;
import arcaneresearch.common.tiles.essentia.TileRiftJar;

/**
 * Draws the rift stored inside a Rift in a Jar, scaled to fit the jar and
 * rotated to the block's facing. The jar itself is the block model.
 */
@OnlyIn(Dist.CLIENT)
public class RiftJarRenderer implements BlockEntityRenderer<TileRiftJar> {
    private final RiftGeometry geometry = new RiftGeometry();

    public RiftJarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull TileRiftJar tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!tile.hasRift()) {
            return;
        }
        Level level = tile.getLevel();
        if (level == null) {
            return;
        }
        FluxRiftReconstructor rift = tile.getRift();
        if (rift.getPoints().length <= 2) {
            return;
        }
        int tess = tessellation(tile.getBlockPos());
        if (tess <= 0) {
            return;
        }
        Direction facing = tile.getBlockState().hasProperty(BlockRiftJar.FACING)
                ? tile.getBlockState().getValue(BlockRiftJar.FACING) : Direction.SOUTH;
        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.375, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            RiftGeometry.applyJarScale(poseStack, rift);
            geometry.render(poseStack, buffer, rift, tile.getStability(),
                    level.getGameTime() + partialTicks, tess);
        } finally {
            poseStack.popPose();
        }
    }

    /** Original LOD rule: 6 near, 3 past 64 blocks, 2 past 256, none past 4096. */
    private static int tessellation(BlockPos pos) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dist = eye.distanceTo(
                new Vec3(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5));
        if (dist > 4096.0) {
            return 0;
        }
        if (dist > 256.0) {
            return 2;
        }
        if (dist > 64.0) {
            return 3;
        }
        return 6;
    }
}
