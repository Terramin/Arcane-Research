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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.tiles.crafting.TilePatternCrafter;

public class PatternCrafterRenderer implements BlockEntityRenderer<TilePatternCrafter, ARBlockEntityRenderState<TilePatternCrafter>> {
    private static final Identifier MODES_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/pattern_crafter_modes.png");
    private static final Identifier GEAR_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/gear_brass.png");
    private static final RenderType MODES_TYPE = RenderTypes.entityCutout(MODES_TEXTURE);
    private static final RenderType GEAR_TYPE = RenderTypes.entityCutout(GEAR_TEXTURE);
    private static final Quaternionf ROT_ZP_90 = Axis.ZP.rotationDegrees(90.0f);
    private static final Quaternionf[] FACING_ROTATIONS = new Quaternionf[6];

    static {
        for (Direction dir : Direction.values()) {
            float rotation = switch (dir) {
                case EAST -> 90.0f;
                case WEST -> 270.0f;
                case NORTH -> 180.0f;
                default -> 0.0f;
            };
            FACING_ROTATIONS[dir.ordinal()] = rotation == 0.0f
                    ? new Quaternionf()
                    : Axis.YP.rotationDegrees(rotation);
        }
    }

    public PatternCrafterRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TilePatternCrafter> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TilePatternCrafter blockEntity, ARBlockEntityRenderState<TilePatternCrafter> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TilePatternCrafter> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TilePatternCrafter tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        BlockState state = tile.getBlockState();
        Direction facing = Direction.NORTH;
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.75, 0.5);
            poseStack.rotate(FACING_ROTATIONS[facing.ordinal()]);

            poseStack.pushPose();
            try {
                poseStack.rotate(ROT_ZP_90);
                poseStack.translate(0, 0, -0.5);
                renderModeDisplay(poseStack, buffer, packedLight, tile.type);
            } finally {
                poseStack.popPose();
            }

            float rotMod = tile.rot % 360.0f;
            renderGear(poseStack, buffer, packedLight, -0.2f, -rotMod);
            renderGear(poseStack, buffer, packedLight, 0.2f, rotMod);
        } finally {
            poseStack.popPose();
        }
    }

    private void renderModeDisplay(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int type) {
        VertexConsumer vertexConsumer = buffer.getBuffer(MODES_TYPE);
        Matrix4f matrix = poseStack.last().pose();
        float uMin = type / 10.0f;
        float uMax = (type + 1) / 10.0f;
        float vMin = 0;
        float vMax = 1;
        float size = 0.5f;
        vertexConsumer.addVertex(matrix, -size, -size, 0).setColor(255, 255, 255, 255)
                .setUv(uMin, vMax).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
        vertexConsumer.addVertex(matrix, size, -size, 0).setColor(255, 255, 255, 255)
                .setUv(uMax, vMax).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
        vertexConsumer.addVertex(matrix, size, size, 0).setColor(255, 255, 255, 255)
                .setUv(uMax, vMin).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
        vertexConsumer.addVertex(matrix, -size, size, 0).setColor(255, 255, 255, 255)
                .setUv(uMin, vMin).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
    }

    private void renderGear(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                            float xOffset, float gearRot) {
        poseStack.pushPose();
        try {
            poseStack.translate(xOffset, -0.40625, 0.05);
            poseStack.rotate(Axis.ZP.rotationDegrees(gearRot));
            poseStack.scale(0.5f, 0.5f, 1.0f);
            poseStack.translate(-0.5, -0.5, 0);
            VertexConsumer vertexConsumer = buffer.getBuffer(GEAR_TYPE);
            Matrix4f matrix = poseStack.last().pose();
            float size = 1.0f;
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(255, 255, 255, 255)
                    .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, size, 0, 0).setColor(255, 255, 255, 255)
                    .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, size, size, 0).setColor(255, 255, 255, 255)
                    .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, 0, size, 0).setColor(255, 255, 255, 255)
                    .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0, 0, 1);
        } finally {
            poseStack.popPose();
        }
    }
}