package thaumicenergistics.container.crafting;

// EN: Arcane terminal menu: 3x3 arcane matrix, 6 crystal ghosts, result slot and a virtual ME item grid.
// RU: Меню арканого терминала: матрица 3x3, 6 призрачных слотов кристаллов, результат и виртуальная сетка предметов ME.
// EN: Uses ArcaneResearch's crafting manager instead of the old 1.12 CraftingManager.
// RU: Использует менеджер крафта ArcaneResearch вместо CraftingManager из 1.12.
// EN: Slot x/y are final in 1.20.1, so style changes rebuild the slot list instead of moving slots.
// RU: В 1.20.1 координаты слота final, поэтому при смене стиля список слотов пересоздаётся.
// EN: Positions follow RV6: matrix (32,36), crystals (136,36), result (116,54), upgrade (177,54),
// RU: Координаты повторяют RV6: матрица (32,36), кристаллы (136,36), результат (116,54), апгрейд (177,54),
// EN: armour (8,19) and player inventory base (0,106) plus the row scroll offset.
// RU: броня (8,19), инвентарь игрока от (0,106) плюс смещение на число видимых строк.
// TODO(CONT-06G): JEI recipe transfer is not handled here yet.
// RU: передача рецептов JEI здесь ещё не обрабатывается.
// TODO(CONT-06G2): the arcane upgrade is stored in host persistent data; the part must read it to widen vis collection.
// RU: арканый апгрейд хранится в persistent data хоста; часть должна читать его для увеличения сбора vis.

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.wands.WandHelper;
import arcaneresearch.common.container.InventoryArcaneWorkbench;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.container.ActionType;
import thaumicenergistics.init.ThEItems;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEItemUpdate;
import thaumicenergistics.network.packets.PacketVisUpdate;

public final class ContainerArcaneTerminal extends AbstractContainerMenu {
    public static final int ME_SLOTS = 54;
    public static final int ME_START = 16;
    /** EN: Fixed RV6 slot positions (pixels inside the GUI). RU: Фиксированные координаты слотов из RV6 (пиксели внутри GUI). */
    public static final int MATRIX_X = 32, MATRIX_Y = 36;
    public static final int CRYSTAL_X = 136, CRYSTAL_Y = 36;
    public static final int RESULT_X = 116, RESULT_Y = 54;
    public static final int UPGRADE_X = 177, UPGRADE_Y = 54;
    public static final int ARMOR_X = 8, ARMOR_Y = 19;
    public static final int PLAYER_X = 8, PLAYER_Y = 106;

    private final InventoryArcaneWorkbench matrix;
    private final SimpleContainer crystals = new SimpleContainer(6);
    private final SimpleContainer meItems = new SimpleContainer(ME_SLOTS);
    private final SimpleContainer result = new SimpleContainer(1);
    private final SimpleContainer upgrade = new SimpleContainer(1);
    private final PlayerInventoryHolder inventoryHolder;
    private final BlockEntity host;
    private int ticks;
    private final BlockPos pos;
    private final Direction side;
    private final Player player;
    private IArcaneRecipe currentRecipe;

    /** EN: Small wrapper so the player inventory can be rebound when slots are rebuilt. RU: Обёртка для повторного привязывания инвентаря игрока при пересоздании слотов. */
    private record PlayerInventoryHolder(Inventory inventory) {
    }

    public ContainerArcaneTerminal(MenuType<?> type, int id, Inventory playerInventory,
            BlockEntity host, BlockPos pos, Direction side, Player player) {
        super(type, id);
        this.pos = pos;
        this.side = side;
        this.player = player;
        this.host = host;
        this.inventoryHolder = new PlayerInventoryHolder(playerInventory);
        this.matrix = new InventoryArcaneWorkbench(host, this);
        loadUpgrade();
        rebuildSlots(3);
    }

    /** EN: Recreates all slots with positions for the selected number of ME rows. RU: Пересоздаёт все слоты с координатами под выбранное число строк ME. */
    public void layoutGrid(int rows) {
        rebuildSlots(rows);
    }

