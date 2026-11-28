package thaumicenergistics.client.gui.part;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.lib.AspectRenderer;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PacketDistributor;

import appeng.api.stacks.GenericStack;
import thaumicenergistics.container.ActionType;
import thaumicenergistics.container.part.EssentiaTerminalMenu;
import thaumicenergistics.integration.appeng.AEEssentiaKey;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEEssentiaUpdate;
import thaumicenergistics.network.packets.PacketUIAction;

/** EN: Essentia terminal screen with aspect grid and local search. RU: Экран терминала эссенции с сеткой аспектов и поиском. */
@OnlyIn(Dist.CLIENT)
public final class EssentiaTerminalScreen extends AbstractContainerScreen<EssentiaTerminalMenu> {
    private EditBox searchBox;

    public EssentiaTerminalScreen(EssentiaTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        searchBox = new EditBox(minecraft.font, leftPos + 8, topPos + 6, 150, 12, Component.literal("Search"));
        searchBox.setHint(Component.literal("Search aspects..."));
        addRenderableWidget(searchBox);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderBackground(graphics);
        graphics.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft",
                "textures/gui/container/generic_54.png"), leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        menu.updateView(PacketMEEssentiaUpdate.getLastReceived(), searchBox.getValue());
        super.render(graphics, mouseX, mouseY, partialTick);
        drawAspectIcons(graphics);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private void drawAspectIcons(GuiGraphics graphics) {
        for (int i = 0; i < 18; i++) {
            ItemStack stack = menu.getSlot(i).getItem();
            Aspect aspect = ItemCrystalEssence.getAspect(stack);
            if (aspect != null) {
                AspectRenderer.drawAspectSmall(graphics, leftPos + 8 + (i % 9) * 18, topPos + 18 + (i / 9) * 18, aspect);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (searchBox.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0) {
            net.minecraft.world.inventory.Slot hovered = getSlotUnderMouse();
            if (hovered != null && hovered.index < 18) {
                Aspect aspect = ItemCrystalEssence.getAspect(hovered.getItem());
                if (aspect != null) {
                    PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                            new PacketUIAction(ActionType.FILL_ESSENTIA_ITEM,
                                    new GenericStack(AEEssentiaKey.of(aspect), 1), 1));
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return searchBox.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return searchBox.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers);
    }
}
