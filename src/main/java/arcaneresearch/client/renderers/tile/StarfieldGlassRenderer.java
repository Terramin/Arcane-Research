package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.client.fx.StarfieldGeometry;
import arcaneresearch.client.fx.StarfieldShaders;
import arcaneresearch.common.blocks.basic.BlockStarfieldGlass;
import arcaneresearch.common.tiles.misc.TileStarfieldGlass;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

 






public class StarfieldGlassRenderer implements BlockEntityRenderer<TileStarfieldGlass, ARBlockEntityRenderState<TileStarfieldGlass>> {
    public StarfieldGlassRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileStarfieldGlass> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileStarfieldGlass blockEntity, ARBlockEntityRenderState<TileStarfieldGlass> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileStarfieldGlass> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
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

        Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
        BlockPos pos = tile.getBlockPos();
        VertexConsumer consumer = buffer.getBuffer(StarfieldShaders.renderType(type));
        Matrix4f matrix = poseStack.last().pose();

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getBlock() instanceof BlockStarfieldGlass) {
                continue;
            }
            if (neighbor.isSolidRender()) {
                continue;
            }
            if (!isOutwardSideVisible(direction, pos, camera)) {
                continue;
            }
            StarfieldGeometry.emitFace(consumer, matrix, direction, type.getShaderMode());
        }
    }

     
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
    public boolean shouldRenderOffScreen() {
        return false;
    }
}
