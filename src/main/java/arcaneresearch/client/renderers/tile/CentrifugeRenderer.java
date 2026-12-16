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
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.block.CentrifugeModel;
import arcaneresearch.common.tiles.essentia.TileCentrifuge;

public class CentrifugeRenderer implements BlockEntityRenderer<TileCentrifuge, ARBlockEntityRenderState<TileCentrifuge>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/centrifuge.png");

    private static final float MODEL_SCALE = 0.0625f;
    private static final float FULL_WHITE = 1.0f;

    private final CentrifugeModel model;

    public CentrifugeRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new CentrifugeModel(context.bakeLayer(CentrifugeModel.LAYER_LOCATION));
    }

    
        @Override
    public ARBlockEntityRenderState<TileCentrifuge> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileCentrifuge blockEntity, ARBlockEntityRenderState<TileCentrifuge> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileCentrifuge> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(TileCentrifuge tile, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderTypes.entityCutout(TEXTURE));

        model.renderStaticParts(poseStack, vertexConsumer, packedLight, packedOverlay,
                FULL_WHITE, FULL_WHITE, FULL_WHITE, FULL_WHITE);

        model.setSpinRotation(tile.rotation * Mth.DEG_TO_RAD);
        model.renderSpinnyBit(poseStack, vertexConsumer, packedLight, packedOverlay,
                FULL_WHITE, FULL_WHITE, FULL_WHITE, FULL_WHITE);

        poseStack.popPose();
    }
}