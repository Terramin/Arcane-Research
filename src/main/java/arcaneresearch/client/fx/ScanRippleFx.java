package arcaneresearch.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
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

    /**
     * Draws the hexagonal scan ripple over the thaumometer screen. {@code Sampler0} is the captured
     * framebuffer and {@code Sampler1} the scan screen texture, exactly like the 1.20.1 shader.
     */
    public static boolean drawScreen(PoseStack pose, SubmitNodeCollector submitNodeCollector,
                                     float x0, float y0, float x1, float y1, float z) {
        if (!active() || ScreenCapture.capturedView() == null) {
            return false;
        }
        FxWaveShaders.setScanProgress(progress());
        int color = 0xFFFFFFFF;
        submitNodeCollector.submitCustomGeometry(pose, FxWaveShaders.scanRippleType(), (basePose, buffer) -> {
            buffer.addVertex(basePose.pose(), x0, y1, z).setUv(0.0F, 1.0F).setColor(color);
            buffer.addVertex(basePose.pose(), x1, y1, z).setUv(1.0F, 1.0F).setColor(color);
            buffer.addVertex(basePose.pose(), x1, y0, z).setUv(1.0F, 0.0F).setColor(color);
            buffer.addVertex(basePose.pose(), x0, y0, z).setUv(0.0F, 0.0F).setColor(color);
        });
        return true;
    }
}
