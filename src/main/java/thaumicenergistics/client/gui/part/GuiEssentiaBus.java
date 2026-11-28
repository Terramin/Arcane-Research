package thaumicenergistics.client.gui.part;

// EN: Bus configurator with the RV6 aspect filter grid, upgrade panel and whitelist/blacklist toggle.
// RU: Экран настройки шины с фильтром аспектов из RV6, панелью апгрейдов и переключателем списка.
// EN: Import/export buses use a 3x3 grid at (62,22); the storage bus uses 7x9 at (8,29).
// RU: Шины импорта/экспорта используют сетку 3x3 в (62,22); шина хранения — 7x9 в (8,29).
// EN: Slot borders are drawn from the old AE2 bus.png sprite coordinates.
// RU: Рамки слотов рисуются по старым координатам спрайта bus.png из AE2.
// TODO(GUI-10B): blacklist toggle is an extra modern control with no RV6 counterpart.
// RU: переключатель whitelist/blacklist — дополнительный современный элемент, отсутствовавший в RV6.

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.lib.AspectRenderer;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.client.gui.GuiBase;
import thaumicenergistics.container.part.ContainerEssentiaBus;
import thaumicenergistics.item.ItemDummyAspect;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketSettingChange;

@OnlyIn(Dist.CLIENT)
public final class GuiEssentiaBus extends GuiBase<ContainerEssentiaBus> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            "ae2", "textures/guis/storagebus.png");
    private static final ResourceLocation AE2_STATES = ResourceLocation.fromNamespaceAndPath(
            "ae2", "textures/guis/states.png");

    private final boolean storageBus;
    private final int slotSrcX;
    private final int slotSrcY;
    private Button blacklistButton;
    private boolean blacklist;

    public GuiEssentiaBus(ContainerEssentiaBus menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.storageBus = menu.isStorageBus();
        this.imageWidth = 211;
        this.imageHeight = storageBus ? 251 : 184;
        this.slotSrcX = storageBus ? 7 : 79;
        this.slotSrcY = storageBus ? 28 : 39;
        this.blacklist = menu.isBlacklist();
    }

    @Override
    protected void init() {
        super.init();
        int buttonY = storageBus ? 145 : 78;
        blacklistButton = Button.builder(blacklistLabel(), button -> {
            blacklist = !blacklist;
            button.setMessage(blacklistLabel());
            PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                    new PacketSettingChange("Blacklist", Boolean.toString(blacklist)));
        }).bounds(leftPos + 8, topPos + buttonY, 78, 18).build();
        addRenderableWidget(blacklistButton);
    }

    private Component blacklistLabel() {
        return Component.translatable(blacklist
                ? "gui.thaumicenergistics.blacklist" : "gui.thaumicenergistics.whitelist");
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderBackground(graphics);
        int mainHeight = storageBus ? 251 : 184;
        int upgradeHeight = storageBus ? 104 : 86;
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, 176, mainHeight);
        graphics.blit(BACKGROUND, leftPos + 179, topPos, 179, 0, 32, upgradeHeight);
        drawTitle(graphics, Component.translatable("container.thaumicenergistics.essentia_bus"), leftPos + 8, topPos + 6);
        drawTitle(graphics, Component.translatable("container.inventory"), leftPos + 8,
                topPos + (storageBus ? 157 : 90));

        for (int i = 0; i < menu.getFilterCount(); i++) {
            Slot slot = menu.getSlot(i);
            drawSlotBackground(graphics, BACKGROUND, leftPos + slot.x, topPos + slot.y,
                    slotSrcX, slotSrcY, menu.isFilterSlotEnabled(i));
        }
        for (int i = 0; i < (storageBus ? 5 : 4); i++) {
            Slot slot = menu.getSlot(menu.getFilterCount() + i);
            drawStateIcon(graphics, AE2_STATES, leftPos + slot.x, topPos + slot.y, 13 * 16 + 15, 0.4f);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // EN: Re-evaluate capacity gating after upgrade changes instead of rebuilding slots every frame.
        // RU: Пересчитываем лимит ёмкости после смены апгрейдов, а не пересоздаём слоты каждый кадр.
        menu.recalculateSlots();
        super.render(graphics, mouseX, mouseY, partialTick);
        for (int i = 0; i < menu.getFilterCount(); i++) {
            Slot slot = menu.getSlot(i);
            Aspect aspect = aspectOf(slot.getItem());
            if (aspect != null) {
                drawAspect(graphics, leftPos + slot.x, topPos + slot.y, aspect, 0, mouseX, mouseY);
            }
        }
        renderAspectTooltip(graphics, mouseX, mouseY);
    }

    private static Aspect aspectOf(ItemStack stack) {
        Aspect aspect = ItemCrystalEssence.getAspect(stack);
        return aspect != null ? aspect : ItemDummyAspect.getAspect(stack);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Slot hovered = getSlotUnderMouse();
        if (hovered != null && hovered.getSlotIndex() < menu.getFilterCount()) {
            Aspect aspect = aspectOf(hovered.getItem());
            if (aspect != null) {
                graphics.renderComponentTooltip(font, AspectRenderer.getAspectTooltip(aspect, 0), mouseX, mouseY);
            } else if (!menu.isFilterSlotEnabled(hovered.getSlotIndex())) {
                graphics.renderTooltip(font,
                        Component.translatable("gui.thaumicenergistics.slot_capacity_locked"), mouseX, mouseY);
            }
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }
}
