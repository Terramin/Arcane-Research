package arcaneresearch.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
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
    private double[][] pointBuffer = new double[0][3];
    private float[][] colorBuffer = new float[0][4];
    private double[] radiusBuffer = new double[0];

     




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
        for (int layer = 0; layer < 4; layer++) {
            double layerScale = layer < 3 ? 1.25 + 0.5 * layer : 1.0;
            int n = prepare(rift, stability, time, layerScale, 1.0f, 1.0f, 1.0f, 1.0f);
            if (n <= 2) {
                return;
            }
            RenderType type = layer < 3 ? RiftRenderTypes.halo() : RiftRenderTypes.core();
            draw(poseStack, buffer, type, true, tessLevel, n);
        }
    }

     
    public void renderSolidLayer(PoseStack poseStack, MultiBufferSource buffer,
                                 FluxRiftReconstructor rift, float stability, float time,
                                 int tessLevel, float r, float g, float b, float a,
                                 Identifier texture) {
        int n = prepare(rift, stability, time, 1.0, r, g, b, a);
        if (n <= 2) {
            return;
        }
        draw(poseStack, buffer, arcaneresearch.client.renderers.TCRenderTypes
                .translucentTexturedNoCull(texture), false, tessLevel, n);
    }

    private int prepare(FluxRiftReconstructor rift, float stability, float time,
                        double layerScale, float r, float g, float b, float a) {
        Vec3[] points = rift.getPoints();
        float[] widths = rift.getWidths();
        int n = Math.min(points.length, widths.length);
        if (n <= 2) {
            return n;
        }
        if (pointBuffer.length < n) {
            pointBuffer = new double[n][3];
            colorBuffer = new float[n][4];
            radiusBuffer = new double[n];
        }
        float stab = Math.max(Math.min(1.0f - stability / 50.0f, 1.5f), 0.0f);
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
            radiusBuffer[i] = widths[i]
                    * (1.0 - Math.sin(var / 8.0f) * 0.1f * stab) * layerScale;
        }
        return n;
    }

    private void draw(PoseStack poseStack, MultiBufferSource buffer, RenderType type,
                      boolean positionOnly, int tessLevel, int n) {
        GLEEmitter emitter = new GLEEmitter(poseStack, buffer.getBuffer(type), FULL_LIGHT, positionOnly);
        gle.set_POLYCYL_TESS(tessLevel);
        gle.gleSetJoinStyle(2);
        gle.setEmitter(emitter);
        gle.glePolyCone(n, pointBuffer, colorBuffer, radiusBuffer, 1.0f, 0.0f);
    }
}