    private void rebuildSlots(int rows) {
        int visibleRows = Math.max(1, Math.min(6, rows));
        int rowOffset = visibleRows * 18; // EN: RV6 ThESlot.recalculateY offset. RU: смещение recalculateY из RV6.
        slots.clear();
        getItems().clear();

        // EN: 0..8 - arcane matrix, backed by the workbench inventory (RV6 'crafting' handler).
        // RU: 0..8 — арканая матрица, привязанная к инвентарю верстака (обработчик 'crafting' в RV6).
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(matrix, col + row * 3, MATRIX_X + col * 18, MATRIX_Y + row * 18));
            }
        }
        // EN: 9..14 - six crystal ghost slots; they display recipe cost but are neither placeable nor takeable.
        // RU: 9..14 — шесть призрачных слотов кристаллов: показывают стоимость рецепта, но не принимают и не выдают предметы.
        for (int i = 0; i < 6; i++) {
            addSlot(new Slot(crystals, i, CRYSTAL_X + (i % 2) * 18, CRYSTAL_Y + (i / 2) * 18) {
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
                    // EN: Ghost slots are written by updateResult() only.
                    // RU: Призрачные слоты записываются только в updateResult().
                }
            });
        }
        // EN: 15 - result slot; clicking it triggers a craft (RV6 SlotArcaneResult.canTakeStack = false).
        // RU: 15 — слот результата; клик запускает крафт (в RV6 SlotArcaneResult.canTakeStack = false).
        addSlot(new Slot(result, 0, RESULT_X, RESULT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                craftFromMatrix(p);
                super.onTake(p, stack);
            }
        });
        // EN: 16..16+rows*9 - virtual ME slots, never backed by a real inventory.
        // RU: 16..16+rows*9 — виртуальные слоты ME, не привязанные к реальному инвентарю.
        for (int i = 0; i < visibleRows * 9; i++) {
            addSlot(new Slot(meItems, i, 8 + (i % 9) * 18, 18 + (i / 9) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player p) {
                    return false;
                }

                @Override
                public void set(ItemStack stack) {
                    // EN: ME clicks go through PacketUIAction instead of mutating this slot.
                    // RU: Клики по ME идут через PacketUIAction, а не через изменение слота.
                }
            });
        }
        int inventoryTop = PLAYER_Y + 2 + rowOffset;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventoryHolder.inventory(), col + row * 9 + 9,
                        PLAYER_X + col * 18, inventoryTop + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventoryHolder.inventory(), col, PLAYER_X + col * 18, PLAYER_Y + 60 + rowOffset));
        }
        // EN: Armour slots mirror RV6 bindPlayerArmour: indices 3,2,1,0 from top to bottom.
        // RU: Слоты брони повторяют RV6 bindPlayerArmour: индексы 3,2,1,0 сверху вниз.
        for (int index = 3; index >= 0; index--) {
            final int armorIndex = index;
            addSlot(new Slot(inventoryHolder.inventory(), 36 + armorIndex,
                    ARMOR_X, ARMOR_Y + 8 + (3 - armorIndex) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (!(stack.getItem() instanceof ArmorItem armor)) {
                        return false;
                    }
                    EquipmentSlot expected = switch (armorIndex) {
                        case 0 -> EquipmentSlot.FEET;
                        case 1 -> EquipmentSlot.LEGS;
                        case 2 -> EquipmentSlot.CHEST;
                        default -> EquipmentSlot.HEAD;
                    };
                    return armor.getEquipmentSlot() == expected;
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }
        // EN: Single arcane upgrade slot with the old AE2 states.png background.
        // RU: Один слот арканого апгрейда со старым фоном из states.png AE2.
        addSlot(new Slot(upgrade, 0, UPGRADE_X, UPGRADE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ThEItems.ARCANE_UPGRADE.get());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public void setChanged() {
                storeUpgrade();
                super.setChanged();
            }
        });
    }

    private void loadUpgrade() {
        if (host == null || !host.getPersistentData().getBoolean("ArcaneUpgrade")) {
            return;
        }
        upgrade.setItem(0, new ItemStack(ThEItems.ARCANE_UPGRADE.get()));
    }

    private void storeUpgrade() {
        if (host == null || player.level().isClientSide) {
            return;
        }
        boolean installed = !upgrade.getItem(0).isEmpty();
        host.getPersistentData().putBoolean("ArcaneUpgrade", installed);
        host.setChanged();
    }

    /** EN: Consumes ingredients and vis for one crafted result, then refills ingredients from ME. RU: Расходует ингредиенты и vis на один результат, затем пополняет ингредиенты из ME. */
    private void craftFromMatrix(Player p) {
        if (currentRecipe == null) {
            return;
        }
        AuraHelper.drainVis(p.level(), pos, currentRecipe.getVis(), false);
        WandHelper.consumeVisFromInventory(p, currentRecipe.getCrystals());
        MEStorage storage = getStorage();
        for (int i = 0; i < 9; i++) {
            ItemStack ingredient = matrix.getItem(i).copy();
            matrix.removeItem(i, 1);
            if (storage != null && !ingredient.isEmpty()) {
                AEItemKey key = AEItemKey.of(ingredient);
                if (key != null && storage.extract(key, 1, Actionable.MODULATE,
                        IActionSource.ofPlayer(p)) > 0) {
                    ItemStack refill = ingredient.copy();
                    refill.setCount(1);
                    matrix.setItem(i, refill);
                }
            }
        }
        updateResult();
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (++ticks % 20 != 0 || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        MEStorage storage = getStorage();
        if (storage != null) {
            KeyCounter counter = new KeyCounter();
            storage.getAvailableStacks(counter);
            java.util.List<GenericStack> items = new java.util.ArrayList<>();
            for (Object2LongMap.Entry<AEKey> entry : counter) {
                if (entry.getKey() instanceof AEItemKey) {
                    items.add(new GenericStack(entry.getKey(), entry.getLongValue()));
                }
            }
            PacketHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new PacketMEItemUpdate(items));
        }
        float required = currentRecipe == null ? 0f : currentRecipe.getVis();
        PacketHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                new PacketVisUpdate(AuraHelper.getVis(player.level(), pos), required, 0f));
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == matrix && !player.level().isClientSide) {
            updateResult();
        }
    }

    private void updateResult() {
        IArcaneRecipe recipe = ArcaneresearchCraftingManager.findMatchingArcaneRecipe(matrix, player);
        currentRecipe = recipe;
        result.setItem(0, recipe == null ? ItemStack.EMPTY
                : recipe.assemble(matrix, player.level().registryAccess()));
        for (int i = 0; i < crystals.getContainerSize(); i++) {
            crystals.setItem(i, ItemStack.EMPTY);
        }
        AspectList cost = recipe == null ? null : recipe.getCrystals();
        if (cost != null) {
            Aspect[] aspects = cost.getAspects();
            for (int i = 0; i < Math.min(aspects.length, crystals.getContainerSize()); i++) {
                ItemStack crystal = ArcaneresearchApiHelper.makeCrystal(aspects[i]);
                crystal.setCount(cost.getAmount(aspects[i]));
                crystals.setItem(i, crystal);
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        // EN: RV6 ContainerBase returned EMPTY for every shift-click; ghosts and ME slots must never transfer.
        // RU: В RV6 ContainerBase возвращал EMPTY для любого shift-клика; призраки и слоты ME не переносят предметы.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        return p.level().getBlockEntity(pos) != null;
    }

    public InventoryArcaneWorkbench getMatrix() {
        return matrix;
    }

    public SimpleContainer getCrystals() {
        return crystals;
    }

    /** EN: Index of the trailing upgrade slot (last slot in the rebuilt menu). RU: Индекс последнего слота апгрейда после пересоздания меню. */
    public int getUpgradeSlotIndex() {
        return slots.size() - 1;
    }

    /** EN: Whether the arcane upgrade is installed (vis radius bonus is read by the part). RU: Установлен ли арканый апгрейд (бонус радиуса vis читает часть). */
    public boolean hasArcaneUpgrade() {
        return !upgrade.getItem(0).isEmpty();
    }

    private MEStorage getStorage() {
        var node = GridHelper.getExposedNode(player.level(), pos, side);
        if (node == null || node.getGrid() == null) {
            return null;
        }
        return node.getGrid().getStorageService().getInventory();
    }

    /** EN: Handles ME item grid actions sent by the screen. RU: Обрабатывает действия с сеткой предметов ME, присланные экраном. */
    public void onAction(ActionType action, GenericStack generic, long amount) {
        if (action == ActionType.CLEAR_GRID) {
            clearGrid();
            broadcastChanges();
            return;
        }
        MEStorage storage = getStorage();
        if (storage == null) {
            return;
        }
        // EN: RV6 uses the cursor stack, not the selected hotbar slot.
        // RU: В RV6 используется стек на курсоре, а не выбранный слот хотбара.
        ItemStack carried = getCarried().copy();
        AEItemKey key = generic != null && generic.what() instanceof AEItemKey entry ? entry : null;
        if (key == null && !carried.isEmpty()) {
            key = AEItemKey.of(carried);
        }
        if (key == null) {
            return;
        }
        int maxStack = key.toStack(1).getMaxStackSize();

        switch (action) {
            // EN: RV6 PICKUP_OR_SETDOWN: left-click with empty hand extracts, with held item inserts.
            // RU: RV6 PICKUP_OR_SETDOWN: ЛКМ с пустой рукой берёт, с предметом — кладёт в ME.
            case PICKUP_FROM_ME -> {
                if (carried.isEmpty()) {
                    long taken = storage.extract(key, maxStack, Actionable.MODULATE, IActionSource.ofPlayer(player));
                    if (taken > 0) {
                        setCarried(key.toStack((int) taken));
                    }
                } else {
                    setdown(storage, key, carried, carried.getCount());
                }
            }
            // EN: RV6 SPLIT_OR_PLACE_SINGLE: right-click grabs half or inserts one held item.
            // RU: RV6 SPLIT_OR_PLACE_SINGLE: ПКМ берёт половину или кладёт один предмет в ME.
            case SPLIT_FROM_ME -> {
                if (!carried.isEmpty()) {
                    setdown(storage, key, carried, 1);
                    return;
                }
                long available = storage.extract(key, maxStack, Actionable.SIMULATE, IActionSource.ofPlayer(player));
                long toTake = Math.max(1, (available + 1) / 2);
                long taken = storage.extract(key, toTake, Actionable.MODULATE, IActionSource.ofPlayer(player));
                if (taken > 0) {
                    setCarried(key.toStack((int) taken));
                }
            }
            case SETDOWN_TO_ME -> {
                if (!carried.isEmpty()) {
                    setdown(storage, key, carried,
                            amount > 0 ? (int) Math.min(amount, carried.getCount()) : carried.getCount());
                }
            }
            case SHIFT_FROM_ME -> {
                long taken = storage.extract(key, maxStack, Actionable.MODULATE, IActionSource.ofPlayer(player));
                if (taken > 0) {
                    ItemStack added = key.toStack((int) taken);
                    player.addItem(added);
                    if (!added.isEmpty()) {
                        storage.insert(key, added.getCount(), Actionable.MODULATE, IActionSource.ofPlayer(player));
                    }
                }
            }
            // EN: Shift+wheel: positive amount inserts one, negative extracts one.
            // RU: Shift+колесо: положительное значение кладёт один, отрицательное берёт один.
            case SCROLL_ME -> {
                if (amount > 0) {
                    if (!carried.isEmpty()) {
                        setdown(storage, key, carried, 1);
                    }
                } else if (carried.isEmpty()) {
                    long taken = storage.extract(key, 1, Actionable.MODULATE, IActionSource.ofPlayer(player));
                    if (taken > 0) {
                        setCarried(key.toStack(1));
                    }
                } else if (ItemStack.isSameItemSameTags(carried, key.toStack(1))) {
                    carried.grow(1);
                    setCarried(carried);
                }
            }
            default -> {
                // EN: AUTO_CRAFT and essentia actions are not part of this menu.
                // RU: AUTO_CRAFT и действия с эссенцией к этому меню не относятся.
            }
        }
        broadcastChanges();
    }

    private void setdown(MEStorage storage, AEItemKey key, ItemStack carried, int count) {
        if (!ItemStack.isSameItemSameTags(carried, key.toStack(1))) {
            return;
        }
        int requested = Math.min(count, carried.getCount());
        long remainder = storage.insert(key, requested, Actionable.MODULATE, IActionSource.ofPlayer(player));
        int inserted = requested - (int) remainder;
        if (inserted > 0) {
            carried.shrink(inserted);
            setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
        }
    }

    private void clearGrid() {
        MEStorage storage = getStorage();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = matrix.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack remainder = stack.copy();
            if (storage != null) {
                AEItemKey key = AEItemKey.of(remainder);
                if (key != null) {
                    long left = storage.insert(key, remainder.getCount(), Actionable.MODULATE,
                            IActionSource.ofPlayer(player));
                    remainder.setCount((int) left);
                }
            }
            if (!remainder.isEmpty()) {
                player.addItem(remainder);
            }
            matrix.setItem(i, ItemStack.EMPTY);
        }
        slotsChanged(matrix);
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getSide() {
        return side;
    }
}
