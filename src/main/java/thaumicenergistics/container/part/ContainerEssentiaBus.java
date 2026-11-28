package thaumicenergistics.container.part;

// EN: Bus configurator with the old RV6 filter grid: 9 ghost slots for import/export buses,
// RU: Меню настройки шины с фильтром из RV6: 9 призрачных слотов для шин импорта/экспорта,
// EN: and 63 ghost slots for the storage bus, plus AE2 upgrade slots and whitelist/blacklist state.
// RU: и 63 призрачных слота для шины хранения, плюс слоты апгрейдов AE2 и режим белого/чёрного списка.
// EN: Ghost slots never consume the held stack: a click only writes the aspect into the part filter.
// RU: Призрачные слоты не расходуют предмет в руке: клик лишь записывает аспект в фильтр части.
// EN: Upgrade slots write through AE2's IUpgradeInventory, so card validation is preserved.
// RU: Слоты апгрейдов пишут через IUpgradeInventory AE2, поэтому проверка карт сохраняется.
// TODO(CONT-07F): capacity-gated ghost slots need a dedicated sync packet for immediate client feedback.
// RU: призрачные слоты с лимитом ёмкости требуют отдельного пакета для мгновенной синхронизации клиенту.

import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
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
import thaumicenergistics.part.PartEssentiaStorageBus;

public final class ContainerEssentiaBus extends AbstractContainerMenu {
    public static final int STORAGE_FILTER_SLOTS = 63;
    public static final int BUS_FILTER_SLOTS = 9;

    private final boolean storageBus;
    private final int filterCount;
    private final int filterColumns = 9;
    private final int filterRows;
    private final int filterX;
    private final int filterY;
    private final int playerY;
    private final int upgradeCount;
    private final SimpleContainer filters;
    private final Container upgradeContainer;
    private final PartEssentiaBusBase part;
    private final Player player;
    private final Inventory playerInventory;

    public ContainerEssentiaBus(MenuType<?> type, int id, Inventory playerInventory,
            BlockPos pos, Direction side, PartEssentiaBusBase part) {
        super(type, id);
        this.part = part;
        this.player = playerInventory.player;
        this.playerInventory = playerInventory;
        this.storageBus = part instanceof PartEssentiaStorageBus;
        this.filterCount = storageBus ? STORAGE_FILTER_SLOTS : BUS_FILTER_SLOTS;
        this.filterRows = storageBus ? 7 : 3;
        this.filterX = storageBus ? 8 : 62;
        this.filterY = storageBus ? 29 : 22;
        this.playerY = storageBus ? 167 : 100;
        this.upgradeCount = storageBus ? 5 : 4;
        this.filters = new SimpleContainer(filterCount);
        this.upgradeContainer = part == null ? new SimpleContainer(upgradeCount)
                : part.getUpgrades().toContainer();
        layoutFilterGrid(0);
        loadFromPart();
    }

    /** EN: Rebuilds the filter slots; RV6 showed all rows at once (no scrolling). RU: Пересоздаёт слоты фильтра; в RV6 все строки были видны одновременно (без прокрутки). */
    public void layoutFilterGrid(int offsetRows) {
        slots.clear();
        getItems().clear();
        for (int i = 0; i < filterCount; i++) {
            int x = filterX + (i % filterColumns) * 18;
            int y = filterY + (i / filterColumns) * 18;
            addSlot(new AspectGhostSlot(i, calculateSlotGroup(i), x, y));
        }
        for (int i = 0; i < upgradeCount; i++) {
            final int index = i;
            addSlot(new Slot(upgradeContainer, i, 187, 8 + 18 * i) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return Upgrades.isUpgradeCardItem(stack) && super.mayPlace(stack);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public void set(ItemStack stack) {
                    super.set(stack);
                    if (part != null) {
                        part.getUpgrades().sendChangeNotification(index);
                        if (part.getHost() != null) {
                            part.getHost().markForSave();
                        }
                        recalculateSlots();
                    }
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, playerY + 2 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, playerY + 60));
        }
        recalculateSlots();
    }

    /** EN: RV6 ghost slot with optional/group state used by capacity upgrades. RU: Призрачный слот RV6 с состоянием optional/group, управляемым апгрейдами ёмкости. */
    private final class AspectGhostSlot extends Slot {
        private final int group;
        private boolean enabled = true;

        AspectGhostSlot(int index, int group, int x, int y) {
            super(filters, index, x, y);
            this.group = group;
        }

        boolean isSlotEnabled() {
            return enabled;
        }

        int getSlotGroup() {
            return group;
        }

