package arcaneresearch.client.gui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.research.ResearchCategory;
public final class GuiRenderHelper {
    private GuiRenderHelper() {
    }
    public static void renderItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }
        graphics.item(stack, x, y);
    }
     










    public static void renderItemOnLayer(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, float z) {
        if (stack.isEmpty()) {
            return;
        }
        graphics.item(stack, x, y);
    }
     





    public static void renderCategoryIcon(GuiGraphicsExtractor graphics, ResearchCategory category,
                                          int x, int y, int size) {
        renderCategoryIcon(graphics, category, x, y, size, -1);
    }

    public static void renderCategoryIcon(GuiGraphicsExtractor graphics, ResearchCategory category,
                                          int x, int y, int size, int color) {
        if (category == null || !category.hasIcon()) {
            return;
        }
        ItemStack stack = category.getIconItem();
        if (!stack.isEmpty()) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            if (size != 16) {
                graphics.pose().scale(size / 16f, size / 16f);
            }
            renderItem(graphics, stack, 0, 0);
            graphics.pose().popMatrix();
        } else {
            graphics.blit(GuiPipeline.TEXTURED, category.icon, x, y, 0, 0, size, size, 32, 32, 32, 32, color);
        }
    }

    public static void renderItemWithDecorations(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        renderItemWithDecorations(graphics, Minecraft.getInstance().font, stack, x, y);
    }
    public static void renderItemWithDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }
        graphics.item(stack, x, y);
        graphics.itemDecorations(font, stack, x, y);
    }
}
