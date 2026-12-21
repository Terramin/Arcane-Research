package arcaneresearch.client.renderers.tile;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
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
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.tiles.devices.TileRiftMonitor;
import arcaneresearch.lib.CoreGLE;
import arcaneresearch.lib.GLEEmitter;

import java.util.Map;
import java.util.WeakHashMap;

 



public class RiftMonitorRenderer implements BlockEntityRenderer<TileRiftMonitor, ARBlockEntityRenderState<TileRiftMonitor>> {
    private static final Identifier SIDE =
            rl("textures/models/dioptra_side.png");
    private static final Identifier GRID =
            rl("textures/misc/gridblock.png");

    private static final int GLOW_LIGHT = LightCoordsUtil.pack(14, 0);
    private static final int HOLOGRAM_LIGHT = 0xF000F0;

    
    
    private static final RenderType SIDE_TYPE =
            ArcaneRenderTypes.translucentTexturedNoCull(SIDE);
    private static final RenderType GRID_TYPE =
            ArcaneRenderTypes.translucentTexturedNoCull(GRID);
    private static final RenderType RIFT_TYPE =
            ArcaneRenderTypes.translucentTexturedNoCullDepth(GRID);

    private static final class CachedRift {
        final int seed;
        final int size;
        final FluxRiftReconstructor full;
        FluxRiftReconstructor centered;

        CachedRift(int seed, int size, FluxRiftReconstructor full) {
            this.seed = seed;
            this.size = size;
            this.full = full;
        }
    }

    private final Map<EntityFluxRift, CachedRift> rifts = new WeakHashMap<>();
    private final CoreGLE gle = new CoreGLE();
    private double[][] riftPointBuffer = new double[0][3];
    private float[][] riftColorBuffer = new float[0][4];
    private double[] riftRadiusBuffer = new double[0];

    public RiftMonitorRenderer(BlockEntityRendererProvider.Context context) {
    }

    private CachedRift getRift(EntityFluxRift rift) {
        CachedRift cached = rifts.get(rift);
        int seed = rift.getRiftSeed();
        int size = rift.getRiftSize();
        if (cached == null || cached.seed != seed || cached.size != size) {
            cached = new CachedRift(seed, size, new FluxRiftReconstructor(seed, size));
            rifts.put(rift, cached);
        }
        return cached;
    }

