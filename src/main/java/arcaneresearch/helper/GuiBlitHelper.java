package arcaneresearch.helper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
public final class GuiBlitHelper {
    private GuiBlitHelper() {
    }
    public static void blit(GuiGraphicsExtractor graphics, Identifier tex,
            int x, int y, float u, float v, int w, int h, int texW, int texH) {
        graphics.blit(GuiPipeline.TEXTURED, tex, x, y, u, v, w, h, texW, texH);
    }
    public static void blit(GuiGraphicsExtractor graphics, Identifier tex,
            int x, int y, float u, float v, int w, int h, int texW, int texH, int color) {
        graphics.blit(GuiPipeline.TEXTURED, tex, x, y, u, v, w, h, w, h, texW, texH, color);
    }
}
