package thaumicenergistics.client.gui.part;

// EN: Filter configurator screen for essentia buses.
// RU: Экран настройки фильтра шин эссенции.

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import thaumicenergistics.container.part.ContainerEssentiaBus;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketSettingChange;

@OnlyIn(Dist.CLIENT)
public final class GuiEssentiaBus extends AbstractContainerScreen<ContainerEssentiaBus> {
    public GuiEssentiaBus(ContainerEssentiaBus menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(
                Component.translatable("gui.thaumicenergistics.blacklist"), button -> {
                    boolean value = !menu.isBlacklist();
                    PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                            new PacketSettingChange("Blacklist", Boolean.toString(value)));
                }).bounds(leftPos + 100, topPos + 20, 70, 20).build());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // EN: TODO(GUI-10): draw the original AE2 bus GUI background and slot highlights.
        // RU: TODO(GUI-10): рисовать оригинальный фон GUI шин AE2 и подсветку слотов.
        renderBackground(graphics);
    }
}