    private static Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    
        @Override
    public ARBlockEntityRenderState<TileRiftMonitor> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileRiftMonitor blockEntity, ARBlockEntityRenderState<TileRiftMonitor> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileRiftMonitor> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileRiftMonitor tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) {
            return;
        }
        Entity target = tile.getTarget();
        float time = level.getGameTime() + partialTicks;

        poseStack.pushPose();
        
        
        
        
        renderMeter(tile, target, time, poseStack, buffer, packedLight, packedOverlay);

        poseStack.pushPose();
        poseStack.translate(0.0, 1.0, 0.0);

        float r;
        float g;
        float b;
        float a = 1.0f;
        if (!tile.getMode()) {
            r = 0.5f;
            g = 0.5f;
            b = 1.0f;
        } else {
            r = 0.55f;
            g = 0.75f;
            b = 0.55f;
        }

        renderSidePanels(poseStack, buffer, r, g, b, a);
        renderGrid(poseStack, buffer, r / 2.0f, g / 2.0f, b / 2.0f, a);

        if (target instanceof EntityFluxRift rift && rift.getRiftSize() > 0) {
            renderRiftHologram(tile, rift, time, poseStack, buffer, r, g, b, a);
        }
        
        
        
        

        poseStack.popPose();
        poseStack.popPose();
    }

    private void renderMeter(TileRiftMonitor tile, Entity target, float time, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (target == null) {
            RiftMonitorMeter.renderAtRestNoDepth(poseStack, buffer, packedLight, packedOverlay, level);
            return;
        }
        poseStack.pushPose();
        poseStack.translate(RiftMonitorMeter.X,
                RiftMonitorMeter.Y + Math.sin(time / 40.0f) / 15.0,
                RiftMonitorMeter.Z);
        poseStack.scale(RiftMonitorMeter.SCALE, RiftMonitorMeter.SCALE, RiftMonitorMeter.SCALE);
        poseStack.rotate(Axis.YP.rotationDegrees(time));
        RiftMonitorMeter.renderNoDepth(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

    private void renderSidePanels(PoseStack poseStack, MultiBufferSource buffer,
                                  float r, float g, float b, float a) {
        VertexConsumer consumer = buffer.getBuffer(SIDE_TYPE);
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.rotate(Axis.YP.rotationDegrees(90.0f * i));
            poseStack.translate(-0.5, -0.5, -0.5);
            Matrix4f m = poseStack.last().pose();
            vertex(consumer, m, 0, 1, 0, 0, 1, r, g, b, a, GLOW_LIGHT);
            vertex(consumer, m, 1, 1, 0, 1, 1, r, g, b, a, GLOW_LIGHT);
            vertex(consumer, m, 1, 0, 0, 1, 0, r, g, b, a, GLOW_LIGHT);
            vertex(consumer, m, 0, 0, 0, 0, 0, r, g, b, a, GLOW_LIGHT);
            poseStack.popPose();
        }
    }

    private void renderGrid(PoseStack poseStack, MultiBufferSource buffer,
                            float r, float g, float b, float a) {
        VertexConsumer consumer = buffer.getBuffer(GRID_TYPE);
        Matrix4f m = poseStack.last().pose();
        vertex(consumer, m, 0, 0, 1, 0, 16, r, g, b, a, GLOW_LIGHT);
        vertex(consumer, m, 1, 0, 1, 16, 16, r, g, b, a, GLOW_LIGHT);
        vertex(consumer, m, 1, 0, 0, 16, 0, r, g, b, a, GLOW_LIGHT);
        vertex(consumer, m, 0, 0, 0, 0, 0, r, g, b, a, GLOW_LIGHT);
    }

    private void renderRiftHologram(TileRiftMonitor tile, EntityFluxRift riftEntity, float time,
                                    PoseStack poseStack, MultiBufferSource buffer,
                                    float r, float g, float b, float a) {
        CachedRift cached = getRift(riftEntity);
        FluxRiftReconstructor rift = cached.full;
        if (rift.getPoints().length <= 2) {
            return;
        }
        if (!tile.getMode()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.4375, 0.5);
            poseStack.scale(0.0625f, 0.0625f, 0.0625f);
            for (int j = 0; j < 2; j++) {
                poseStack.pushPose();
                poseStack.rotate(Axis.YP.rotationDegrees(180.0f * j));
                renderMarkers(poseStack, buffer, r, g, b, a);
                poseStack.popPose();
            }
            renderRift(poseStack, buffer, rift.getPoints(), rift.getWidths(),
                    riftEntity.getRiftStability(), time, r, g, b, a);
            poseStack.popPose();
        } else {
            int count = Math.min(rift.getPoints().length, 24);
            if ((count & 1) != 0) {
                count--;
            }
            if (count <= 2) {
                return;
            }
            if (cached.centered == null || cached.centered.getPoints().length != count) {
                cached.centered = rift.onlyCenterPoints(count);
            }
            FluxRiftReconstructor center = cached.centered;
            AABB box = center.getBoundingBox();
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            double largestFactor = Math.max(
                    Math.max(Math.abs(box.minX), Math.abs(box.maxX)),
                    Math.max(Math.max(Math.abs(box.minY), Math.abs(box.maxY)),
                            Math.max(Math.abs(box.minZ), Math.abs(box.maxZ))));
            largestFactor = Math.max(largestFactor,
                    Math.max(box.maxX - box.minX,
                            Math.max(box.maxY - box.minY, box.maxZ - box.minZ)) + 1.0);
            if (largestFactor <= 0.0) {
                largestFactor = 1.0;
            }
            poseStack.scale((float) (1.0 / largestFactor),
                    (float) (1.0 / largestFactor),
                    (float) (1.0 / largestFactor));
            poseStack.translate(
                    -(box.maxX - Math.abs(box.minX)) / 2.0,
                    -(box.maxY - Math.abs(box.minY)) / 2.0,
                    -(box.maxZ - Math.abs(box.minZ)) / 2.0);
            renderRift(poseStack, buffer, center.getPoints(), center.getWidths(),
                    riftEntity.getRiftStability(), time, r, g, b, a);
            poseStack.popPose();
        }
    }

     




    private void renderMarkers(PoseStack poseStack, MultiBufferSource buffer,
                               float r, float g, float b, float a) {
        VertexConsumer consumer = buffer.getBuffer(GRID_TYPE);
        Matrix4f m = poseStack.last().pose();
        float x0 = 4.0f;
        float x1 = 5.0f;
        float y0 = -7.0f;
        float y1 = -5.0f;
        float z0 = 4.0f;
        float z1 = 5.0f;
        
        quad(consumer, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, a);
        
        quad(consumer, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, a);
        
        quad(consumer, m, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b, a);
        
        quad(consumer, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b, a);
        
        quad(consumer, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, b, a);
        
        quad(consumer, m, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r, g, b, a);
    }

    private static void quad(VertexConsumer consumer, Matrix4f m,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float r, float g, float b, float a) {
        vertex(consumer, m, x0, y0, z0, 0, 1, r, g, b, a, GLOW_LIGHT);
        vertex(consumer, m, x1, y1, z1, 1, 1, r, g, b, a, GLOW_LIGHT);
        vertex(consumer, m, x2, y2, z2, 1, 0, r, g, b, a, GLOW_LIGHT);
        vertex(consumer, m, x3, y3, z3, 0, 0, r, g, b, a, GLOW_LIGHT);
    }

    private void renderRift(PoseStack poseStack, MultiBufferSource buffer,
                            Vec3[] points, float[] widths, float stability,
                            float time, float r, float g, float b, float a) {
        int n = Math.min(points.length, widths.length);
        if (n <= 2) {
            return;
        }
        if (riftPointBuffer.length < n) {
            riftPointBuffer = new double[n][3];
            riftColorBuffer = new float[n][4];
            riftRadiusBuffer = new double[n];
        }
        double[][] pointBuffer = riftPointBuffer;
        float[][] colorBuffer = riftColorBuffer;
        double[] radiusBuffer = riftRadiusBuffer;
        float stab = Math.clamp(1.0f - stability / 50.0f, 0.0f, 1.5f);
        for (int i = 0; i < n; i++) {
            float var = time;
            if (i > n / 2) {
                var -= i * 10.0f;
            } else if (i < n / 2) {
                var += i * 10.0f;
            }
            Vec3 point = points[i];
            pointBuffer[i][0] = point.x + Math.sin(var / 50.0f) * 0.1f * stab;
            pointBuffer[i][1] = point.y + Math.sin(var / 60.0f) * 0.1f * stab;
            pointBuffer[i][2] = point.z + Math.sin(var / 70.0f) * 0.1f * stab;
            colorBuffer[i][0] = r;
            colorBuffer[i][1] = g;
            colorBuffer[i][2] = b;
            colorBuffer[i][3] = a;
            radiusBuffer[i] = widths[i] * (1.0f - Math.sin(var / 8.0f) * 0.1f * stab);
        }
        
        
        VertexConsumer consumer = buffer.getBuffer(RIFT_TYPE);
        GLEEmitter emitter = new GLEEmitter(poseStack, consumer, HOLOGRAM_LIGHT);
        gle.set_POLYCYL_TESS(6);
        gle.gleSetJoinStyle(2);
        gle.setEmitter(emitter);
        gle.glePolyCone(n, pointBuffer, colorBuffer, radiusBuffer, 1.0f, 0.0f);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix,
                               float x, float y, float z, float u, float v,
                               float r, float g, float b, float a, int light) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0f, 0.0f, 1.0f)
                ;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return false;
    }

    @Override
    public AABB getRenderBoundingBox(TileRiftMonitor blockEntity) {
        net.minecraft.core.BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1,
                pos.getX() + 2, pos.getY() + 3, pos.getZ() + 2);
    }
}
