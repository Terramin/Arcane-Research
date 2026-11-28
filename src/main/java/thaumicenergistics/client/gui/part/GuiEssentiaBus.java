package thaumicenergistics.client.gui.part;

// EN: Bus configurator with the 63-aspect scrolling filter grid, upgrade panel and whitelist/blacklist toggle.
// RU: Экран настройки шины с прокручиваемым фильтром на 63 аспекта, панелью апгрейдов и переключателем списка.
// EN: Mirrors the old GuiSharedEssentiaBus layout but uses GuiGraphics widgets instead of 1.12 GuiButton.
// RU: Повторяет компоновку старого GuiSharedEssentiaBus, но использует виджеты GuiGraphics вместо GuiButton из 1.12.
// TODO(GUI-10): slot borders are flat fills instead of the old AE2 bus.png sprite coordinates.
// TODO(GUI-10): рамки слотов — плоские заливки вместо координат спрайта bus.png из старого AE2.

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
import thaumicenergistics.client.gui.helpers.GuiScrollBar;
import thaumicenergistics.container.part.ContainerEssentiaBus;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketSettingChange;

@OnlyIn(Dist.CLIENT)
public final class GuiEssentiaBus extends GuiBase<ContainerEssentiaBus> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            "ae2", "textures/guis/storagebus.png");

    private GuiScrollBar scrollBar;
    private Button blacklistButton;
    private boolean blacklist;

    public GuiEssentiaBus(ContainerEssentiaBus menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 211;
        this.imageHeight = 196;
        this.blacklist = menu.isBlacklist();
    }

    @Override
    protected void init() {
        super.init();
        scrollBar = new GuiScrollBar(175, 22, 54);
        scrollBar.setRange(0, ContainerEssentiaBus.FILTER_SLOTS / 9 - ContainerEssentiaBus.VISIBLE_ROWS, 1);
        blacklistButton = Button.builder(blacklistLabel(), button -> {
            blacklist = !blacklist;
            button.setMessage(blacklistLabel());
            PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                    new PacketSettingChange("Blacklist", Boolean.toString(blacklist)));
        }).bounds(leftPos + 8, topPos + 78, 78, 18).build();
        addRenderableWidget(blacklistButton);
    }

    private Component blacklistLabel() {
        return Component.translatable(blacklist
                ? "gui.thaumicenergistics.blacklist" : "gui.thaumicenergistics.whitelist");
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderBackground(graphics);
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, 176, 184);
        graphics.blit(BACKGROUND, leftPos + 179, topPos, 179, 0, 32, 86);
        scrollBar.draw(graphics, leftPos, topPos);
        drawTitle(graphics, Component.translatable("container.thaumicenergistics.essentia_bus"), leftPos + 8, topPos + 6);
        drawTitle(graphics, Component.translatable("container.inventory"), leftPos + 8, topPos + 92);
        for (int i = 0; i < ContainerEssentiaBus.FILTER_SLOTS; i++) {
            Slot slot = menu.getSlot(i);
            if (slot.x >= 0) {
                drawSlotBackground(graphics, leftPos + slot.x, topPos + slot.y);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        menu.layoutFilterGrid(scrollBar.getCurrentPosition());
        super.render(graphics, mouseX, mouseY, partialTick);
        for (int i = 0; i < ContainerEssentiaBus.FILTER_SLOTS; i++) {
            Slot slot = menu.getSlot(i);
            if (slot.x < 0) {
                continue;
            }
            ItemStack crystal = menu.getSlot(i).getItem();
            Aspect aspect = ItemCrystalEssence.getAspect(crystal);
            if (aspect != null) {
                drawAspect(graphics, leftPos + slot.x, topPos + slot.y, aspect, 0, mouseX, mouseY);
            }
        }
        renderAspectTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Slot hovered = getSlotUnderMouse();
        if (hovered != null && hovered.getSlotIndex() < ContainerEssentiaBus.FILTER_SLOTS) {
            Aspect aspect = ItemCrystalEssence.getAspect(hovered.getItem());
            if (aspect != null) {
                graphics.renderComponentTooltip(font, AspectRenderer.getAspectTooltip(aspect, 0), mouseX, mouseY);
            }
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (scrollBar.isMouseOver((int) mouseX, (int) mouseY, leftPos, topPos)) {
            scrollBar.click((int) mouseY - topPos);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && scrollBar.isMouseOver((int) mouseX, (int) mouseY, leftPos, topPos)) {
            scrollBar.click((int) mouseY - topPos);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (scrollBar.wheelDelta(delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }
}
