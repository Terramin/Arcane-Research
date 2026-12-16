package arcaneresearch.client.gui.widgets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import arcaneresearch.Arcaneresearch;
import java.util.function.Consumer;
public class PlusMinusButton extends AbstractWidget {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_base.png");
    private final boolean minus;
    private final Consumer<PlusMinusButton> onPress;
    public PlusMinusButton(int x, int y, boolean minus, Consumer<PlusMinusButton> onPress) {
        super(x, y, 10, 10, Component.empty());
        this.minus = minus;
        this.onPress = onPress;
    }
    public boolean isMinus() {
        return minus;
    }
    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        boolean hovered = isMouseOver(graphics.mouseX(), graphics.mouseY());
        int tint = hovered ? 0xFFFFFFFF : ARGB.colorFromFloat(0.9f, 0.9f, 0.9f, 0.9f);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, getX(), getY(), minus ? 0 : 10, 0, 10, 10, 256, 256, tint);
    }
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getX() && mouseX < getX() + width
                && mouseY >= getY() && mouseY < getY() + height;
    }
    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (onPress != null) {
            onPress.accept(this);
        }
    }
    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
