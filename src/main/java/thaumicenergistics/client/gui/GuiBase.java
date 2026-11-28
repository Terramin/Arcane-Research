package thaumicenergistics.client.gui;

// EN: Common 1.20.1 container-screen helpers replacing the old GL11-based GuiBase.
// RU: Общие помощники контейнерных экранов 1.20.1 вместо старого GuiBase на GL11.
// EN: Centralises aspect drawing/tooltips and slot backgrounds used by terminals and bus configurators.
// RU: Содержит общую отрисовку аспектов, подсказки и фон слотов для терминалов и шин.
// EN: Sprite-based slot backgrounds mirror the old AE2 bus.png / states.png coordinates.
// RU: Спрайтовые фоны слотов повторяют старые координаты bus.png / states.png из AE2.
// TODO(GUI-01B): upgrade icon tinting uses a flat alpha overlay instead of the old per-state sprites.
// RU: тонировка иконки апгрейда использует плоский альфа-слой вместо отдельных спрайтов состояний.

import java.util.ArrayList;
import java.util.List;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.lib.AspectRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class GuiBase<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected final List<Component> pendingAspectTooltip = new ArrayList<>();

    protected GuiBase(T menu, net.minecraft.world.entity.player.Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    /** EN: Draws an aspect icon and queues its tooltip for this frame. RU: Рисует иконку аспекта и запоминает подсказку на кадр. */
    protected void drawAspect(GuiGraphics graphics, int x, int y, Aspect aspect, int amount,
            int mouseX, int mouseY) {
        List<Component> tooltip = AspectRenderer.drawAspectWithTooltip(graphics, x, y, aspect, amount, mouseX, mouseY);
        if (tooltip != null) {
            pendingAspectTooltip.addAll(tooltip);
        }
    }

    /** EN: Renders aspect tooltips collected while drawing the grid. RU: Показывает подсказки аспектов, собранные при отрисовке сетки. */
    protected void renderAspectTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!pendingAspectTooltip.isEmpty()) {
            graphics.renderComponentTooltip(font, pendingAspectTooltip, mouseX, mouseY);
            pendingAspectTooltip.clear();
        }
    }

    /** EN: Flat fallback slot background box. RU: Рамка слота плоской заливкой (резервный вариант). */
    protected void drawSlotBackground(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0x55FFFFFF);
    }

    /**
     * EN: Draws the old AE2 slot border sprite; disabled ghost slots are drawn at 40% alpha like RV6.
     * RU: Рисует старый спрайт рамки слота AE2; отключённые призрачные слоты рисуются с альфой 40%, как в RV6.
     */
    protected void drawSlotBackground(GuiGraphics graphics, ResourceLocation texture, int x, int y,
            int srcX, int srcY, boolean enabled) {
        graphics.setColor(1f, 1f, 1f, enabled ? 1f : 0.4f);
        graphics.blit(texture, x - 1, y - 1, srcX, srcY, 18, 18);
        graphics.setColor(1f, 1f, 1f, 1f);
    }

    /**
     * EN: Draws an AE2 states.png icon by its old linear index (index / 16 = sprite row).
     * RU: Рисует иконку из states.png AE2 по старому линейному индексу (индекс / 16 = строка спрайта).
     */
    protected void drawStateIcon(GuiGraphics graphics, ResourceLocation texture, int x, int y,
            int index, float alpha) {
        int row = index / 16;
        int column = index - row * 16;
        graphics.setColor(1f, 1f, 1f, alpha);
        graphics.blit(texture, x, y, column * 16, row * 16, 16, 16);
        graphics.setColor(1f, 1f, 1f, 1f);
    }

    /** EN: Draws the tiled AE2-style terminal background: header, repeatable rows and bottom panel. RU: Рисует фон терминала в стиле AE2: шапка, повторяющиеся строки и нижняя панель. */
    protected void drawTerminalBackground(GuiGraphics graphics, ResourceLocation texture, int rows,
            int bottomSrcY, int bottomSrcHeight) {
        graphics.blit(texture, leftPos, topPos, 0, 0, imageWidth, 18);
        for (int row = 0; row < rows; row++) {
            graphics.blit(texture, leftPos, topPos + 18 + row * 18, 0, 18, imageWidth, 18);
        }
        graphics.blit(texture, leftPos, topPos + 16 + rows * 18, 0, bottomSrcY, imageWidth, bottomSrcHeight);
    }

    /** EN: Localized label used by all terminal headers. RU: Локализованная подпись в шапке всех терминалов. */
    protected void drawTitle(GuiGraphics graphics, Component component, int x, int y) {
        graphics.drawString(font, component, x, y, 0x4210752, false);
    }
}
