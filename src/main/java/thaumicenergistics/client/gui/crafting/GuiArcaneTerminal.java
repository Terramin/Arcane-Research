package thaumicenergistics.client.gui.crafting;

// EN: Arcane terminal screen (stub layout). The old GUI had vis HUD, ME grid, search and sort buttons.
// RU: Экран арканого терминала (заглушка). Старый GUI имел HUD vis, сетку ME, поиск и сортировку.

import arcaneresearch.api.aura.AuraHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import thaumicenergistics.container.crafting.ContainerArcaneTerminal;
import thaumicenergistics.network.packets.PacketMEItemUpdate;
import thaumicenergistics.network.packets.PacketVisUpdate;

@OnlyIn(Dist.CLIENT)
public final class GuiArcaneTerminal extends AbstractContainerScreen<ContainerArcaneTerminal> {
    public GuiArcaneTerminal(ContainerArcaneTerminal menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 182;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderBackground(graphics);
        graphics.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                thaumicenergistics.ThaumicEnergistics.MOD_ID, "textures/gui/arcane_crafting.png"),
                leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        menu.updateItemView(PacketMEItemUpdate.getLastReceived());
        super.render(graphics, mouseX, mouseY, partialTick);
        if (minecraft.level != null) {
            float vis = AuraHelper.getVis(minecraft.level, menu.getPos());
            graphics.drawString(minecraft.font,
                    String.format("VIS %.1f / %.1f (-%.1f)", vis,
                            PacketVisUpdate.getLastRequired(), PacketVisUpdate.getLastDiscount()),
                    leftPos + 8, topPos + 8, 0xFFFFFF);
        }
        renderTooltip(graphics, mouseX, mouseY);
    }
}
