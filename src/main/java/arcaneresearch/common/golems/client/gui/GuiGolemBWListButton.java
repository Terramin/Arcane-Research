package arcaneresearch.common.golems.client.gui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import java.util.function.BooleanSupplier;
public class GuiGolemBWListButton extends Button {
    static final Identifier TEX =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_base.png");
    private final BooleanSupplier blacklist;
    public GuiGolemBWListButton(int x, int y, BooleanSupplier blacklist, OnPress onPress) {
        super(x, y, 16, 16, Component.empty(), onPress, Button.DEFAULT_NARRATION);
        this.blacklist = blacklist;
    }
    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        if (!visible) {
            return;
        }
        int color = isHovered() ? 0xFFFFFFFF : 0xE6E6E6E6;
        boolean isBlacklist = blacklist.getAsBoolean();
        if (isBlacklist) {
            graphics.blit(GuiPipeline.TEXTURED, TEX, getX(), getY(), 0, 136, 16, 16, 256, 256, color);
        } else {
            graphics.blit(GuiPipeline.TEXTURED, TEX, getX(), getY(), 16, 136, 16, 16, 256, 256, color);
        }
        if (isHovered()) {
            String s = Component.translatable(isBlacklist ? "button.bl" : "button.wl").getString();
            graphics.centeredText(Minecraft.getInstance().font, s, getX() + 8, getY() + 17, 0xFFFFFFFF);
        }
    }
}
