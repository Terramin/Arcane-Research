package arcaneresearch.client.renderers.tile;

import arcaneresearch.client.fx.StarfieldGeometry;
import arcaneresearch.client.fx.StarfieldShaders;
import arcaneresearch.common.blocks.basic.BlockStarfieldGlass;
import arcaneresearch.common.tiles.misc.TileStarfieldGlass;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/**
 * Ported from Thaumic Augmentation's RenderStarfieldGlass. The original drew a
 * shader sphere on the inner faces of the block; this draws an inward facing
 * cube with the ported core shader. Faces are skipped when a neighbour hides
 * them or when they are the near side of the cube (the side facing the camera),
 * so the visible interior is what shows through the frame texture.
 */
@OnlyIn(Dist.CLIENT)
public class StarfieldGlassRenderer implements BlockEntityRenderer<TileStarfieldGlass> {
    public StarfieldGlassRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull TileStarfieldGlass tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) {
            return;
        }
        BlockState state = tile.getBlockState();
        if (!(state.getBlock() instanceof BlockStarfieldGlass glass)) {
            return;
        }
        BlockStarfieldGlass.Type type = glass.getType();
        if (!StarfieldShaders.isReady()) {
            return;
        }
        StarfieldShaders.setTime(level.getGameTime() + partialTicks);

        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        BlockPos pos = tile.getBlockPos();
        VertexConsumer consumer = buffer.getBuffer(StarfieldShaders.renderType(type));
        Matrix4f matrix = poseStack.last().pose();

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getBlock() instanceof BlockStarfieldGlass) {
                continue;
            }
            if (neighbor.isSolidRender(level, neighborPos)) {
                continue;
            }
            if (!isOutwardSideVisible(direction, pos, camera)) {
                continue;
            }
            StarfieldGeometry.emitFace(consumer, matrix, direction, type.getShaderMode());
        }
    }

    /** True when the camera is on the outer side of the face's plane. */
    private static boolean isOutwardSideVisible(Direction direction, BlockPos pos, Vec3 camera) {
        double coordinate;
        double plane;
        switch (direction.getAxis()) {
            case X -> {
                coordinate = camera.x;
                plane = pos.getX() + (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 : 0.0);
            }
            case Y -> {
                coordinate = camera.y;
                plane = pos.getY() + (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 : 0.0);
            }
            default -> {
                coordinate = camera.z;
                plane = pos.getZ() + (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 : 0.0);
            }
        }
        return direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? coordinate >= plane - 1.0e-4
                : coordinate <= plane + 1.0e-4;
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileStarfieldGlass tile) {
        return false;
    }
}
