package thaumicenergistics.container.part;

// EN: Bus configurator with the old 63-aspect filter grid (9 columns, scrolled in pages of 3 rows),
// RU: Меню настройки шины с фильтром на 63 аспекта (9 колонок, прокрутка по 3 строки),
// EN: four upgrade slots and the whitelist/blacklist state.
// RU: четырьмя слотами апгрейдов и состоянием белого/чёрного списка.
// EN: Slot coordinates are final in 1.20.1, so scrolling rebuilds the slot list instead of moving slots.
// RU: Координаты слотов final в 1.20.1, поэтому прокрутка пересоздаёт список слотов.
// TODO(CONT-07D): capacity upgrades no longer gate individual filter rows; all 63 slots are always reachable.
// TODO(CONT-07D): апгрейды ёмкости больше не ограничивают строки фильтра — все 63 слота доступны всегда.
// TODO(CONT-07E): upgrades are written with setItemDirect, bypassing AE2's card validation.
// TODO(CONT-07E): апгрейды пишутся через setItemDirect в обход проверки карт AE2.

import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.upgrades.IUpgradeInventory;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import thaumicenergistics.item.ItemDummyAspect;
import thaumicenergistics.part.PartEssentiaBusBase;

public final class ContainerEssentiaBus extends AbstractContainerMenu {
    public static final int FILTER_SLOTS = 63;
    public static final int VISIBLE_ROWS = 3;

    private final SimpleContainer filters = new SimpleContainer(FILTER_SLOTS);
    private final SimpleContainer upgrades = new SimpleContainer(4);
    private final PartEssentiaBusBase part;
    private final Player player;
    private final Inventory playerInventory;

    public ContainerEssentiaBus(MenuType<?> type, int id, Inventory playerInventory,
            BlockPos pos, Direction side, PartEssentiaBusBase part) {
        super(type, id);
        this.part = part;
        this.player = playerInventory.player;
        this.playerInventory = playerInventory;
        layoutFilterGrid(0);
        loadFromPart();
        loadUpgrades();
    }

    /** EN: Recreates the slots so only three filter rows are visible at a time. RU: Пересоздаёт слоты так, чтобы одновременно были видны три строки фильтра. */
    public void layoutFilterGrid(int offsetRows) {
        int offset = Math.max(0, Math.min(offsetRows, FILTER_SLOTS / 9 - VISIBLE_ROWS));
        slots.clear();
        getItems().clear();
        for (int i = 0; i < FILTER_SLOTS; i++) {
            int row = i / 9 - offset;
            int x = row >= 0 && row < VISIBLE_ROWS ? 8 + (i % 9) * 18 : -1000;
            int y = row >= 0 && row < VISIBLE_ROWS ? 22 + row * 18 : -1000;
            addSlot(new Slot(filters, i, x, y));
        }
        for (int i = 0; i < 4; i++) {
            addSlot(new Slot(upgrades, i, 187, 8 + i * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 100 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 158));
        }
    }

    private void loadFromPart() {
        if (part == null) {
            return;
        }
        int index = 0;
        for (Aspect aspect : part.getFilter().getAspects().getAspects()) {
            if (index >= FILTER_SLOTS) {
                break;
            }
            filters.setItem(index++, ArcaneresearchApiHelper.makeCrystal(aspect));
        }
    }

    private void loadUpgrades() {
        if (part == null) {
            return;
        }
        IUpgradeInventory inventory = part.getUpgrades();
        for (int i = 0; i < upgrades.getContainerSize(); i++) {
            upgrades.setItem(i, i < inventory.size() ? inventory.getStackInSlot(i).copy() : ItemStack.EMPTY);
        }
    }

    private void storeUpgrades() {
        if (part == null || player.level().isClientSide) {
            return;
        }
        IUpgradeInventory inventory = part.getUpgrades();
        for (int i = 0; i < upgrades.getContainerSize(); i++) {
            if (i < inventory.size()) {
                inventory.setItemDirect(i, upgrades.getItem(i).copy());
            }
        }
    }

    private static Aspect aspectOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        Aspect aspect = ItemCrystalEssence.getAspect(stack);
        return aspect != null ? aspect : ItemDummyAspect.getAspect(stack);
    }

    @Override
    public void clicked(int slotIndex, int button, ClickType clickType, Player player) {
        // EN: Filter slots are ghosts: placing a crystal configures the aspect without consuming the held stack.
        // RU: Слоты фильтра — призраки: кристалл задаёт аспект, но не расходует предмет в руке.
        if (slotIndex >= 0 && slotIndex < FILTER_SLOTS) {
            if (!player.level().isClientSide) {
                ItemStack held = player.getInventory().getSelected();
                Aspect aspect = held.isEmpty() ? null : aspectOf(held);
                ItemStack ghost = aspect == null ? ItemStack.EMPTY : ArcaneresearchApiHelper.makeCrystal(aspect);
                filters.setItem(slotIndex, ghost);
                updateFilterFromSlots();
            }
            return;
        }
        super.clicked(slotIndex, button, clickType, player);
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == upgrades) {
            storeUpgrades();
        } else if (inventory == filters && !player.level().isClientSide) {
            updateFilterFromSlots();
        }
    }

    private void updateFilterFromSlots() {
        if (part == null || player.level().isClientSide) {
            return;
        }
        var filter = part.getFilter();
        filter.clear();
        for (int i = 0; i < FILTER_SLOTS; i++) {
            Aspect aspect = aspectOf(filters.getItem(i));
            if (aspect != null) {
                filter.getAspects().add(aspect, 1);
            }
        }
        if (part.getHost() != null) {
            part.getHost().markForSave();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (slot == null || !slot.hasItem()) return stack;
        ItemStack held = slot.getItem();
        stack = held.copy();
        int playerStart = FILTER_SLOTS + 4;
        if (index < playerStart) {
            if (!moveItemStackTo(held, playerStart, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(held, 0, playerStart, false)) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, held);
        return stack;
    }

    /** EN: Applies a filter received from PacketEssentiaFilter (kept for compatibility with the old packet). RU: Применяет фильтр из PacketEssentiaFilter (для совместимости со старым пакетом). */
    public void setFilter(AspectList aspects) {
        if (part == null) return;
        for (int i = 0; i < FILTER_SLOTS; i++) {
            filters.setItem(i, ItemStack.EMPTY);
        }
        int i = 0;
        for (Aspect aspect : aspects.getAspects()) {
            if (i >= FILTER_SLOTS) break;
            filters.setItem(i++, ArcaneresearchApiHelper.makeCrystal(aspect));
        }
        part.getFilter().clear();
        part.getFilter().getAspects().add(aspects);
        if (part.getHost() != null) {
            part.getHost().markForSave();
        }
    }

    public void setBlacklist(boolean blacklist) {
        if (part != null) {
            part.getFilter().setBlacklist(blacklist);
            if (part.getHost() != null) {
                part.getHost().markForSave();
            }
        }
    }

    public boolean isBlacklist() {
        return part != null && part.getFilter().isBlacklist();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /** EN: Resolves the bus part from the cable bus block entity. RU: Находит шину в block entity кабеля. */
    public static PartEssentiaBusBase findBus(BlockEntity host, Direction side) {
        if (host instanceof IPartHost partHost) {
            IPart part = partHost.getPart(side);
            if (part instanceof PartEssentiaBusBase bus) {
                return bus;
            }
        }
        return null;
    }
}
