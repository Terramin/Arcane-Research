package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.RiftGeometry;
import arcaneresearch.common.blocks.essentia.BlockRiftJar;
import arcaneresearch.common.tiles.essentia.TileRiftJar;

 



public class RiftJarRenderer implements BlockEntityRenderer<TileRiftJar, ARBlockEntityRenderState<TileRiftJar>> {
    private final RiftGeometry geometry = new RiftGeometry();

    public RiftJarRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileRiftJar> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileRiftJar blockEntity, ARBlockEntityRenderState<TileRiftJar> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileRiftJar> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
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
            poseStack.rotate(Axis.YP.rotationDegrees(facing.toYRot()));
            RiftGeometry.applyJarScale(poseStack, rift);
            geometry.render(poseStack, buffer, rift, tile.getStability(),
                    level.getGameTime() + partialTicks, tess);
        } finally {
            poseStack.popPose();
        }
    }

     
    private static int tessellation(BlockPos pos) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.mainCamera().position();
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

    @Override
    public AABB getRenderBoundingBox(TileRiftJar blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(0.5);
    }
}
