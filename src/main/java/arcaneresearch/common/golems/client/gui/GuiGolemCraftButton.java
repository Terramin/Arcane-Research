package arcaneresearch.common.golems.client.gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
public class GuiGolemCraftButton extends Button {
    static final Identifier TEX =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_golembuilder.png");
    public GuiGolemCraftButton(int x, int y, OnPress onPress) {
        super(x, y, 24, 16, Component.empty(), onPress, Button.DEFAULT_NARRATION);
    }
    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        if (!visible) {
            return;
        }
        int color = (active && isHovered()) ? 0xFFFFFFFF : 0xE6E6E6E6;
        graphics.blit(GuiPipeline.TEXTURED, TEX, getX(), getY(), 216, 64, 24, 16, 256, 256, color);
        if (!active) {
            graphics.blit(GuiPipeline.TEXTURED, TEX, getX(), getY(), 216, 40, 24, 16, 256, 256, color);
        }
    }
}
