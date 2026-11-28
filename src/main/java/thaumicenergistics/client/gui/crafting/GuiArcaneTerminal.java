package thaumicenergistics.client.gui.crafting;

// EN: Arcane terminal screen: arcane matrix, crystal ghosts, vis HUD, search, sort buttons and a scrolling ME item grid.
// RU: Экран арканого терминала: матрица, призраки кристаллов, HUD vis, поиск, кнопки сортировки и сетка предметов ME.
// EN: Rebuilt on AbstractContainerScreen/GuiGraphics from the old GL11-based GuiArcaneTerminal.
// RU: Переписан на AbstractContainerScreen/GuiGraphics вместо старого GuiArcaneTerminal на GL11.
// EN: GUI size, tiled rows and slot positions now match RV6 (197 x (190 + 18*rows), slots from y+18).
// RU: Размер GUI, повторяющиеся строки и позиции слотов теперь совпадают с RV6 (197 x (190 + 18*rows), слоты с y+18).
// TODO(GUI-09C): crafting status tab is a placeholder until an AE2 crafting-status menu is registered for this part.
// RU: вкладка статуса крафта — заглушка, пока для этой части не зарегистрировано меню статуса AE2.

import java.util.ArrayList;
import java.util.List;

import appeng.api.config.ActionItems;
import appeng.api.config.Settings;
import appeng.api.config.SortOrder;
import appeng.api.config.TerminalStyle;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import appeng.client.gui.widgets.ActionButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.client.gui.widgets.TabButton;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.lib.AspectRenderer;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.client.gui.GuiBase;
import thaumicenergistics.client.gui.helpers.GuiScrollBar;
import thaumicenergistics.client.gui.helpers.GuiSettings;
import thaumicenergistics.client.gui.helpers.MERepo;
import thaumicenergistics.container.ActionType;
import thaumicenergistics.container.crafting.ContainerArcaneTerminal;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEItemUpdate;
import thaumicenergistics.network.packets.PacketUIAction;
import thaumicenergistics.network.packets.PacketVisUpdate;

