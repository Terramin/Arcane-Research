package arcaneresearch.client.lib;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix3x2fStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;

import java.awt.Color;
import java.util.ArrayList;

public class NotifyHandler {

    private static final Identifier SPARKLE_1 =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/sparkle.png");
    private static final Identifier SPARKLE_2 =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/sparkle2.png");

    public static void handleNotifications(GuiGraphicsExtractor graphics, long time) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden()) {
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

    public static void renderNotifyHUD(GuiGraphicsExtractor graphics, Minecraft mc, int sw, int sh, long time) {
        Matrix3x2fStack pose = graphics.pose();

        
        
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
            pose.pushMatrix();
            pose.translate((float) (sw - size - 10), (float) ((sh - entry * 8) + shift));
            pose.scale(0.5F, 0.5F);
            graphics.text(mc.font, text, -4, -8, color, true);
            pose.popMatrix();

            if (li.image != null) {
                pose.pushMatrix();
                pose.translate((float) (sw - 9), (float) ((sh - entry * 8) + shift - 6.0F));
                pose.scale(0.03125F, 0.03125F);
                UtilsFX.drawTexturedQuad(graphics, li.image, 0, 0, 0, 0, 256, 256, -90.0F,
                        ((alpha / 2) << 24) | (li.color & 0xFFFFFF));
                pose.popMatrix();
            }

            if (entry == notifications.size() - 1 && li.created > time) {
                float scale = (float) (li.created - time) / (PlayerNotifications.notificationDelay / 4.0F);
                alpha = 255 - (int) (scale * 240.0F);
                pose.pushMatrix();
                pose.translate((float) ((sw - 5) - 8.0F * scale - (1.0F - scale) * (1.0F - scale) * (1.0F - scale) * size * 3.0F), (float) ((sh - entry * 8) + shift - 2.0F - 8.0F * scale));
                pose.scale(scale, scale);
                
                int frame = ((mc.player != null ? mc.player.tickCount : 0) + entry * 3) & 1;
                Identifier sparkleTexture = (frame & 1) == 0 ? SPARKLE_1 : SPARKLE_2;
                // 1.20.1 drew the sparkle with blendFunc(SRC_ALPHA, ONE) and
                // setShaderColor(1, 1, 1, 0.8F - alpha / 320.0F): white RGB and the fade in the alpha channel.
                // MOJANG_LOGO is the textured GUI pipeline using that SRC_ALPHA/ONE blend.
                int sparkleAlpha = ((int) ((0.8F - alpha / 320.0F) * 255.0F)) & 0xFF;
                graphics.blit(net.minecraft.client.gui.GuiPipeline.MOJANG_LOGO, sparkleTexture,
                        0, 0, 0, 0, 16, 16, 16, 16,
                        (sparkleAlpha << 24) | 0xFFFFFF);
                pose.popMatrix();
            }
        }
    }

    public static void renderAspectHUD(GuiGraphicsExtractor graphics, Minecraft mc, int sw, int sh, long time) {
        Matrix3x2fStack pose = graphics.pose();
        float mainAlpha = 0.0F;

        ArrayList<PlayerNotifications.AspectNotification> notifications = PlayerNotifications.getAspectListAndUpdate(time);
        for (int entry = 0; entry < notifications.size(); entry++) {
            PlayerNotifications.AspectNotification li = notifications.get(entry);

            if (li.created > time) {
                continue;
            }

            if (li.aspect.getImage() != null) {
                pose.pushMatrix();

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

                pose.translate((float) x, (float) y);
                pose.scale(0.075F * alpha, 0.075F * alpha);
                UtilsFX.drawTexturedQuad(graphics, li.aspect.getImage(), 0, 0, 0, 0, 256, 256, -90.0F,
                        ((int) (alpha * 0.66F * 255.0F) << 24) | (li.aspect.getColor() & 0xFFFFFF));
                pose.popMatrix();
            }
        }

        if (mainAlpha > 0.0F) {
            try {
                graphics.fakeItem(new net.minecraft.world.item.ItemStack(arcaneresearch.init.ModItems.THAUMONOMICON.get()), sw - 16, 0);
            } catch (Exception ignored) {
            }
        }
    }
}
