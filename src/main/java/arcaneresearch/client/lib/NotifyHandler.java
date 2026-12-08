package arcaneresearch.client.lib;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.Arcaneresearch;

import java.awt.Color;
import java.util.ArrayList;

@OnlyIn(Dist.CLIENT)
public class NotifyHandler {

    private static final ResourceLocation SPARKLE_1 =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/sparkle.png");
    private static final ResourceLocation SPARKLE_2 =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/sparkle2.png");

    public static void handleNotifications(GuiGraphics graphics, long time) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return;
        }
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        if (!PlayerNotifications.getListAndUpdate(time).isEmpty()) {
            renderNotifyHUD(graphics, mc, sw, sh, time);
        }
        if (!PlayerNotifications.getAspectListAndUpdate(time).isEmpty()) {
            renderAspectHUD(graphics, mc, sw, sh, time);
        }
    }

    public static void renderNotifyHUD(GuiGraphics graphics, Minecraft mc, int sw, int sh, long time) {
        PoseStack pose = graphics.pose();

        // В оригинале перед отрисовкой уведомлений отключался depth test,
        // поэтому блик рисовался поверх текста.
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        ArrayList<PlayerNotifications.Notification> notifications = PlayerNotifications.getListAndUpdate(time);
        int entry = 0;
        float shift = -8.0F;
        for (; entry < notifications.size() && entry < PlayerNotifications.notificationMax; entry++) {
            PlayerNotifications.Notification li = notifications.get(entry);

            String text = li.text;
            int size = mc.font.width(text) / 2;
            int alpha = 255;
            if (entry == notifications.size() - 1 && li.created > time) {
                alpha = 255 - (int) ((float) (li.created - time) / (PlayerNotifications.notificationDelay / 4.0F) * 240.0F);
            }
            if (li.expire < time + PlayerNotifications.notificationDelay) {
                alpha = (int) (255.0F - (float) (time + PlayerNotifications.notificationDelay - li.expire) / PlayerNotifications.notificationDelay * 240.0F);
                shift = -8.0F * alpha / 255.0F;
            }

            int color = ((alpha / 2) << 24) + 16711680 + 65280 + 255;
            pose.pushPose();
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            pose.translate((sw - size - 10), (sh - entry * 8) + shift, 0.0F);
            pose.scale(0.5F, 0.5F, 0.5F);
            graphics.drawString(mc.font, text, -4, -8, color, true);
            pose.popPose();

            if (li.image != null) {
                pose.pushPose();
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                pose.translate((sw - 9), (sh - entry * 8) + shift - 6.0F, 0.0F);
                pose.scale(0.03125F, 0.03125F, 0.03125F);
                Color c = new Color(li.color);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderTexture(0, UtilsFX.strippedAspectTexture(li.image));
                RenderSystem.setShaderColor(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, alpha / 511.0F);
                UtilsFX.drawTexturedQuad(graphics, 0, 0, 0, 0, 256, 256, -90.0F);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            }

            if (entry == notifications.size() - 1 && li.created > time) {
                float scale = (float) (li.created - time) / (PlayerNotifications.notificationDelay / 4.0F);
                alpha = 255 - (int) (scale * 240.0F);
                pose.pushPose();
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                pose.translate((sw - 5) - 8.0F * scale - (1.0F - scale) * (1.0F - scale) * (1.0F - scale) * size * 3.0F, (sh - entry * 8) + shift - 2.0F - 8.0F * scale, 0.0F);
                pose.scale(scale, scale, scale);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.8F - alpha / 320.0F);
                // Как в оригинале: чередование кадров по tickCount + entry*3
                int frame = ((mc.player != null ? mc.player.tickCount : 0) + entry * 3) & 1;
                ResourceLocation sparkleTexture = (frame & 1) == 0 ? SPARKLE_1 : SPARKLE_2;
                UtilsFX.drawTexturedQuadFull(graphics, sparkleTexture, 0, 0, -90 - notifications.size());
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                RenderSystem.defaultBlendFunc();
                pose.popPose();
            }
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    public static void renderAspectHUD(GuiGraphics graphics, Minecraft mc, int sw, int sh, long time) {
        PoseStack pose = graphics.pose();

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        float mainAlpha = 0.0F;

        ArrayList<PlayerNotifications.AspectNotification> notifications = PlayerNotifications.getAspectListAndUpdate(time);
        for (int entry = 0; entry < notifications.size(); entry++) {
            PlayerNotifications.AspectNotification li = notifications.get(entry);

            if (li.created > time) {
                continue;
            }

            if (li.aspect.getImage() != null) {
                pose.pushPose();

                int startX = (int) (sw * li.startX);
                int startY = (int) (sh * li.startY);

                int endX = sw;
                int endY = -8;

                int bezierX = (int) (sw * (0.25F + li.startX));
                int bezierY = (int) (sh * li.startY);
                double t = (double) (time - li.created) / (double) (li.expire - li.created);

                double x = (1.0D - t) * (1.0D - t) * startX + 2.0D * (1.0D - t) * t * bezierX + t * t * endX;
                double y = (1.0D - t) * (1.0D - t) * startY + 2.0D * (1.0D - t) * t * bezierY + t * t * endY;

                float alpha = 1.0F;

                if (t < 0.30000001192092896D) {
                    alpha = (float) (t / 0.30000001192092896D);
                } else if (t > 0.6600000262260437D) {
                    alpha = (float) (1.0D - (t - 0.6600000262260437D) / 0.3400000035762787D);
                }
                if (alpha > mainAlpha) mainAlpha = alpha;

                pose.translate(x, y, 0.0D);
                pose.scale((0.075F * alpha), (0.075F * alpha), (0.075F * alpha));
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderTexture(0, UtilsFX.strippedAspectTexture(li.aspect.getImage()));
                Color c = new Color(li.aspect.getColor());
                RenderSystem.setShaderColor(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, alpha * 0.66F);
                UtilsFX.drawTexturedQuad(graphics, 0, 0, 0, 0, 256, 256, -90.0F);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            }
        }

        if (mainAlpha > 0.0F) {
            try {
                pose.pushPose();
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderTexture(0, ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/item/thaumonomicon.png"));
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, mainAlpha);
                pose.translate((sw - 16), 0.0D, 0.0D);
                pose.scale(0.0625F, 0.0625F, 0.0625F);
                UtilsFX.drawTexturedQuad(graphics, 0, 0, 0, 0, 256, 256, -90.0F);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                pose.popPose();
            } catch (Exception ignored) {
            }
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
    }
}