@OnlyIn(Dist.CLIENT)
public final class GuiArcaneTerminal extends GuiBase<ContainerArcaneTerminal> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            ThaumicEnergistics.MOD_ID, "textures/gui/arcane_crafting.png");
    private static final ResourceLocation AE2_STATES = ResourceLocation.fromNamespaceAndPath(
            "ae2", "textures/guis/states.png");

    private final MERepo repo = new MERepo();
    private final List<SettingToggleButton<?>> settingButtons = new ArrayList<>();
    private final GenericStack[] viewStacks = new GenericStack[ContainerArcaneTerminal.ME_SLOTS];
    private EditBox searchBox;
    private GuiScrollBar scrollBar;
    private int rows = 3;

    public GuiArcaneTerminal(ContainerArcaneTerminal menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 197;
    }

    @Override
    protected void init() {
        super.init();
        int maxRows = Math.max(1, (height - 190) / 18);
        rows = GuiSettings.get().getTerminalStyle() == TerminalStyle.TALL
                ? maxRows : Math.min(maxRows, 6);
        imageHeight = 190 + 18 * rows;
        menu.layoutGrid(rows);
        scrollBar = new GuiScrollBar(175, 18, 18 * rows - 2);
        repo.setScrollBar(scrollBar);

        searchBox = new EditBox(minecraft.font, leftPos + 98, topPos + 6, 86, 12,
                Component.translatable("gui.thaumicenergistics.search"));
        searchBox.setHint(Component.translatable("gui.thaumicenergistics.search_hint"));
        searchBox.setMaxLength(32);
        addRenderableWidget(searchBox);

        settingButtons.clear();
        settingButtons.add(settingButton(Settings.SORT_BY));
        settingButtons.add(settingButton(Settings.SORT_DIRECTION));
        settingButtons.add(settingButton(Settings.VIEW_MODE));
        settingButtons.add(settingButton(Settings.TERMINAL_STYLE));
        for (SettingToggleButton<?> button : settingButtons) {
            addRenderableWidget(button);
        }
        repositionSettingsButtons();

        ActionButton clearButton = new ActionButton(ActionItems.CLOSE,
                () -> PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                        new PacketUIAction(ActionType.CLEAR_GRID, null, 0)));
        clearButton.setPosition(leftPos + 87, topPos + imageHeight - 156);
        clearButton.setHalfSize(true);
        addRenderableWidget(clearButton);

        TabButton craftingStatus = new TabButton(Icon.CRAFT_HAMMER,
                Component.translatable("gui.thaumicenergistics.crafting_status"), button -> {
                    // TODO(GUI-09C): open the AE2 crafting-status menu once a matching MenuType exists.
                    // RU: открыть меню статуса крафта AE2, когда появится подходящий MenuType.
                });
        craftingStatus.setPosition(leftPos + 170, topPos - 4);
        addRenderableWidget(craftingStatus);

        repo.setSearchString(searchBox.getValue());
        repo.updateScroll(rows);
    }

    private <T extends Enum<T>> SettingToggleButton<T> settingButton(appeng.api.config.Setting<T> setting) {
        return new SettingToggleButton<>(setting, GuiSettings.get().getSetting(setting),
                (button, backwards) -> onSettingChanged(button, setting, backwards));
    }

    @SuppressWarnings("unchecked")
    private <T extends Enum<T>> void onSettingChanged(SettingToggleButton<?> button,
            appeng.api.config.Setting<T> setting, boolean backwards) {
        T next = GuiSettings.get().cycle(setting, backwards,
                value -> !(setting == Settings.SORT_BY && value == SortOrder.MOD));
        ((SettingToggleButton<T>) button).set(next);
        applySettings();
        if (setting == Settings.TERMINAL_STYLE) {
            clearWidgets();
            init(minecraft, width, height);
        }
    }

    private void repositionSettingsButtons() {
        int index = 0;
        for (SettingToggleButton<?> button : settingButtons) {
            button.setPosition(leftPos - 18, topPos + 8 + index * 20);
            index++;
        }
    }

    private void applySettings() {
        repo.setSortOrder(GuiSettings.get().getSetting(Settings.SORT_BY));
        repo.setSortDir(GuiSettings.get().getSetting(Settings.SORT_DIRECTION));
        repo.setViewMode(GuiSettings.get().getSetting(Settings.VIEW_MODE));
        repo.updateScroll(rows);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderBackground(graphics);
        // EN: RV6 draws the header, one tiled row per visible ME row, then the crafting/inventory panel.
        // RU: RV6 рисует шапку, по одной повторяющейся строке на строку ME, затем панель крафта/инвентаря.
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, 18);
        for (int row = 0; row < rows; row++) {
            graphics.blit(BACKGROUND, leftPos, topPos + 18 + row * 18, 0, 18, imageWidth, 18);
        }
        graphics.blit(BACKGROUND, leftPos, topPos + 16 + rows * 18, 0, 70, imageWidth, 176);
        scrollBar.draw(graphics, leftPos, topPos);
        drawTitle(graphics, Component.translatable("gui.thaumicenergistics.arcane_terminal"), leftPos + 8, topPos + 6);
        drawTitle(graphics, Component.translatable("container.inventory"), leftPos + 8,
                topPos + 100 + rows * 18);

        // EN: Ghost slot backgrounds for the six primal crystal slots of the arcane matrix.
        // RU: Фон призрачных слотов для шести примордиальных кристаллов арканой матрицы.
        for (int i = 0; i < 6; i++) {
            Slot slot = menu.getSlot(9 + i);
            drawSlotBackground(graphics, leftPos + slot.x, topPos + slot.y);
        }
        // EN: Upgrade slot uses AE2 states.png sprite 13*16+15, exactly like RV6 SlotUpgrade.
        // RU: Слот апгрейда использует спрайт 13*16+15 из states.png AE2, как RV6 SlotUpgrade.
        Slot upgrade = menu.getSlot(menu.getUpgradeSlotIndex());
        drawStateIcon(graphics, AE2_STATES, leftPos + upgrade.x, topPos + upgrade.y, 13 * 16 + 15, 0.4f);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        repo.setSearchString(searchBox.getValue());
        repo.setStacks(PacketMEItemUpdate.getLastReceived());
        applySettings();
        for (int i = 0; i < rows * 9; i++) {
            viewStacks[i] = repo.getReferenceStack(i);
        }
        super.render(graphics, mouseX, mouseY, partialTick);

        drawVisHud(graphics);
        for (int i = 0; i < 6; i++) {
            ItemStack crystal = menu.getCrystals().getItem(i);
            Aspect aspect = ItemCrystalEssence.getAspect(crystal);
            if (aspect != null) {
                Slot slot = menu.getSlot(9 + i);
                drawAspect(graphics, leftPos + slot.x, topPos + slot.y, aspect, crystal.getCount(), mouseX, mouseY);
            }
        }
        for (int i = 0; i < rows * 9; i++) {
            GenericStack stack = viewStacks[i];
            if (stack != null && stack.what() instanceof AEItemKey key) {
                Slot slot = menu.getSlot(ContainerArcaneTerminal.ME_START + i);
                int x = leftPos + slot.x;
                int y = topPos + slot.y;
                ItemStack shown = key.toStack((int) Math.min(64, Math.max(1, stack.amount())));
                graphics.renderItem(shown, x, y);
                graphics.renderItemDecorations(font, shown, x, y);
            }
        }
        renderAspectTooltip(graphics, mouseX, mouseY);
    }

    private void drawVisHud(GuiGraphics graphics) {
        float vis = PacketVisUpdate.getLastVis();
        float required = PacketVisUpdate.getLastRequired();
        float discount = PacketVisUpdate.getLastDiscount();
        int y = topPos + 36;
        if (vis > 0f) {
            drawTitle(graphics, Component.translatable("gui.thaumicenergistics.vis_available", format(vis)),
                    leftPos + 116, y);
            y += 12;
        }
        if (required > 0f) {
            Component label = Component.translatable("gui.thaumicenergistics.vis_required", format(required));
            graphics.drawString(font, label, leftPos + 116, y, required > vis ? 0xFF5555 : 0x4210752, false);
            y += 12;
        }
        if (discount > 0f) {
            drawTitle(graphics, Component.translatable("gui.thaumicenergistics.vis_discount",
                    String.valueOf((int) (discount * 100))), leftPos + 116, y);
        }
    }

    private static String format(float value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Slot hovered = getSlotUnderMouse();
        // EN: Crystal ghosts show the aspect tooltip from AspectRenderer, not the crystal item tooltip.
        // RU: Призраки кристаллов показывают подсказку аспекта из AspectRenderer, а не подсказку предмета.
        if (hovered != null && hovered.getSlotIndex() >= 9 && hovered.getSlotIndex() < 15) {
            ItemStack crystal = menu.getCrystals().getItem(hovered.getSlotIndex() - 9);
            Aspect aspect = ItemCrystalEssence.getAspect(crystal);
            if (aspect != null) {
                graphics.renderComponentTooltip(font,
                        AspectRenderer.getAspectTooltip(aspect, crystal.getCount()), mouseX, mouseY);
            }
            return;
        }
        if (hovered != null && hovered.getSlotIndex() >= ContainerArcaneTerminal.ME_START
                && hovered.getSlotIndex() < ContainerArcaneTerminal.ME_START + rows * 9) {
            GenericStack stack = viewStacks[hovered.getSlotIndex() - ContainerArcaneTerminal.ME_START];
            if (stack != null && stack.what() instanceof AEItemKey key) {
                ItemStack shown = key.toStack(1);
                List<Component> lines = Screen.getTooltipFromItem(Minecraft.getInstance(), shown);
                graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            }
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (scrollBar.isMouseOver((int) mouseX, (int) mouseY, leftPos, topPos)) {
            scrollBar.startDrag((int) mouseY - topPos);
            return true;
        }
        Slot hovered = getSlotUnderMouse();
        if (hovered != null && hovered.getSlotIndex() >= ContainerArcaneTerminal.ME_START
                && hovered.getSlotIndex() < ContainerArcaneTerminal.ME_START + rows * 9) {
            GenericStack stack = viewStacks[hovered.getSlotIndex() - ContainerArcaneTerminal.ME_START];
            // EN: RV6 handled ME clicks even when the slot currently displayed no entry.
            // RU: В RV6 слоты ME обрабатывались и когда в них не было записи.
            ItemStack carried = menu.getCarried();
            if (stack == null && carried.isEmpty()) {
                return true;
            }
            if (stack == null) {
                AEItemKey heldKey = AEItemKey.of(carried);
                if (heldKey != null) {
                    stack = new GenericStack(heldKey, carried.getCount());
                }
            }
            ActionType action;
            if (button == 2) {
                action = ActionType.AUTO_CRAFT;
            } else if (button == 0 && hasShiftDown()) {
                action = ActionType.SHIFT_FROM_ME;
            } else if (button == 1 && carried.isEmpty()) {
                action = ActionType.SPLIT_FROM_ME;
            } else if (carried.isEmpty()) {
                action = ActionType.PICKUP_FROM_ME;
            } else {
                action = ActionType.SETDOWN_TO_ME;
            }
            long amount = (button == 1 && !carried.isEmpty()) ? 1 : 0;
            PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                    new PacketUIAction(action, stack, amount));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && scrollBar.isDragging()) {
            scrollBar.drag((int) mouseY - topPos);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        scrollBar.endDrag();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        Slot hovered = getSlotUnderMouse();
        if (hasShiftDown() && hovered != null && hovered.getSlotIndex() >= ContainerArcaneTerminal.ME_START
                && hovered.getSlotIndex() < ContainerArcaneTerminal.ME_START + rows * 9) {
            GenericStack stack = viewStacks[hovered.getSlotIndex() - ContainerArcaneTerminal.ME_START];
            if (stack != null) {
                // EN: Wheel down inserts one held item, wheel up extracts one from ME.
                // RU: Колесо вниз кладёт один предмет, вверх — берёт один из ME.
                PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                        new PacketUIAction(ActionType.SCROLL_ME, stack, delta > 0 ? -1 : 1));
            }
            return true;
        }
        if (scrollBar.wheelDelta(delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        super.resize(minecraft, width, height);
        repositionSettingsButtons();
    }
}