        void setSlotEnabled(boolean value) {
            enabled = value;
        }

        @Override
        public boolean isActive() {
            return enabled;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player p) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void set(ItemStack stack) {
            // EN: The filter is written by clicked() only; vanilla item transfer is disabled.
            // RU: Фильтр записывается только в clicked(); ванильная передача предметов отключена.
        }
    }

    private void loadFromPart() {
        if (part == null) {
            return;
        }
        int index = 0;
        for (Aspect aspect : part.getFilter().getAspects().getAspects()) {
            if (index >= filterCount) {
                break;
            }
            filters.setItem(index++, ArcaneresearchApiHelper.makeCrystal(aspect));
        }
    }

    private int calculateSlotGroup(int index) {
        if (!storageBus) {
            // EN: RV6 import/export: center = 0, edges = 1, corners = 2.
            // RU: RV6 импорт/экспорт: центр = 0, стороны = 1, углы = 2.
            return switch (index) {
                case 1, 3, 5, 7 -> 1;
                case 0, 2, 6, 8 -> 2;
                default -> 0;
            };
        }
        // EN: RV6 storage bus: first two rows always on, every further row needs one capacity card.
        // RU: RV6 шина хранения: первые две строки всегда активны, каждая следующая требует одну карту ёмкости.
        if (index < 18) {
            return 0;
        }
        if (index < 27) {
            return 1;
        }
        if (index < 36) {
            return 2;
        }
        if (index < 45) {
            return 3;
        }
        if (index < 54) {
            return 4;
        }
        return 5;
    }

    /** EN: Enables ghost slot groups up to the number of installed capacity cards. RU: Включает группы призрачных слотов по числу установленных карт ёмкости. */
    public void recalculateSlots() {
        int capacity = part == null ? 0 : part.getUpgrades().getInstalledUpgrades(AEItems.CAPACITY_CARD);
        for (Slot slot : slots) {
            if (slot instanceof AspectGhostSlot ghost) {
                ghost.setSlotEnabled(ghost.getSlotGroup() <= capacity);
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
        // EN: RV6 ghost slots copy one item from the cursor into the filter without consuming it.
        // RU: Призрачные слоты RV6 копируют один предмет с курсора в фильтр, не расходуя его.
        if (slotIndex >= 0 && slotIndex < filterCount) {
            Slot slot = getSlot(slotIndex);
            if (!(slot instanceof AspectGhostSlot ghost) || !ghost.isSlotEnabled()) {
                return;
            }
            if (!player.level().isClientSide) {
                ItemStack held = getCarried();
                Aspect aspect = held.isEmpty() ? null : aspectOf(held);
                ItemStack shown = aspect == null ? ItemStack.EMPTY : ArcaneresearchApiHelper.makeCrystal(aspect);
                filters.setItem(slotIndex, shown);
                updateFilterFromSlots();
            }
            return;
        }
        super.clicked(slotIndex, button, clickType, player);
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == filters && !player.level().isClientSide) {
            updateFilterFromSlots();
        } else if (inventory == upgradeContainer) {
            recalculateSlots();
        }
    }

    private void updateFilterFromSlots() {
        if (part == null || player.level().isClientSide) {
            return;
        }
        var filter = part.getFilter();
        filter.clear();
        for (int i = 0; i < filterCount; i++) {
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
        // EN: RV6 ContainerBase never transferred shift-clicked stacks.
        // RU: В RV6 ContainerBase не переносил предметы по shift-клику.
        return ItemStack.EMPTY;
    }

    /** EN: Applies a filter received from PacketEssentiaFilter (kept for compatibility with the old packet). RU: Применяет фильтр из PacketEssentiaFilter (для совместимости со старым пакетом). */
    public void setFilter(AspectList aspects) {
        if (part == null) {
            return;
        }
        for (int i = 0; i < filterCount; i++) {
            filters.setItem(i, ItemStack.EMPTY);
        }
        int i = 0;
        for (Aspect aspect : aspects.getAspects()) {
            if (i >= filterCount) {
                break;
            }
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

    public boolean isStorageBus() {
        return storageBus;
    }

    public int getFilterCount() {
        return filterCount;
    }

    /** EN: Ghost slot visibility state used by the screen to dim disabled rows. RU: Состояние призрачного слота, используемое экраном для затемнения отключённых строк. */
    public boolean isFilterSlotEnabled(int index) {
        if (index < 0 || index >= filterCount) {
            return false;
        }
        Slot slot = getSlot(index);
        return slot instanceof AspectGhostSlot ghost && ghost.isSlotEnabled();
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
