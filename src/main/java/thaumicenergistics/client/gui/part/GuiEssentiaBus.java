package thaumicenergistics.client.gui.part;

// EN: Filter configurator screen for essentia buses.
// RU: Экран настройки фильтра шин эссенции.
// EN: TODO(CONT-07B): add the blacklist toggle button and upgrade slots rendering.
// RU: TODO(CONT-07B): добавить кнопку чёрного списка и отрисовку слотов апгрейдов.

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import thaumicenergistics.container.part.ContainerEssentiaBus;

@OnlyIn(Dist.CLIENT)
public final class GuiEssentiaBus extends AbstractContainerScreen<ContainerEssentiaBus> {
    public GuiEssentiaBus(ContainerEssentiaBus menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // EN: TODO(GUI-10): draw the original AE2 bus GUI background and slot highlights.
        // RU: TODO(GUI-10): рисовать оригинальный фон GUI шин AE2 и подсветку слотов.
        renderBackground(graphics);
    }
}
