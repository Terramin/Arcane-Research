package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.GameRenderer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import arcaneresearch.common.tiles.crafting.TileVoidSiphon;

public class VoidSiphonRenderer implements BlockEntityRenderer<TileVoidSiphon, ARBlockEntityRenderState<TileVoidSiphon>> {
    private static final Identifier END_PORTAL_TEXTURE =
            Identifier.tryParse("textures/entity/end_portal/end_portal.png");
    private static final RenderType VOID_TOP = makeVoidType("arcaneresearch_void_top", true);
    private static final RenderType VOID_BOTTOM = makeVoidType("arcaneresearch_void_bottom", false);

    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Quaternionf[] FACE_ROTATIONS = new Quaternionf[DIRECTIONS.length];
    private static final Quaternionf ROT_YP_180 = Axis.YP.rotationDegrees(180.0f);
    private static final Quaternionf ROT_ZN_90 = Axis.ZN.rotationDegrees(90.0f);

    static {
        for (int i = 0; i < DIRECTIONS.length; i++) {
            Direction face = DIRECTIONS[i];
            Vector3f axis = new Vector3f(-face.getStepY(), face.getStepX(), -face.getStepZ());
            FACE_ROTATIONS[i] = Axis.of(axis).rotationDegrees(90.0f);
        }
    }

    public VoidSiphonRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static RenderType makeVoidType(String name, boolean additive) {
        return RenderType.create(name,
                RenderSetup.nonOitBuilder(additive
                                ? arcaneresearch.client.renderers.ArcaneRenderPipelines.VOID_SIPHON_TOP
                                : arcaneresearch.client.renderers.ArcaneRenderPipelines.VOID_SIPHON_BOTTOM)
                        .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                        .withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION)
                        .createRenderSetup());
    }

    
        @Override
    public ARBlockEntityRenderState<TileVoidSiphon> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileVoidSiphon blockEntity, ARBlockEntityRenderState<TileVoidSiphon> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileVoidSiphon> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileVoidSiphon tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        BlockState state = level.getBlockState(tile.getBlockPos());
        if (state.hasProperty(BlockStateProperties.ENABLED)
                && !state.getValue(BlockStateProperties.ENABLED)) {
            return;
        }
        renderVoidBox(poseStack, buffer, 0.875f, 0.126f, 0.2f, 0.2f, 0.2f, true, true);
        renderVoidBox(poseStack, buffer, 0.3125f, 0.26f, 0.25f, 0.5f, 0.25f, false, false);
    }

    private void renderVoidBox(PoseStack poseStack, MultiBufferSource buffer,
                               float height, float offset,
                               float sx, float sy, float sz, boolean alwaysFlat, boolean additive) {
        poseStack.pushPose();
        try {
            poseStack.translate(0.5, height, 0.5);
            VertexConsumer vertexConsumer = buffer.getBuffer(additive ? VOID_TOP : VOID_BOTTOM);
            for (int i = 0; i < DIRECTIONS.length; i++) {
                Direction face = DIRECTIONS[i];
                poseStack.pushPose();
                try {
                    poseStack.rotate(FACE_ROTATIONS[i]);
                    if (face.getStepZ() < 0) {
                        poseStack.translate(0, 0, offset);
                        poseStack.rotate(ROT_YP_180);
                    } else {
                        poseStack.translate(0, 0, -offset);
                    }
                    if (alwaysFlat || face.getStepZ() != 0) {
                        poseStack.rotate(ROT_ZN_90);
                    }
                    poseStack.scale(sx, sy, sz);
                    Matrix4f matrix = poseStack.last().pose();
                    float half = 0.5f;
                    vertexConsumer.addVertex(matrix, -half, -half, 0);
                    vertexConsumer.addVertex(matrix, half, -half, 0);
                    vertexConsumer.addVertex(matrix, half, half, 0);
                    vertexConsumer.addVertex(matrix, -half, half, 0);
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }
    }
}