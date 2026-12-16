package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.block.BellowsModel;
import arcaneresearch.client.models.block.BellowsNozzleModel;
import arcaneresearch.common.tiles.devices.TileBellows;
import arcaneresearch.common.tiles.essentia.TileTubeBuffer;
import org.jetbrains.annotations.NotNull;

public class BellowsRenderer implements BlockEntityRenderer<TileBellows, ARBlockEntityRenderState<TileBellows>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/bellows.png");
    private static final Identifier BORE_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/bore.png");

    private static final float FULL_WHITE = 1.0f;

    private final BellowsModel model;
    private final BellowsNozzleModel nozzleModel;

    public BellowsRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new BellowsModel(context.bakeLayer(BellowsModel.LAYER_LOCATION));
        this.nozzleModel = new BellowsNozzleModel(context.bakeLayer(BellowsNozzleModel.LAYER_LOCATION));
    }

    
        @Override
    public ARBlockEntityRenderState<TileBellows> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileBellows blockEntity, ARBlockEntityRenderState<TileBellows> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileBellows> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(TileBellows tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (tile.getLevel() == null) return;

        Direction facing = TileBellows.getFacing(tile.getBlockState());

        poseStack.pushPose();
        poseStack.translate(0.5, -0.5, 0.5);
        applyRotation(poseStack, facing);
        model.setInflation(tile.inflation);

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderTypes.entityCutout(TEXTURE));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay,
                FULL_WHITE, FULL_WHITE, FULL_WHITE, FULL_WHITE);
        poseStack.popPose();

        renderNozzleExtension(tile, facing, poseStack, buffer, packedLight, packedOverlay);
    }

    private void renderNozzleExtension(TileBellows tile, Direction facing, PoseStack poseStack,
                                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (tile.getLevel() == null) return;

        BlockEntity te = tile.getLevel().getBlockEntity(tile.getBlockPos().relative(facing));

        if (!(te instanceof TileTubeBuffer)) return;

        int stepX = facing.getStepX();
        int stepY = facing.getStepY();
        int stepZ = facing.getStepZ();

        poseStack.pushPose();
        poseStack.translate(0.5 + stepX, stepY, 0.5 + stepZ);

        Direction opposite = facing.getOpposite();

        switch (opposite) {
            case DOWN -> {
                poseStack.translate(-0.5, 0.5, 0);
                poseStack.rotate(Axis.ZP.rotationDegrees(-90));
            }
            case UP -> {
                poseStack.translate(0.5, 0.5, 0);
                poseStack.rotate(Axis.ZP.rotationDegrees(90));
            }
            case NORTH -> poseStack.rotate(Axis.YP.rotationDegrees(90));
            case SOUTH -> poseStack.rotate(Axis.YP.rotationDegrees(270));
            case WEST -> poseStack.rotate(Axis.YP.rotationDegrees(180));
            case EAST -> {
            }
        }

        VertexConsumer nozzleConsumer = buffer.getBuffer(RenderTypes.entityCutout(BORE_TEXTURE));
        nozzleModel.renderToBuffer(poseStack, nozzleConsumer, packedLight, packedOverlay,
                FULL_WHITE, FULL_WHITE, FULL_WHITE, FULL_WHITE);

        poseStack.popPose();
    }

    private void applyRotation(PoseStack poseStack, Direction facing) {
        switch (facing) {
            case DOWN -> {
                poseStack.translate(0, 1, -1);
                poseStack.rotate(Axis.XP.rotationDegrees(90));
            }
            case UP -> {
                poseStack.translate(0, 1, 1);
                poseStack.rotate(Axis.XP.rotationDegrees(270));
            }
            case NORTH -> poseStack.rotate(Axis.YP.rotationDegrees(180));
            case SOUTH -> {
            }
            case WEST -> poseStack.rotate(Axis.YP.rotationDegrees(270));
            case EAST -> poseStack.rotate(Axis.YP.rotationDegrees(90));
        }
    }
}