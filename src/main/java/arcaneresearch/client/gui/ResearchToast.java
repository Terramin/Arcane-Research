package arcaneresearch.client.gui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.client.gui.screens.ResearchBrowserScreen;
import arcaneresearch.common.lib.utils.InventoryUtils;
import arcaneresearch.init.ModSounds;
public class ResearchToast implements Toast {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/base_hud.png");
    private static final long DISPLAY_TIME = 5000L;
    private final ResearchEntry entry;
    private final Component title;
    private final Component description;
    private long firstDrawTime;
    private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;
    public ResearchToast(ResearchEntry research) {
        this.entry = research;
        this.title = Component.translatable("research.complete");
        this.description = research.getLocalizedName();
    }
    private ResearchToast(ResearchEntry research, Component title, Component description) {
        this.entry = research;
        this.title = title;
        this.description = description;
    }
    public static ResearchToast discovered(ResearchEntry research) {
        return new ResearchToast(research,
                Component.translatable("arcaneresearch.research.toast.discovered"),
                research.getLocalizedName());
    }
    @Override
    public Toast.Visibility getWantedVisibility() {
        return this.wantedVisibility;
    }
    @Override
    public @Nullable Holder<SoundEvent> getSoundEvent() {
        return Holder.direct(ModSounds.LEARN.get());
    }
    @Override
    public void update(ToastManager manager, long fullyVisibleForMs) {
        if (firstDrawTime == 0) {
            firstDrawTime = fullyVisibleForMs;
        }
        long elapsed = fullyVisibleForMs - firstDrawTime;
        this.wantedVisibility = elapsed >= DISPLAY_TIME * manager.getNotificationDisplayTimeMultiplier()
                ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
    }
    private static void drawResearchIcon(GuiGraphicsExtractor graphics, ResearchEntry iconResearch, int iconX, int iconY) {
        if (iconResearch == null || iconResearch.getIcons() == null
                || iconResearch.getIcons().length == 0) {
            return;
        }
        int idx = (int) (System.currentTimeMillis() / 1000L % iconResearch.getIcons().length);
        Object icon = iconResearch.getIcons()[idx];
        if (icon instanceof Identifier rl) {
            int[] size = ResearchBrowserScreen.getTextureSize(rl);
            int w = Math.max(size[0], 1);
            int h = Math.max(size[1], 1);
            if (h > w && h % w == 0) {
                int m = h / w;
                int frame = (int) (System.currentTimeMillis() / 150L % m);
                graphics.pose().pushMatrix();
                graphics.pose().translate(iconX, iconY);
                graphics.pose().scale(16.0f / w, 16.0f / w);
                ResearchBrowserScreen.drawTextureRegion(graphics, rl, 0, 0, 0, frame * w, w, w, w, h);
                graphics.pose().popMatrix();
            } else if (w > h && w % h == 0) {
                int m = w / h;
                int frame = (int) (System.currentTimeMillis() / 150L % m);
                graphics.pose().pushMatrix();
                graphics.pose().translate(iconX, iconY);
                graphics.pose().scale(16.0f / h, 16.0f / h);
                ResearchBrowserScreen.drawTextureRegion(graphics, rl, 0, 0, frame * h, 0, h, h, w, h);
                graphics.pose().popMatrix();
            } else {
                ResearchBrowserScreen.drawFullTexture(graphics, rl, iconX, iconY, 16, 16);
            }
        } else if (icon instanceof ItemStack stack) {
            arcaneresearch.client.gui.GuiRenderHelper.renderItem(graphics,
                    InventoryUtils.cycleItemStack(stack), iconX, iconY);
        } else if (icon instanceof String str && str.startsWith("focus:")) {
            var fp = arcaneresearch.api.casters.FocusEngine.getElement(str.replace("focus:", "").trim());
            if (fp instanceof arcaneresearch.api.casters.FocusNode node) {
                arcaneresearch.client.gui.screens.FocalManipulatorScreen.drawPart(
                        graphics, node, iconX + 8, iconY + 8, 24.0f, false);
            }
        }
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long timeSinceLastVisible) {
        
        
        
        
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, 0, 0, 0, 96, this.width(), this.height(), 192, 128);
        drawResearchIcon(graphics, entry, 6, 8);
        graphics.text(font, title, 30, 7, 0xFFA239F1, false);
        String s = description.getString();
        float w = font.width(s);
        if (w > 124.0f) {
            float scale = 124.0f / w;
            graphics.pose().pushMatrix();
            graphics.pose().translate(30.0f, 18.0f);
            graphics.pose().scale(scale, scale);
            graphics.text(font, s, 0, 0, 0xFFFFAB09, false);
            graphics.pose().popMatrix();
        } else {
            graphics.text(font, s, 30, 18, 0xFFFFAB09, false);
        }
    }
    @Override
    public int width() {
        return 160;
    }
    @Override
    public int height() {
        return 32;
    }
    @Override
    public Object getToken() {
        return title.getString() + "|" + description.getString();
    }
}
