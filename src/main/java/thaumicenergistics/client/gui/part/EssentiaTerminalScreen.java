package thaumicenergistics.client.gui.part;

// EN: Client screen for the essentia terminal (stub layout).
// RU: Клиентский экран терминала эссенции (заглушка интерфейса).
// EN: TODO(GUI-13): rebuild the RV6 terminal GUI on GuiGraphics: ME grid, aspect icons via AspectRenderer, scrollbar.
// RU: TODO(GUI-13): пересобрать GUI терминала RV6 на GuiGraphics: сетка ME, иконки аспектов, скроллбар.
// EN: TODO(GUI-13B): use AE2's ScreenStyle assets instead of hardcoded vanilla container background.
// RU: TODO(GUI-13B): использовать ScreenStyle из AE2 вместо жёстко заданного ванильного фона.

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import thaumicenergistics.container.part.EssentiaTerminalMenu;
import thaumicenergistics.network.packets.PacketMEEssentiaUpdate;

@OnlyIn(Dist.CLIENT)
public final class EssentiaTerminalScreen extends AbstractContainerScreen<EssentiaTerminalMenu> {
    public EssentiaTerminalScreen(EssentiaTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // EN: TODO(GUI-13C): draw AE2-like terminal background and aspect grid here.
        // RU: TODO(GUI-13C): рисовать фон терминала в стиле AE2 и сетку аспектов.
        renderBackground(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // EN: Refresh the virtual ME slots from the last server update.
        // RU: Обновить виртуальные слоты ME из последнего обновления сервера.
        menu.updateView(PacketMEEssentiaUpdate.getLastReceived());
        super.render(graphics, mouseX, mouseY, partialTick);
        // EN: TODO(GUI-13D): render aspect tooltips via arcaneresearch.client.lib.AspectRenderer.
        // RU: TODO(GUI-13D): рисовать тултипы аспектов через AspectRenderer из ArcaneResearch.
        renderTooltip(graphics, mouseX, mouseY);
    }
}
