package arcaneresearch.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;

import java.util.concurrent.atomic.AtomicInteger;

public class WorldAspectRenderer {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final int ROW_SIZE = 5;
    private static final int TAGSCALE_MILLI_MAX = 500;
    private static final AtomicInteger TAGSCALE_MILLI = new AtomicInteger(0);

    public static void tick() {
        TAGSCALE_MILLI.updateAndGet(v -> v > 0 ? Math.max(0, v - 5) : 0);
    }

    private static float bumpAndGetTagscale() {
        return TAGSCALE_MILLI.updateAndGet(v -> {
            if (v < TAGSCALE_MILLI_MAX) {
                int next = v + 31 - v / 10;
                if (next > TAGSCALE_MILLI_MAX) next = TAGSCALE_MILLI_MAX;
                return next;
            }
            return v;
        }) / 1000f;
    }

    public static void drawTagsOnContainer(SubmitNodeCollector collector, PoseStack poseStack, double x, double y,
                                           double z, AspectList tags, Direction face, float partialTick) {
        if (poseStack == null || tags == null || tags.size() == 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float tagscale = bumpAndGetTagscale();
        double bx = x + 0.5;
        double by = y + 0.5;
        double bz = z + 0.5;
        if (face != null) {
            bx += tagscale * 2.0 * face.getStepX();
            by += tagscale * 2.0 * face.getStepY();
            bz += tagscale * 2.0 * face.getStepZ();
        }
        drawTagRows(collector, poseStack, bx, by, bz, tags, tagscale);
    }

    public static void drawTagsAt(SubmitNodeCollector collector, PoseStack poseStack, double x, double y, double z,
                                  AspectList tags) {
        if (poseStack == null || tags == null || tags.size() == 0) return;
        float tagscale = bumpAndGetTagscale();
        drawTagRows(collector, poseStack, x, y, z, tags, tagscale);
    }

    private static void drawTagRows(SubmitNodeCollector collector, PoseStack poseStack, double x, double y, double z,
                                    AspectList tags, float tagscale) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 cameraPos = mc.gameRenderer.mainCamera().position();
        LOGGER.once("render.aspect.tags", LogLevel.DEBUG,
                "Drawing {} aspect tags at [{}, {}, {}], scale={}", tags.size(), x, y, z, tagscale);

        Aspect[] allAspects = tags.getAspects();
        if (allAspects == null || allAspects.length == 0) return;

        int validCount = 0;
        for (Aspect tag : allAspects) {
            if (tag != null && tag.getImage() != null) validCount++;
        }
        if (validCount == 0) return;

        Aspect[] valid = new Aspect[validCount];
        int idx = 0;
        for (Aspect tag : allAspects) {
            if (tag != null && tag.getImage() != null) valid[idx++] = tag;
        }

        float scale = Math.max(0.05f, tagscale);
        Quaternionf rotation = mc.gameRenderer.mainCamera().rotation();
        Font font = mc.font;
        double dx = x - cameraPos.x;
        double dy = y - cameraPos.y;
        double dz = z - cameraPos.z;

        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < validCount; i++) {
                Aspect tag = valid[i];
                int row = i / ROW_SIZE;
                int col = i % ROW_SIZE;
                int rowSize = Math.min(ROW_SIZE, validCount - row * ROW_SIZE);
                float slotX = (col - rowSize / 2f + 0.5f) * 1.15f;
                float slotY = row * 1.15f;
                poseStack.pushPose();
                try {
                    poseStack.translate(dx, dy, dz);
                    poseStack.rotate(rotation);
                    poseStack.scale(scale, scale, scale);
                    poseStack.translate(slotX, slotY, 0);
                    if (pass == 0) {
                        drawAspectQuad(collector, poseStack, tag.getImage(), tag.getColor());
                    } else {
                        drawAmountText(collector, poseStack, font, String.valueOf(tags.getAmount(tag)));
                    }
                } finally {
                    poseStack.popPose();
                }
            }
        }
    }

    private static void drawAspectQuad(SubmitNodeCollector collector, PoseStack poseStack, Identifier texture, int color) {
        // 1.20.1 disabled the depth test for the aspect tag pass; alphaNoDepth is the
        // pipeline equivalent (ALWAYS_PASS, no depth write) instead of the depth-tested
        // translucent type. The amount text stays in the global see-through band.
        collector.submitCustomGeometry(poseStack, TCRenderTypes.alphaNoDepth(texture), (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            int r = (color >> 16) & 0xFF;
            int g = (color >> 8) & 0xFF;
            int b = color & 0xFF;
            buffer.addVertex(matrix, -0.5f, -0.5f, 0).setUv(0, 1).setColor(r, g, b, 217)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 0, 1);
            buffer.addVertex(matrix, 0.5f, -0.5f, 0).setUv(1, 1).setColor(r, g, b, 217)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 0, 1);
            buffer.addVertex(matrix, 0.5f, 0.5f, 0).setUv(1, 0).setColor(r, g, b, 217)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 0, 1);
            buffer.addVertex(matrix, -0.5f, 0.5f, 0).setUv(0, 0).setColor(r, g, b, 217)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 0, 1);
        });
    }

    private static void drawAmountText(SubmitNodeCollector collector, PoseStack poseStack, Font font, String text) {
        if (poseStack == null || font == null || text == null || text.isEmpty()) return;
        poseStack.pushPose();
        try {
            poseStack.translate(0.48f - font.width(text) * 0.04f, -0.5f, 0.01f);
            poseStack.scale(0.04f, -0.04f, 0.04f);
            collector.submitText(poseStack, 1, 1, FormattedCharSequence.forward(text, Style.EMPTY), false,
                    Font.DisplayMode.SEE_THROUGH, 15728880, 0xFF111111, 0, 0);
            collector.submitText(poseStack, 0, 0, FormattedCharSequence.forward(text, Style.EMPTY), false,
                    Font.DisplayMode.SEE_THROUGH, 15728880, 0xFFFFFFFF, 0, 0);
        } finally {
            poseStack.popPose();
        }
    }

    public static void drawTextInAir(SubmitNodeCollector collector, PoseStack poseStack, double x, double y, double z,
                                     float partialTick, String text) {
        if (poseStack == null || text == null || text.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Vec3 cameraPos = mc.gameRenderer.mainCamera().position();
        Quaternionf rotation = mc.gameRenderer.mainCamera().rotation();
        Font font = mc.font;
        poseStack.pushPose();
        try {
            poseStack.translate(x - cameraPos.x + 0.5, y - cameraPos.y + 0.5, z - cameraPos.z + 0.5);
            poseStack.rotate(rotation);
            poseStack.scale(0.0125f, -0.0125f, 0.0125f);
            float w = font.width(text) / 2f;
            collector.submitText(poseStack, -w, 0, FormattedCharSequence.forward(text, Style.EMPTY), true,
                    Font.DisplayMode.NORMAL, 15728880, 0xFFFFFFFF, 0, 0);
        } finally {
            poseStack.popPose();
        }
    }
}
