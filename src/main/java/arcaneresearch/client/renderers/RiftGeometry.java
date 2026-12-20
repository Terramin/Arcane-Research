package arcaneresearch.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.lib.CoreGLE;
import arcaneresearch.lib.GLEEmitter;

 



public final class RiftGeometry {
    private static final int FULL_LIGHT = 0xF000F0;

    private final CoreGLE gle = new CoreGLE();

    private record LayerData(int count, double[][] points, float[][] colors, double[] radii) {
    }

     



    public static void applyJarScale(PoseStack poseStack, FluxRiftReconstructor rift) {
        net.minecraft.world.phys.AABB box = rift.getBoundingBox();
        double maxWidth = 0.0;
        for (float width : rift.getWidths()) {
            maxWidth = Math.max(maxWidth, width);
        }
        
        double margin = maxWidth * 2.25 + 0.01;
        poseStack.scale(
                (float) scale(0.3125, box.minX, box.maxX, margin),
                (float) scale(0.375, box.minY, box.maxY, margin),
                (float) scale(0.3125, box.minZ, box.maxZ, margin));
    }

    private static double scale(double target, double min, double max, double margin) {
        double denom = Math.max(Math.abs(min), Math.abs(max)) + margin + 0.075;
        return target / Math.max(denom, 1.0E-4);
    }

     



    public void render(PoseStack poseStack, MultiBufferSource buffer,
                       FluxRiftReconstructor rift, float stability, float time, int tessLevel) {
        // 1.20.1 drew the three additive halo layers before the core. Custom
        // geometry is batched per render type into a hash map in 26.4, which
        // loses that source order, so the halo and the core are pinned to
        // separate submit orders (executed ascending) to keep the core drawn
        // over the halo.
        SubmitNodeCollector collector = buffer instanceof MultiBufferSource.BufferSource source
                ? source.collector() : null;
        for (int layer = 0; layer < 4; layer++) {
            double layerScale = layer < 3 ? 1.25 + 0.5 * layer : 1.0;
            LayerData data = prepare(rift, stability, time, layerScale, 1.0f, 1.0f, 1.0f, 1.0f);
            if (data.count() <= 2) {
                return;
            }
            RenderType type = layer < 3 ? RiftRenderTypes.halo() : RiftRenderTypes.core();
            if (collector == null) {
                draw(poseStack, buffer, type, true, tessLevel, data);
            } else {
                int order = layer < 3 ? 0 : 1;
                collector.order(order).submitCustomGeometry(poseStack, type,
                        (pose, builder) -> drawFrozen(pose, builder, tessLevel, data));
            }
        }
    }

     
    public void renderSolidLayer(PoseStack poseStack, MultiBufferSource buffer,
                                 FluxRiftReconstructor rift, float stability, float time,
                                 int tessLevel, float r, float g, float b, float a,
                                 Identifier texture) {
        LayerData data = prepare(rift, stability, time, 1.0, r, g, b, a);
        if (data.count() <= 2) {
            return;
        }
        draw(poseStack, buffer, arcaneresearch.client.renderers.TCRenderTypes
                .translucentTexturedNoCull(texture), false, tessLevel, data);
    }

    private LayerData prepare(FluxRiftReconstructor rift, float stability, float time,
                              double layerScale, float r, float g, float b, float a) {
        Vec3[] points = rift.getPoints();
        float[] widths = rift.getWidths();
        int n = Math.min(points.length, widths.length);
        if (n <= 2) {
            return new LayerData(n, new double[0][3], new float[0][4], new double[0]);
        }
        double[][] pointsOut = new double[n][3];
        float[][] colorsOut = new float[n][4];
        double[] radiiOut = new double[n];
        float stab = Math.max(Math.min(1.0f - stability / 50.0f, 1.5f), 0.0f);
        for (int i = 0; i < n; i++) {
            float var = time;
            if (i > n / 2) {
                var -= i * 10.0f;
            } else if (i < n / 2) {
                var += i * 10.0f;
            }
            Vec3 point = points[i];
            pointsOut[i][0] = point.x + Math.sin(var / 50.0f) * 0.1f * stab;
            pointsOut[i][1] = point.y + Math.sin(var / 60.0f) * 0.1f * stab;
            pointsOut[i][2] = point.z + Math.sin(var / 70.0f) * 0.1f * stab;
            colorsOut[i][0] = r;
            colorsOut[i][1] = g;
            colorsOut[i][2] = b;
            colorsOut[i][3] = a;
            radiiOut[i] = widths[i]
                    * (1.0 - Math.sin(var / 8.0f) * 0.1f * stab) * layerScale;
        }
        return new LayerData(n, pointsOut, colorsOut, radiiOut);
    }

    private void draw(PoseStack poseStack, MultiBufferSource buffer, RenderType type,
                      boolean positionOnly, int tessLevel, LayerData data) {
        GLEEmitter emitter = new GLEEmitter(poseStack, buffer.getBuffer(type), FULL_LIGHT, positionOnly);
        emit(emitter, tessLevel, data);
    }

    private void drawFrozen(PoseStack.Pose pose, VertexConsumer builder, int tessLevel, LayerData data) {
        PoseStack frozen = new PoseStack();
        frozen.last().pose().set(pose.pose());
        frozen.last().normal().set(pose.normal());
        emit(new GLEEmitter(frozen, builder, FULL_LIGHT, true), tessLevel, data);
    }

    private void emit(GLEEmitter emitter, int tessLevel, LayerData data) {
        gle.set_POLYCYL_TESS(tessLevel);
        gle.gleSetJoinStyle(2);
        gle.setEmitter(emitter);
        gle.glePolyCone(data.count(), data.points(), data.colors(), data.radii(), 1.0f, 0.0f);
    }
}
