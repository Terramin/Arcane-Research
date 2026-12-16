package arcaneresearch.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;

 





public final class ScanRippleFx {

    public static final float END = 0.85F;
    private static final long DURATION_MS = 900L;

    private static long startMs = -1L;

    private ScanRippleFx() {
    }

    public static void trigger() {
        startMs = Util.getMillis();
    }

    public static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        return startMs >= 0L
                && Util.getMillis() - startMs < DURATION_MS
                && mc.level != null
                && mc.options.graphicsPreset().get() != GraphicsPreset.FABULOUS;
    }

    private static float progress() {
        float p = Math.min((Util.getMillis() - startMs) / (float) DURATION_MS, 1.0F);
        return END * (p * p * (3.0F - 2.0F * p));
    }

     



    public static boolean drawScreen(PoseStack pose, SubmitNodeCollector submitNodeCollector,
                                     float x0, float y0, float x1, float y1, float z) {
        if (!active()) {
            return false;
        }
        float p = Math.min(progress() / END, 1.0F);
        int color = ARGB.colorFromFloat(0.35F * (1.0F - p), 0.4F, 0.9F, 1.0F);
        submitNodeCollector.submitCustomGeometry(pose, RenderTypes.debugQuads(), (basePose, buffer) -> {
            buffer.addVertex(basePose.pose(), x0, y1, z).setColor(color);
            buffer.addVertex(basePose.pose(), x1, y1, z).setColor(color);
            buffer.addVertex(basePose.pose(), x1, y0, z).setColor(color);
            buffer.addVertex(basePose.pose(), x0, y0, z).setColor(color);
        });
        return true;
    }
}
