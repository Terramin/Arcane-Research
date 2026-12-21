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
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.block.BrainModel;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.tiles.essentia.TileJarBrain;

 



public class JarBrainRenderer implements BlockEntityRenderer<TileJarBrain, ARBlockEntityRenderState<TileJarBrain>> {
    private static final Identifier BRAIN_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/brain2.png");
    private static final Identifier BRINE_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/jarbrine.png");

    // 1.20.1 used entityCutoutNoCull: the brain is seen through the jar from every side.
    private static final RenderType BRAIN_TYPE = ArcaneRenderTypes.cutoutTexturedNoCull(BRAIN_TEXTURE);
    private static final RenderType BRINE_TYPE = RenderTypes.entityTranslucent(BRINE_TEXTURE);

    private static final Quaternionf ROT_XP_180 = Axis.XP.rotationDegrees(180.0F);
    private static final Quaternionf ROT_YP_NEG_90 = Axis.YP.rotationDegrees(-90.0F);

    private final BrainModel brainModel;
    private final arcaneresearch.client.models.block.JarModel fittings;

    public JarBrainRenderer(BlockEntityRendererProvider.Context context) {
        this.brainModel = new BrainModel(context.bakeLayer(BrainModel.LAYER_LOCATION));
        this.fittings = new arcaneresearch.client.models.block.JarModel(
                context.bakeLayer(arcaneresearch.client.models.block.JarModel.LAYER_LOCATION));
    }

    
        @Override
    public ARBlockEntityRenderState<TileJarBrain> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileJarBrain blockEntity, ARBlockEntityRenderState<TileJarBrain> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileJarBrain> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack,
                submitNodeCollector, MultiBufferSource.Policy.STRICT_PER_RUN);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileJarBrain tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (brainModel == null || fittings == null) return;

        float rotation = Mth.lerp(partialTicks, tile.brainRotationPrev, tile.brainRotation);
        float yOffset = Mth.lerp(partialTicks, tile.brainYPrev, tile.brainY);

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.01, 0.5);
            poseStack.rotate(ROT_XP_180);
            poseStack.translate(0.0F, -0.77F + yOffset, 0.0F);
            
            
            poseStack.rotate(Axis.YP.rotationDegrees((float) Math.toDegrees(rotation)));
            poseStack.rotate(ROT_YP_NEG_90);
            float scale = 0.4F;
            poseStack.scale(scale, scale, scale);
            VertexConsumer vertexConsumer = buffer.getBuffer(BRAIN_TYPE);
            brainModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay,
                    1.0F, 1.0F, 1.0F, 1.0F);
        } finally {
            poseStack.popPose();
        }

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.01, 0.5);
            poseStack.rotate(ROT_XP_180);
            VertexConsumer brine = buffer.getBuffer(BRINE_TYPE);
            fittings.renderBrine(poseStack, brine, packedLight, packedOverlay);
        } finally {
            poseStack.popPose();
        }
    }
}