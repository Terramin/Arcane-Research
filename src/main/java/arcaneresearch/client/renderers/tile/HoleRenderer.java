package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.common.tiles.misc.TileHole;
import arcaneresearch.init.ModBlocks;

public class HoleRenderer implements BlockEntityRenderer<TileHole, ARBlockEntityRenderState<TileHole>> {
    private static final Identifier END_PORTAL_TEXTURE =
            Identifier.tryParse("textures/entity/end_portal/end_portal.png");

    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Quaternionf[] FACE_ROTATIONS = new Quaternionf[DIRECTIONS.length];

    static {
        for (Direction face : DIRECTIONS) {
            Quaternionf q = new Quaternionf();
            switch (face) {
                case DOWN -> q.mul(Axis.XP.rotationDegrees(-90));
                case UP -> q.mul(Axis.XP.rotationDegrees(90));
                case NORTH -> {}
                case SOUTH -> q.mul(Axis.YP.rotationDegrees(180));
                case WEST -> q.mul(Axis.YP.rotationDegrees(90));
                case EAST -> q.mul(Axis.YP.rotationDegrees(-90));
            }
            FACE_ROTATIONS[face.ordinal()] = q;
        }
    }

    public HoleRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileHole> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileHole blockEntity, ARBlockEntityRenderState<TileHole> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileHole> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileHole tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        BlockPos pos = tile.getBlockPos();

        Block holeBlock = ModBlocks.HOLE != null ? ModBlocks.HOLE.get() : null;

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.5, 0.5);
            for (int i = 0; i < DIRECTIONS.length; i++) {
                Direction face = DIRECTIONS[i];
                BlockPos adjacentPos = pos.relative(face);
                BlockState adjacentState = level.getBlockState(adjacentPos);
                if (!adjacentState.isSolidRender()) continue;
                if (holeBlock != null && adjacentState.is(holeBlock)) continue;

                poseStack.pushPose();
                try {
                    poseStack.rotate(FACE_ROTATIONS[i]);
                    poseStack.translate(0, 0, -0.499);
                    renderVoidFace(poseStack, buffer);
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderVoidFace(PoseStack poseStack, MultiBufferSource buffer) {
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderTypes.endPortal());
        Matrix4f matrix = poseStack.last().pose();
        float half = 0.5f;
        vertexConsumer.addVertex(matrix, -half, -half, 0);
        vertexConsumer.addVertex(matrix, half, -half, 0);
        vertexConsumer.addVertex(matrix, half, half, 0);
        vertexConsumer.addVertex(matrix, -half, half, 0);
    }

    private static void renderSimpleVoidFace(PoseStack poseStack, MultiBufferSource buffer) {
        assert END_PORTAL_TEXTURE != null;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderTypes.entitySolid(END_PORTAL_TEXTURE));
        Matrix4f matrix = poseStack.last().pose();
        float half = 0.5f;
        int fullLight = 0x00F000F0;
        vertexConsumer.addVertex(matrix, -half, -half, 0).setColor(0, 0, 0, 255)
                .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(0, 0, 1);
        vertexConsumer.addVertex(matrix, half, -half, 0).setColor(0, 0, 0, 255)
                .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(0, 0, 1);
        vertexConsumer.addVertex(matrix, half, half, 0).setColor(0, 0, 0, 255)
                .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(0, 0, 1);
        vertexConsumer.addVertex(matrix, -half, half, 0).setColor(0, 0, 0, 255)
                .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(fullLight).setNormal(0, 0, 1);
    }
}