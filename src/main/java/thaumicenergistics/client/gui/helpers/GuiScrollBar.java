package thaumicenergistics.client.gui.helpers;

// EN: 1.20.1 port of the old GuiScrollBar: a light, GUI-local scrollbar driven by GuiGraphics.
// RU: Порт старого GuiScrollBar на 1.20.1: лёгкий ползунок, привязанный к координатам GUI и GuiGraphics.
// EN: Keeps the old click()/wheel() semantics (position measured in rows, not pixels).
// RU: Сохраняет старую семантику click()/wheel() (позиция измеряется в строках, а не в пикселях).
// TODO(GUI-03): dragging is treated as repeated clicks; AE2's composite Scrollbar has smoother drag handling.
// TODO(GUI-03): перетаскивание обрабатывается как повторяющиеся клики; у AE2 есть более плавный композитный Scrollbar.

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class GuiScrollBar {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "minecraft", "textures/gui/container/creative_inventory/tabs.png");

    private final int x;
    private final int y;
    private final int height;
    private int rows = 6;
    private int minScroll = 0;
    private int maxScroll = 0;
    private int currentPosition = 0;

    public GuiScrollBar(int x, int y, int height) {
        this.x = x;
        this.y = y;
        this.height = height;
    }

    /** EN: Draws the handle using vanilla creative-inventory tab sprites. RU: Рисует ползунок спрайтами вкладок креативного инвентаря. */
    public void draw(GuiGraphics graphics, int guiLeft, int guiTop) {
        if (getRange() == 0) {
            graphics.blit(TEXTURE, guiLeft + x, guiTop + y, 244, 0, 12, 15);
        } else {
            int offset = (currentPosition - minScroll) * (height - 15) / getRange();
            graphics.blit(TEXTURE, guiLeft + x, guiTop + y + offset, 232, 0, 12, 15);
        }
    }

    /** EN: Mouse wheel: positive/negative deltas move by whole rows. RU: Колесо мыши: дельта сдвигает на целые строки. */
    public void wheel(float delta) {
        delta = Math.max(Math.min(-delta, 1), -1);
        currentPosition += (int) (delta * rows);
        lockRange();
    }

    /** EN: Handles a vanilla mouse-wheel delta and reports whether scrolling was possible. RU: Обрабатывает дельту колеса мыши и сообщает, была ли прокрутка возможна. */
    public boolean wheelDelta(double delta) {
        if (getRange() == 0) {
            return false;
        }
        wheel((float) delta);
        return true;
    }

    /** EN: Click/drag inside the track, mirroring the 1.12 formula. RU: Клик/перетаскивание в дорожке, по формуле из 1.12. */
    public void click(int mouseY) {
        if (getRange() == 0) {
            return;
        }
        int position = mouseY - y;
        position = minScroll + ((position * 2 * getRange() / height));
        currentPosition = (position + 1) >> 1;
        lockRange();
    }

    private void lockRange() {
        currentPosition = Math.max(Math.min(currentPosition, maxScroll), minScroll);
    }

    public void setRange(int min, int max, int rows) {
        minScroll = min;
        maxScroll = Math.max(min, max);
        this.rows = rows;
        lockRange();
    }

    public int getRange() {
        return maxScroll - minScroll;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getHeight() {
        return height;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public int getRows() {
        return rows;
    }

    /** EN: Hit test in GUI-local coordinates. RU: Проверка попадания в локальных координатах GUI. */
    public boolean isMouseOver(int mouseX, int mouseY, int guiLeft, int guiTop) {
        int localX = mouseX - guiLeft;
        int localY = mouseY - guiTop;
        return localX >= x && localX <= x + 15 && localY >= y && localY <= y + height;
    }
}
