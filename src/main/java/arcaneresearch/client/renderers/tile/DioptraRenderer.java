package arcaneresearch.client.renderers.tile;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.tiles.devices.TileDioptra;

public class DioptraRenderer implements BlockEntityRenderer<TileDioptra, ARBlockEntityRenderState<TileDioptra>> {
    private static final Identifier GRID_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/gridblock.png");
    private static final Identifier SIDE_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/dioptra_side.png");

    private static final float GRID_DIVISOR = 96.0f;
    private static final float GRID_ALPHA = 0.9f;
    private static final float SIDE_ALPHA = 0.8f;
    private static final int SIDE_LIGHT = LightCoordsUtil.pack(14, 0);

    public DioptraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public ARBlockEntityRenderState<TileDioptra> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileDioptra blockEntity, ARBlockEntityRenderState<TileDioptra> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileDioptra> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
    public void render(TileDioptra tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (tile.getLevel() == null) return;

        Minecraft mc = Minecraft.getInstance();
        float ticks = (mc.player != null ? mc.player.tickCount : 0) + partialTicks;

        float sinT12 = Mth.sin(ticks / 12.0f) * 0.05f;
        float sinT11 = Mth.sin(ticks / 11.0f) * 0.05f;
        float sinT10 = Mth.sin(ticks / 10.0f) * 0.05f;

        float rc = sinT12 + 0.85f;
        float gc = tile.isDisplayingVis() ? (sinT11 + 0.9f) : (sinT11 + 0.45f);
        float bc = sinT10 + 0.95f;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        renderGrid(tile, poseStack, buffer, rc, gc, bc);
        renderSidePanels(poseStack, buffer, rc, gc, bc);
        poseStack.popPose();
    }

    private void renderGrid(TileDioptra tile, PoseStack poseStack, MultiBufferSource buffer,
                            float r, float g, float b) {
        poseStack.pushPose();
        poseStack.translate(-0.495, 0.501, -0.495);
        poseStack.scale(0.99f, 1.0f, 0.99f);

        VertexConsumer vertexConsumer = buffer.getBuffer(ArcaneRenderTypes.additiveTextured(GRID_TEXTURE));
        Matrix4f matrix = poseStack.last().pose();

        float cr = Math.clamp(r * 0.8f, 0.0f, 1.0f);
        float cg = Math.clamp(g, 0.0f, 1.0f);
        float cb = Math.clamp(b, 0.0f, 1.0f);

        for (int a = 0; a < 12; a++) {
            float x0 = a / 12.0f;
            float x1 = (a + 1) / 12.0f;

            boolean leftEdge = a == 0;
            boolean rightEdge = a == 11;

            double d3 = a - 6;

            for (int bb = 0; bb < 12; bb++) {
                float h00 = tile.getGridValue(a, bb) / GRID_DIVISOR;
                float h10 = tile.getGridValue(a + 1, bb) / GRID_DIVISOR;
                float h11 = tile.getGridValue(a + 1, bb + 1) / GRID_DIVISOR;
                float h01 = tile.getGridValue(a, bb + 1) / GRID_DIVISOR;

                float z0 = bb / 12.0f;
                float z1 = (bb + 1) / 12.0f;

                double d4 = bb - 6;
                double dis = Math.sqrt(d3 * d3 + d4 * d4);

                float wave = Mth.sin((float) ((tile.counter - dis * 10.0) / 8.0));
                int brightness = (int) (200.0f + wave * 15.0f);
                int light = LightCoordsUtil.pack(Math.round(brightness / 16.0f), 0);

                vertexConsumer.addVertex(matrix, x0, h01, z1).setColor(cr, cg, cb, GRID_ALPHA)
                        .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                vertexConsumer.addVertex(matrix, x1, h11, z1).setColor(cr, cg, cb, GRID_ALPHA)
                        .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                vertexConsumer.addVertex(matrix, x1, h10, z0).setColor(cr, cg, cb, GRID_ALPHA)
                        .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                vertexConsumer.addVertex(matrix, x0, h00, z0).setColor(cr, cg, cb, GRID_ALPHA)
                        .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);

                if (leftEdge) {
                    vertexConsumer.addVertex(matrix, 0, 0, z1).setColor(cr, cg, cb, 0f)
                            .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, 0, h01, z1).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, 0, h00, z0).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, 0, 0, z0).setColor(cr, cg, cb, 0f)
                            .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                }

                if (rightEdge) {
                    vertexConsumer.addVertex(matrix, 1, 0, z0).setColor(cr, cg, cb, 0f)
                            .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, 1, h10, z0).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, 1, h11, z1).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, 1, 0, z1).setColor(cr, cg, cb, 0f)
                            .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                }

                if (bb == 0) {
                    vertexConsumer.addVertex(matrix, x0, h00, 0).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, x1, h10, 0).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, x1, 0, 0).setColor(cr, cg, cb, 0f)
                            .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, x0, 0, 0).setColor(cr, cg, cb, 0f)
                            .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                }

                if (bb == 11) {
                    vertexConsumer.addVertex(matrix, x0, 0, 1).setColor(cr, cg, cb, 0f)
                            .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, x1, 0, 1).setColor(cr, cg, cb, 0f)
                            .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, x1, h11, 1).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                    vertexConsumer.addVertex(matrix, x0, h01, 1).setColor(cr, cg, cb, GRID_ALPHA)
                            .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
                }
            }
        }

        poseStack.popPose();
    }

    private void renderSidePanels(PoseStack poseStack, MultiBufferSource buffer,
                                  float r, float g, float b) {
        poseStack.pushPose();
        poseStack.translate(0, 1.0, 0);
        poseStack.rotate(Axis.ZP.rotationDegrees(270));

        VertexConsumer vertexConsumer = buffer.getBuffer(ArcaneRenderTypes.additiveTexturedNoCull(SIDE_TEXTURE));

        float cr = Math.clamp(r, 0.0f, 1.0f);
        float cg = Math.clamp(g, 0.0f, 1.0f);
        float cb = Math.clamp(b, 0.0f, 1.0f);

        for (int q = 0; q < 4; q++) {
            poseStack.pushPose();
            poseStack.rotate(Axis.XP.rotationDegrees(90.0f * q));
            poseStack.translate(0, 0, -0.5);
            renderCenteredQuad(poseStack, vertexConsumer, 1.0f, cr, cg, cb, SIDE_ALPHA, SIDE_LIGHT);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private void renderCenteredQuad(PoseStack poseStack, VertexConsumer consumer,
                                    float size, float r, float g, float b, float a, int light) {
        Matrix4f matrix = poseStack.last().pose();
        float half = size / 2.0f;

        consumer.addVertex(matrix, -half, -half, 0).setColor(r, g, b, a)
                .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        consumer.addVertex(matrix, half, -half, 0).setColor(r, g, b, a)
                .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        consumer.addVertex(matrix, half, half, 0).setColor(r, g, b, a)
                .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        consumer.addVertex(matrix, -half, half, 0).setColor(r, g, b, a)
                .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(TileDioptra blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(
                pos.getX() - 0.3, pos.getY() - 0.3, pos.getZ() - 0.3,
                pos.getX() + 1.3, pos.getY() + 2.3, pos.getZ() + 1.3);
    }
}