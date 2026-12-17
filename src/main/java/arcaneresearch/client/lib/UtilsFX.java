package arcaneresearch.client.lib;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
public class UtilsFX {
    public static final Identifier NODE_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/auranodes.png");
    public static final String[] colorNames = {
            "White", "Orange", "Magenta", "Light Blue", "Yellow", "Lime", "Pink", "Gray",
            "Light Gray", "Cyan", "Purple", "Blue", "Brown", "Green", "Red", "Black"
    };
    public static final String[] colorCodes = {
            "\u00a7f", "\u00a76", "\u00a7d", "\u00a79", "\u00a7e", "\u00a7a", "\u00a7d", "\u00a78",
            "\u00a77", "\u00a7b", "\u00a75", "\u00a79", "\u00a74", "\u00a72", "\u00a7c", "\u00a78"
    };
    public static final int[] colors = {
            15790320, 15435844, 12801229, 6719955, 14602026, 4312372, 14188952, 4408131,
            10526880, 2651799, 8073150, 2437522, 5320730, 3887386, 11743532, 1973019
    };
    public static final DecimalFormat myFormatter = new DecimalFormat("#######.##");
    public static float sysPartialTicks = 0.0F;
    public static boolean hideStackOverlay = false;
    public static void rotateToPlayer(com.mojang.blaze3d.vertex.PoseStack poseStack) {
        poseStack.mulPose(new Matrix4f().rotation(Minecraft.getInstance().gameRenderer.mainCamera().rotation()));
    }
    private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer builder, Matrix4f matrix,
                               float x, float y, float z, float u, float v,
                               float r, float g, float b, float a, int packedLight,
                               float nx, float ny, float nz) {
        builder.addVertex(matrix, x, y, z).setColor(r, g, b, a).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(nx, ny, nz);
    }
    public static void renderBillboardQuad(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                           float scale, float r, float g, float b, float a,
                                           int packedLight) {
        renderBillboardQuad(poseStack, builder, scale, 1, 1, 0, r, g, b, a, packedLight);
    }
    public static void renderBillboardQuad(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                           float scale, int gridX, int gridY, int frame,
                                           float r, float g, float b, float a, int packedLight) {
        poseStack.pushPose();
        rotateToPlayer(poseStack);
        int xm = frame % gridX;
        int ym = frame / gridY;
        float f1 = xm / (float) gridX;
        float f2 = f1 + 1.0f / gridX;
        float f3 = ym / (float) gridY;
        float f4 = f3 + 1.0f / gridY;
        Matrix4f matrix = poseStack.last().pose();
        vertex(builder, matrix, -scale, -scale, 0.0f, f2, f4, r, g, b, a, packedLight, 0.0f, 1.0f, 0.0f);
        vertex(builder, matrix, -scale, scale, 0.0f, f2, f3, r, g, b, a, packedLight, 0.0f, 1.0f, 0.0f);
        vertex(builder, matrix, scale, scale, 0.0f, f1, f3, r, g, b, a, packedLight, 0.0f, 1.0f, 0.0f);
        vertex(builder, matrix, scale, -scale, 0.0f, f1, f4, r, g, b, a, packedLight, 0.0f, 1.0f, 0.0f);
        poseStack.popPose();
    }
    public static void renderItemIn2D(Identifier texture, float thickness,
                                      com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack poseStack, int packedLight) {
        renderTextureIn3D(poseStack, buffer, 1.0F, 1.0F, 0.0F, 0.0F, 16, 16, thickness, packedLight);
    }
    public static void drawBeam(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                Vector s, Vector e, Vector p, float width,
                                int packedLight, float r, float g, float b, float a) {
        Vector ps = sub(s, p);
        Vector se = sub(e, s);
        Vector normal = cross(ps, se).normalize();
        Vector half = mul(normal, width);
        Vector p1 = add(s, half);
        Vector p2 = sub(s, half);
        Vector p3 = add(e, half);
        Vector p4 = sub(e, half);
        drawQuad(poseStack, builder, p1, p3, p4, p2, packedLight, r, g, b, a);
    }
    public static void drawBeam(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                Vector s, Vector e, Vector p, float width, int packedLight) {
        drawBeam(poseStack, builder, s, e, p, width, packedLight, 1.0F, 1.0F, 1.0F, 1.0F);
    }
    public static void drawQuad(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                Vector p1, Vector p2, Vector p3, Vector p4,
                                int packedLight, float r, float g, float b, float a) {
        Matrix4f matrix = poseStack.last().pose();
        vertex(builder, matrix, p1.getX(), p1.getY(), p1.getZ(), 0.0F, 0.0F, r, g, b, a, packedLight, 0.0F, 1.0F, 0.0F);
        vertex(builder, matrix, p2.getX(), p2.getY(), p2.getZ(), 1.0F, 0.0F, r, g, b, a, packedLight, 0.0F, 1.0F, 0.0F);
        vertex(builder, matrix, p3.getX(), p3.getY(), p3.getZ(), 1.0F, 1.0F, r, g, b, a, packedLight, 0.0F, 1.0F, 0.0F);
        vertex(builder, matrix, p4.getX(), p4.getY(), p4.getZ(), 0.0F, 1.0F, r, g, b, a, packedLight, 0.0F, 1.0F, 0.0F);
    }
    public static void renderFacingQuad(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                        double px, double py, double pz,
                                        int gridX, int gridY, int frame, float scale,
                                        int color, float alpha, int packedLight) {
        poseStack.pushPose();
        poseStack.translate((float) px, (float) py, (float) pz);
        rotateToPlayer(poseStack);
        int xm = frame % gridX;
        int ym = frame / gridY;
        float f1 = xm / (float) gridX;
        float f2 = f1 + 1.0F / gridX;
        float f3 = ym / (float) gridY;
        float f4 = f3 + 1.0F / gridY;
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        Matrix4f matrix = poseStack.last().pose();
        vertex(builder, matrix, -scale, -scale, 0.0F, f2, f4, r, g, b, alpha, packedLight, 0.0F, 1.0F, 0.0F);
        vertex(builder, matrix, -scale, scale, 0.0F, f2, f3, r, g, b, alpha, packedLight, 0.0F, 1.0F, 0.0F);
        vertex(builder, matrix, scale, scale, 0.0F, f1, f3, r, g, b, alpha, packedLight, 0.0F, 1.0F, 0.0F);
        vertex(builder, matrix, scale, -scale, 0.0F, f1, f4, r, g, b, alpha, packedLight, 0.0F, 1.0F, 0.0F);
        poseStack.popPose();
    }
    public static void renderFacingQuad(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                        double px, double py, double pz,
                                        int gridX, int gridY, int frame, float scale,
                                        int color, float alpha, int blend, float partialTicks,
                                        int packedLight) {
        renderFacingQuad(poseStack, builder, px, py, pz, gridX, gridY, frame, scale,
                color, alpha, packedLight);
    }
    public static void drawTexturedQuad(GuiGraphicsExtractor graphics, Identifier texture, float x, float y,
                                        float u, float v, float w, float h, float z) {
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) x, (int) y, u, v, (int) w, (int) h, 256, 256);
    }
    public static void drawTexturedQuad(GuiGraphicsExtractor graphics, Identifier texture, float x, float y,
                                        float u, float v, float w, float h, float z, int color) {
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) x, (int) y, u, v, (int) w, (int) h, 256, 256, color);
    }
    public static void drawTexturedQuad(GuiGraphicsExtractor graphics, Identifier texture, float x, float y,
                                        float u, float v, float w, float h) {
        drawTexturedQuad(graphics, texture, x, y, u, v, w, h, 0.0F);
    }
    public static void drawTexturedQuadF(GuiGraphicsExtractor graphics, Identifier texture, float x, float y,
                                         float u, float v, float w, float h, float z) {
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) x, (int) y, u, v, 16, 16, (int) w, (int) h, 16, 16);
    }
    public static void drawTexturedQuadF(GuiGraphicsExtractor graphics, Identifier texture, float x, float y,
                                         float u, float v, float w, float h) {
        drawTexturedQuadF(graphics, texture, x, y, u, v, w, h, 0.0F);
    }
    public static void drawTexturedQuadFull(GuiGraphicsExtractor graphics, Identifier texture, float x, float y) {
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) x, (int) y, 0, 0, 16, 16, 16, 16);
    }
    public static void drawTexturedQuadFull(GuiGraphicsExtractor graphics, Identifier texture,
                                            float x, float y, int color) {
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) x, (int) y, 0, 0, 16, 16, 16, 16, color);
    }
    public static void drawTexturedQuadFull(GuiGraphicsExtractor graphics, Identifier texture,
                                            float x, float y, float z) {
        drawTexturedQuadFull(graphics, texture, x, y);
    }
    public static void renderItemInGUI(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int z) {
        if (stack.isEmpty()) {
            return;
        }
        graphics.item(stack, x, y);
    }
    public static void renderItemInGUI(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        renderItemInGUI(graphics, stack, x, y, 0);
    }
    public static void renderQuadCentered(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                          int gridX, int gridY, int frame, float scale,
                                          float red, float green, float blue,
                                          float alpha, int packedLight) {
        int xm = frame % gridX;
        int ym = frame / gridY;
        float f1 = xm / (float) gridX;
        float f2 = f1 + 1.0F / gridX;
        float f3 = ym / (float) gridY;
        float f4 = f3 + 1.0F / gridY;
        float s = scale * 0.5F;
        Matrix4f matrix = poseStack.last().pose();
        vertex(builder, matrix, -s, s, 0.0F, f2, f4, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        vertex(builder, matrix, s, s, 0.0F, f2, f3, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        vertex(builder, matrix, s, -s, 0.0F, f1, f3, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        vertex(builder, matrix, -s, -s, 0.0F, f1, f4, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
    }
    public static void renderQuadCentered(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder) {
        renderQuadCentered(poseStack, builder, 1, 1, 0, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0xF000F0);
    }
    public static void renderQuadCentered(com.mojang.blaze3d.vertex.PoseStack poseStack, SubmitNodeCollector collector,
                                          Identifier texture, float scale,
                                          float red, float green, float blue,
                                          int packedLight, int blend, float alpha) {
        renderQuadCentered(poseStack, collector, texture, 1, 1, 0, scale,
                red, green, blue, packedLight, blend, alpha);
    }
    public static void renderQuadCentered(com.mojang.blaze3d.vertex.PoseStack poseStack, SubmitNodeCollector collector,
                                          Identifier texture,
                                          int gridX, int gridY, int frame, float scale,
                                          float red, float green, float blue,
                                          int packedLight, int blend, float alpha) {
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(texture), (pose, buffer) -> {
            int xm = frame % gridX;
            int ym = frame / gridY;
            float f1 = xm / (float) gridX;
            float f2 = f1 + 1.0F / gridX;
            float f3 = ym / (float) gridY;
            float f4 = f3 + 1.0F / gridY;
            float s = scale * 0.5F;
            Matrix4f matrix = pose.pose();
            vertex(buffer, matrix, -s, s, 0.0F, f2, f4, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
            vertex(buffer, matrix, s, s, 0.0F, f2, f3, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
            vertex(buffer, matrix, s, -s, 0.0F, f1, f3, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
            vertex(buffer, matrix, -s, -s, 0.0F, f1, f4, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        });
    }
    public static void renderQuadFromIcon(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                          TextureAtlasSprite icon, float scale,
                                          float red, float green, float blue,
                                          float alpha, int packedLight) {
        float f1 = icon.getU1();
        float f2 = icon.getV0();
        float f3 = icon.getU0();
        float f4 = icon.getV1();
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        Matrix4f matrix = poseStack.last().pose();
        vertex(builder, matrix, 0.0F, 0.0F, 0.0F, f1, f4, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        vertex(builder, matrix, 1.0F, 0.0F, 0.0F, f3, f4, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        vertex(builder, matrix, 1.0F, 1.0F, 0.0F, f3, f2, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        vertex(builder, matrix, 0.0F, 1.0F, 0.0F, f1, f2, red, green, blue, alpha, packedLight, 0.0F, 0.0F, 1.0F);
        poseStack.popPose();
    }
    public static void renderQuadFromIcon(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                          TextureAtlasSprite icon, float scale,
                                          float red, float green, float blue,
                                          int brightness, int blend, float opacity) {
        renderQuadFromIcon(poseStack, builder, icon, scale, red, green, blue, opacity, brightness);
    }
    public static void drawTag(GuiGraphicsExtractor graphics, int x, int y, Aspect aspect,
                               float amount, int bonus, float alpha, boolean grayscale) {
        if (aspect == null) {
            return;
        }
        AspectRenderer.drawAspect(graphics, x, y, aspect, amount, bonus, alpha, grayscale);
    }
    public static void drawTag(GuiGraphicsExtractor graphics, double x, double y, Aspect aspect,
                               float amount, int bonus, float alpha, boolean grayscale) {
        drawTag(graphics, (int) x, (int) y, aspect, amount, bonus, alpha, grayscale);
    }
    public static void drawTag(GuiGraphicsExtractor graphics, int x, int y, Aspect aspect,
                               float amount, int bonus) {
        drawTag(graphics, x, y, aspect, amount, bonus, 1.0F, false);
    }
    public static void drawTag(GuiGraphicsExtractor graphics, int x, int y, Aspect aspect) {
        drawTag(graphics, x, y, aspect, 0.0F, 0, 1.0F, false);
    }
    public static void drawCustomTooltip(GuiGraphicsExtractor graphics, Font font, List<String> text,
                                         int x, int y, int subTipColor) {
        drawCustomTooltip(graphics, font, text, x, y, subTipColor, false);
    }
    public static void drawCustomTooltip(GuiGraphicsExtractor graphics, Font font, List<String> text,
                                         int x, int y, int subTipColor, boolean ignoreMouse) {
        if (text == null || text.isEmpty()) {
            return;
        }
        List<Component> lines = new ArrayList<>(text.size());
        for (int i = 0; i < text.size(); i++) {
            String line = text.get(i).replace("@@", "");
            if (subTipColor != -99) {
                line = (i == 0 ? "\u00a7" + Integer.toHexString(subTipColor) : "\u00a77") + line;
            }
            lines.add(Component.literal(line));
        }
        graphics.setComponentTooltipForNextFrame(font, lines, x, y);
    }
    public static void drawGradientRect(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2,
                                        int colorStart, int colorEnd) {
        graphics.fillGradient(x1, y1, x2, y2, colorStart, colorEnd);
    }
    public static boolean renderItemStack(GuiGraphicsExtractor graphics, ItemStack stack,
                                          int x, int y, String tooltip) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        graphics.item(stack, x, y);
        if (!hideStackOverlay) {
            graphics.itemDecorations(Minecraft.getInstance().font, stack, x, y, tooltip);
        }
        return true;
    }
    public static boolean renderItemStackShaded(GuiGraphicsExtractor graphics, ItemStack stack,
                                                int x, int y, String tooltip, float shade) {
        return renderItemStack(graphics, stack, x, y, tooltip);
    }
    public static void renderItemIn2D(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                      TextureAtlasSprite icon, float thickness, int packedLight) {
        renderTextureIn3D(poseStack, builder, icon.getU1(), icon.getV0(),
                icon.getU0(), icon.getV1(), 16, 16, thickness,
                packedLight, 1.0F, 1.0F, 1.0F, 1.0F);
    }
    public static void renderTextureIn3D(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                         float maxU, float maxV, float minU, float minV,
                                         int width, int height, float thickness,
                                         int packedLight,
                                         float r, float g, float b, float a) {
        Matrix4f matrix = poseStack.last().pose();
        quad3D(builder, matrix, packedLight, r, g, b, a,
                0.0F, 0.0F, 0.0F, maxU, minV, 0.0F, 0.0F, 1.0F,
                1.0F, 0.0F, 0.0F, minU, minV,
                1.0F, 1.0F, 0.0F, minU, maxV,
                0.0F, 1.0F, 0.0F, maxU, maxV);
        quad3D(builder, matrix, packedLight, r, g, b, a,
                0.0F, 1.0F, -thickness, maxU, maxV, 0.0F, 0.0F, -1.0F,
                1.0F, 1.0F, -thickness, minU, maxV,
                1.0F, 0.0F, -thickness, minU, minV,
                0.0F, 0.0F, -thickness, maxU, minV);
        float f5 = 0.5F * (maxU - minU) / width;
        float f6 = 0.5F * (minV - maxV) / height;
        for (int k = 0; k < width; k++) {
            float f7 = k / (float) width;
            float f8 = maxU + (minU - maxU) * f7 - f5;
            quad3D(builder, matrix, packedLight, r, g, b, a,
                    f7, 0.0F, -thickness, f8, minV, -1.0F, 0.0F, 0.0F,
                    f7, 0.0F, 0.0F, f8, minV,
                    f7, 1.0F, 0.0F, f8, maxV,
                    f7, 1.0F, -thickness, f8, maxV);
        }
        for (int k = 0; k < width; k++) {
            float f7 = k / (float) width;
            float f8 = maxU + (minU - maxU) * f7 - f5;
            float f9 = f7 + 1.0F / width;
            quad3D(builder, matrix, packedLight, r, g, b, a,
                    f9, 1.0F, -thickness, f8, maxV, 1.0F, 0.0F, 0.0F,
                    f9, 1.0F, 0.0F, f8, maxV,
                    f9, 0.0F, 0.0F, f8, minV,
                    f9, 0.0F, -thickness, f8, minV);
        }
        for (int k = 0; k < height; k++) {
            float f7 = k / (float) height;
            float f8 = minV + (maxV - minV) * f7 - f6;
            float f9 = f7 + 1.0F / height;
            quad3D(builder, matrix, packedLight, r, g, b, a,
                    0.0F, f9, 0.0F, maxU, f8, 0.0F, 1.0F, 0.0F,
                    1.0F, f9, 0.0F, minU, f8,
                    1.0F, f9, -thickness, minU, f8,
                    0.0F, f9, -thickness, maxU, f8);
        }
        for (int k = 0; k < height; k++) {
            float f7 = k / (float) height;
            float f8 = minV + (maxV - minV) * f7 - f6;
            quad3D(builder, matrix, packedLight, r, g, b, a,
                    1.0F, f7, 0.0F, minU, f8, 0.0F, -1.0F, 0.0F,
                    0.0F, f7, 0.0F, maxU, f8,
                    0.0F, f7, -thickness, maxU, f8,
                    1.0F, f7, -thickness, minU, f8);
        }
    }
    public static void renderTextureIn3D(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer builder,
                                         float maxU, float maxV, float minU, float minV,
                                         int width, int height, float thickness,
                                         int packedLight) {
        renderTextureIn3D(poseStack, builder, maxU, maxV, minU, minV, width, height,
                thickness, packedLight, 1.0F, 1.0F, 1.0F, 1.0F);
    }
    private static void quad3D(com.mojang.blaze3d.vertex.VertexConsumer builder, Matrix4f matrix, int packedLight,
                               float r, float g, float b, float a,
                               float x1, float y1, float z1, float u1, float v1,
                               float nx, float ny, float nz,
                               float x2, float y2, float z2, float u2, float v2,
                               float x3, float y3, float z3, float u3, float v3,
                               float x4, float y4, float z4, float u4, float v4) {
        vertex(builder, matrix, x1, y1, z1, u1, v1, r, g, b, a, packedLight, nx, ny, nz);
        vertex(builder, matrix, x2, y2, z2, u2, v2, r, g, b, a, packedLight, nx, ny, nz);
        vertex(builder, matrix, x3, y3, z3, u3, v3, r, g, b, a, packedLight, nx, ny, nz);
        vertex(builder, matrix, x4, y4, z4, u4, v4, r, g, b, a, packedLight, nx, ny, nz);
    }
    public static Vector add(Vector a, Vector b) {
        return new Vector(a.x + b.x, a.y + b.y, a.z + b.z);
    }
    public static Vector sub(Vector a, Vector b) {
        return new Vector(a.x - b.x, a.y - b.y, a.z - b.z);
    }
    public static Vector mul(Vector a, float f) {
        return new Vector(a.x * f, a.y * f, a.z * f);
    }
    public static Vector cross(Vector a, Vector b) {
        return new Vector(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x);
    }
    public static Vector Add(Vector a, Vector b) {
        return add(a, b);
    }
    public static Vector Sub(Vector a, Vector b) {
        return sub(a, b);
    }
    public static Vector Mul(Vector a, float f) {
        return mul(a, f);
    }
    public static Vector Cross(Vector a, Vector b) {
        return cross(a, b);
    }
    public static class Vector {
        public float x;
        public float y;
        public float z;
        public Vector(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
        public float getX() {
            return x;
        }
        public float getY() {
            return y;
        }
        public float getZ() {
            return z;
        }
        public float norm() {
            return (float) Math.sqrt(x * x + y * y + z * z);
        }
        public Vector normalize() {
            float n = norm();
            return n == 0.0F ? new Vector(0.0F, 0.0F, 0.0F) : new Vector(x / n, y / n, z / n);
        }
    }
}
