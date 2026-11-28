package thaumicenergistics.client.gui.crafting;

// EN: Arcane terminal screen (stub layout). The old GUI had vis HUD, ME grid, search and sort buttons.
// RU: Экран арканого терминала (заглушка). Старый GUI имел HUD vis, сетку ME, поиск и сортировку.
// EN: TODO(GUI-09): rebuild the full GUI on GuiGraphics with AspectRenderer icons and vis display.
// RU: TODO(GUI-09): пересобрать полный GUI на GuiGraphics с иконками AspectRenderer и HUD vis.

import arcaneresearch.api.aura.AuraHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import thaumicenergistics.container.crafting.ContainerArcaneTerminal;

@OnlyIn(Dist.CLIENT)
public final class GuiArcaneTerminal extends AbstractContainerScreen<ContainerArcaneTerminal> {
    public GuiArcaneTerminal(ContainerArcaneTerminal menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // EN: TODO(GUI-09B): draw AE2-style terminal background and matrix slots.
        // RU: TODO(GUI-09B): рисовать фон терминала в стиле AE2 и слоты матрицы.
        renderBackground(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        // EN: TODO(GUI-09C): show the ME item grid, search field and aspect icons as in RV6.
        // RU: TODO(GUI-09C): показывать ME-сетку предметов, поле поиска и иконки аспектов как в RV6.
        if (minecraft.level != null) {
            float vis = AuraHelper.getVis(minecraft.level, menu.getPos());
            graphics.drawString(minecraft.font, "VIS: " + String.format("%.1f", vis), leftPos + 8, topPos + 8, 0xFFFFFF);
        }
        renderTooltip(graphics, mouseX, mouseY);
    }
}
