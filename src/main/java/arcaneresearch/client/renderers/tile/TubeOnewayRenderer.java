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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.client.models.block.TubeValveModel;
import arcaneresearch.common.tiles.essentia.TileTubeOneway;

public class TubeOnewayRenderer implements BlockEntityRenderer<TileTubeOneway, ARBlockEntityRenderState<TileTubeOneway>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/valve.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final Quaternionf[] FACING_ROTATIONS = new Quaternionf[6];

    static {
        for (Direction facing : Direction.values()) {
            Quaternionf q = new Quaternionf();
            if (facing.getAxis() != Direction.Axis.Y) {
                q.mul(Axis.YP.rotationDegrees(90.0f));
            } else {
                q.mul(Axis.XN.rotationDegrees(90.0f));
                q.mul(Axis.YP.rotationDegrees(90.0f * facing.getStepY()));
            }
            q.mul(Axis.XP.rotationDegrees(90.0f * facing.getStepX()));
            q.mul(Axis.YP.rotationDegrees(90.0f * facing.getStepY()));
            q.mul(Axis.ZP.rotationDegrees(90.0f * facing.getStepZ()));
            FACING_ROTATIONS[facing.ordinal()] = q;
        }
    }

    private final TubeValveModel model;

    public TubeOnewayRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new TubeValveModel(context.bakeLayer(TubeValveModel.LAYER_LOCATION));
    }

    
        @Override
    public ARBlockEntityRenderState<TileTubeOneway> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileTubeOneway blockEntity, ARBlockEntityRenderState<TileTubeOneway> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileTubeOneway> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileTubeOneway tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        Direction facing = tile.facing;
        if (facing == null) facing = Direction.NORTH;

        BlockEntity connectedTile = ArcaneresearchApiHelper.getConnectableTile(
                level, tile.getBlockPos(), facing.getOpposite());
        if (connectedTile == null) return;

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.rotate(FACING_ROTATIONS[facing.ordinal()]);
            float r = 0.45f;
            float g = 0.5f;
            float b = 1.0f;
            poseStack.scale(0.0625f, 0.0625f, 0.0625f);
            poseStack.scale(2.0f, 2.0f, 2.0f);
            poseStack.translate(0, -0.32 / 0.0625 / 2, 0);
            VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
            model.renderRod(poseStack, vertexConsumer, packedLight, packedOverlay, r, g, b, 1.0f);
        } finally {
            poseStack.popPose();
        }
    }
}