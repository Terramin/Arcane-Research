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
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.block.TubeValveModel;
import arcaneresearch.common.tiles.essentia.TileTubeValve;

public class TubeValveRenderer implements BlockEntityRenderer<TileTubeValve, ARBlockEntityRenderState<TileTubeValve>> {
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

    public TubeValveRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new TubeValveModel(context.bakeLayer(TubeValveModel.LAYER_LOCATION));
    }

    
        @Override
    public ARBlockEntityRenderState<TileTubeValve> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileTubeValve blockEntity, ARBlockEntityRenderState<TileTubeValve> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileTubeValve> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileTubeValve tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (tile.getLevel() == null) return;
        Direction facing = tile.facing;
        if (facing == null) facing = Direction.NORTH;

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.rotate(FACING_ROTATIONS[facing.ordinal()]);
            float rotation = tile.rotation;
            poseStack.rotate(Axis.YP.rotationDegrees(-rotation * 1.5f));
            float offset = -0.03f - (rotation / 360.0f) * 0.09f;
            poseStack.translate(0, offset, 0);
            poseStack.scale(0.0625f, 0.0625f, 0.0625f);
            VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
            model.renderRing(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0f, 1.0f, 1.0f, 1.0f);
            poseStack.scale(0.75f, 1.0f, 0.75f);
            model.renderRod(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0f, 1.0f, 1.0f, 1.0f);
        } finally {
            poseStack.popPose();
        }
    }
}