package thaumicenergistics.client.gui.part;

// EN: Essentia terminal screen with sort/direction/style buttons, scrolling ME grid and aspect tooltips.
// RU: Экран терминала эссенции с кнопками сортировки/направления/стиля, прокручиваемой сеткой ME и подсказками аспектов.
// EN: The old GUI used AE2 GuiImgButton widgets; here we use 1.20.1 SettingToggleButton from the same API.
// RU: Старый GUI использовал GuiImgButton из AE2; здесь используется SettingToggleButton из того же API для 1.20.1.
// EN: RV6 click behaviour: any click on a populated ME slot fills a container; an empty slot empties it.
// RU: Поведение RV6: любой клик по заполненному слоту ME наполняет контейнер, пустой слот — опустошает.
// TODO(GUI-13D): right-click cycling of setting buttons is limited to AEBaseScreen in AE2, so left-click only here.
// RU: циклический перебор ПКМ в AE2 доступен только из AEBaseScreen, поэтому здесь работает только ЛКМ.

import java.util.ArrayList;
import java.util.List;

import appeng.api.config.Settings;
import appeng.api.config.SortOrder;
import appeng.api.config.TerminalStyle;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.widgets.SettingToggleButton;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.client.gui.GuiBase;
import thaumicenergistics.client.gui.helpers.GuiScrollBar;
import thaumicenergistics.client.gui.helpers.GuiSettings;
import thaumicenergistics.client.gui.helpers.MERepo;
import thaumicenergistics.container.ActionType;
import thaumicenergistics.container.part.EssentiaTerminalMenu;
import thaumicenergistics.integration.appeng.AEEssentiaKey;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEEssentiaUpdate;
import thaumicenergistics.network.packets.PacketUIAction;

@OnlyIn(Dist.CLIENT)
public final class EssentiaTerminalScreen extends GuiBase<EssentiaTerminalMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            "ae2", "textures/guis/terminal.png");

    private final MERepo repo = new MERepo();
    private final List<SettingToggleButton<?>> settingButtons = new ArrayList<>();
    private final GenericStack[] viewStacks = new GenericStack[EssentiaTerminalMenu.ME_SLOTS];
    private GuiScrollBar scrollBar;
    private int rows = 3;

    public EssentiaTerminalScreen(EssentiaTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 197;
    }

    @Override
    protected void init() {
        super.init();
        rows = GuiSettings.rowsFor(GuiSettings.get().getTerminalStyle(), height);
        imageHeight = 114 + 18 * rows;
        menu.layoutGrid(rows);
        scrollBar = new GuiScrollBar(175, 18, 18 * rows - 2);
        repo.setScrollBar(scrollBar);

        settingButtons.clear();
        settingButtons.add(settingButton(Settings.SORT_BY));
        settingButtons.add(settingButton(Settings.SORT_DIRECTION));
        settingButtons.add(settingButton(Settings.TERMINAL_STYLE));
        for (SettingToggleButton<?> button : settingButtons) {
            addRenderableWidget(button);
        }
        repositionSettingsButtons();
        repo.setSearchString("");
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
        drawTerminalBackground(graphics, BACKGROUND, rows, 70, 176);
        scrollBar.draw(graphics, leftPos, topPos);
        drawTitle(graphics, Component.translatable("gui.thaumicenergistics.essentia_terminal"), leftPos + 8, topPos + 6);
        drawTitle(graphics, Component.translatable("container.inventory"), leftPos + 8,
                topPos + 18 + rows * 18 + 10);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        refreshStyle();
        repo.setSearchString("");
        repo.setStacks(toGenericList(PacketMEEssentiaUpdate.getLastReceived()));
        applySettings();
        for (int i = 0; i < rows * 9; i++) {
            viewStacks[i] = repo.getReferenceStack(i);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        // EN: Aspect icons are drawn after slots so they are never hidden by slot backgrounds.
        // RU: Иконки аспектов рисуются после слотов, чтобы их не перекрывал фон слотов.
        for (int i = 0; i < rows * 9; i++) {
            GenericStack stack = viewStacks[i];
            if (stack != null && stack.what() instanceof AEEssentiaKey key) {
                Slot slot = menu.getSlot(i);
                drawAspect(graphics, leftPos + slot.x, topPos + slot.y, key.getAspect(),
                        (int) Math.min(Integer.MAX_VALUE, stack.amount()), mouseX, mouseY);
            }
        }
        renderAspectTooltip(graphics, mouseX, mouseY);
    }

    private static List<GenericStack> toGenericList(appeng.api.stacks.KeyCounter counter) {
        List<GenericStack> stacks = new ArrayList<>();
        for (Object2LongMap.Entry<AEKey> entry : counter) {
            if (entry.getKey() instanceof AEEssentiaKey) {
                stacks.add(new GenericStack(entry.getKey(), entry.getLongValue()));
            }
        }
        return stacks;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (scrollBar.isMouseOver((int) mouseX, (int) mouseY, leftPos, topPos)) {
            scrollBar.startDrag((int) mouseY - topPos);
            return true;
        }
        Slot hovered = getSlotUnderMouse();
        if (hovered != null && hovered.getSlotIndex() >= 0 && hovered.getSlotIndex() < rows * 9) {
            GenericStack stack = viewStacks[hovered.getSlotIndex()];
            // EN: Populated slot fills the held container; an empty slot empties it, regardless of button.
            // RU: Заполненный слот наполняет контейнер в руке, пустой — опустошает, независимо от кнопки.
            ActionType action = stack != null ? ActionType.FILL_ESSENTIA_ITEM : ActionType.EMPTY_ESSENTIA_ITEM;
            PacketHandler.CHANNEL.send(PacketDistributor.SERVER.noArg(),
                    new PacketUIAction(action, stack, 0));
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
        if (scrollBar.wheelDelta(delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void resize(net.minecraft.client.Minecraft minecraft, int width, int height) {
        super.resize(minecraft, width, height);
        repositionSettingsButtons();
    }

    /** EN: Keeps terminal style in sync when the window is resized. RU: Поддерживает стиль терминала при изменении размера окна. */
    private void refreshStyle() {
        TerminalStyle style = GuiSettings.get().getTerminalStyle();
        int newRows = GuiSettings.rowsFor(style, height);
        if (newRows != rows) {
            clearWidgets();
            init(minecraft, width, height);
        }
    }
}
