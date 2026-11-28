package thaumicenergistics.container.crafting;

// EN: Arcane terminal menu: 3x3 arcane matrix, 6 crystal ghosts, result slot and a virtual ME item grid.
// RU: Меню арканого терминала: матрица 3x3, 6 призрачных слотов кристаллов, результат и виртуальная сетка предметов ME.
// EN: Uses ArcaneResearch's crafting manager instead of the old 1.12 CraftingManager.
// RU: Использует менеджер крафта ArcaneResearch вместо CraftingManager из 1.12.
// EN: Slot x/y are final in 1.20.1, so style changes rebuild the slot list instead of moving slots.
// RU: В 1.20.1 координаты слота final, поэтому при смене стиля список слотов пересоздаётся.
// TODO(CONT-06G): ME item actions are driven by PacketUIAction; JEI recipe transfer is not handled here yet.
// TODO(CONT-06G): действия с предметами ME идут через PacketUIAction; передача рецептов JEI здесь ещё не обрабатывается.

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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.container.ActionType;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEItemUpdate;
import thaumicenergistics.network.packets.PacketVisUpdate;

public final class ContainerArcaneTerminal extends AbstractContainerMenu {
    public static final int ME_SLOTS = 54;
    public static final int ME_START = 16;

    private final InventoryArcaneWorkbench matrix;
    private final SimpleContainer crystals = new SimpleContainer(6);
    private final SimpleContainer meItems = new SimpleContainer(ME_SLOTS);
    private final SimpleContainer result = new SimpleContainer(1);
    private final PlayerInventoryHolder inventoryHolder;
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
        this.inventoryHolder = new PlayerInventoryHolder(playerInventory);
        this.matrix = new InventoryArcaneWorkbench(host, this);
        rebuildSlots(3);
    }

    /** EN: Recreates all slots with positions for the selected number of ME rows. RU: Пересоздаёт все слоты с координатами под выбранное число строк ME. */
    public void layoutGrid(int rows) {
        rebuildSlots(rows);
    }

    private void rebuildSlots(int rows) {
        int visibleRows = Math.max(1, Math.min(6, rows));
        slots.clear();
        getItems().clear();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(matrix, col + row * 3, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int i = 0; i < 6; i++) {
            addSlot(new Slot(crystals, i, 8 + i * 18, 76) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player p) {
                    return false;
                }
            });
        }
        addSlot(new Slot(result, 0, 90, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                if (currentRecipe != null) {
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
                }
                super.onTake(p, stack);
            }
        });
        for (int i = 0; i < ME_SLOTS; i++) {
            int x = i < visibleRows * 9 ? 8 + (i % 9) * 18 : -1000;
            int y = i < visibleRows * 9 ? 112 + (i / 9) * 18 : -1000;
            addSlot(new Slot(meItems, i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        int inventoryTop = 112 + visibleRows * 18 + 8;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventoryHolder.inventory(), col + row * 9 + 9,
                        8 + col * 18, inventoryTop + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventoryHolder.inventory(), col, 8 + col * 18, inventoryTop + 54));
        }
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

    private MEStorage getStorage() {
        var node = GridHelper.getExposedNode(player.level(), pos, side);
        if (node == null || node.getGrid() == null) {
            return null;
        }
        return node.getGrid().getStorageService().getInventory();
    }

    /** EN: Handles ME item grid actions sent by the screen. RU: Обрабатывает действия с сеткой предметов ME, присланные экраном. */
    public void onAction(ActionType action, GenericStack generic, long amount) {
        if (generic == null || !(generic.what() instanceof AEItemKey key)) {
            if (action == ActionType.CLEAR_GRID) {
                clearGrid();
            }
            return;
        }
        MEStorage storage = getStorage();
        if (storage == null) {
            return;
        }
        ItemStack carried = player.getInventory().getSelected();
        int maxStack = key.toStack(1).getMaxStackSize();
        long requested = amount > 0 ? Math.min(amount, maxStack) : maxStack;

        switch (action) {
            case PICKUP_FROM_ME, SPLIT_FROM_ME -> {
                if (!carried.isEmpty() && !ItemStack.isSameItemSameTags(carried, key.toStack(1))) {
                    return;
                }
                long toTake = requested;
                if (action == ActionType.SPLIT_FROM_ME && carried.isEmpty()) {
                    toTake = Math.max(1, requested / 2);
                }
                if (action == ActionType.SPLIT_FROM_ME && !carried.isEmpty()) {
                    toTake = 1;
                }
                long taken = storage.extract(key,
                        Math.min(toTake, maxStack - Math.max(0, carried.getCount())),
                        Actionable.MODULATE, IActionSource.ofPlayer(player));
                if (taken > 0) {
                    if (carried.isEmpty()) {
                        player.getInventory().setPickedItem(key.toStack((int) taken));
                    } else {
                        carried.grow((int) taken);
                        player.getInventory().setPickedItem(carried);
                    }
                }
            }
            case SETDOWN_TO_ME -> {
                if (carried.isEmpty() || !ItemStack.isSameItemSameTags(carried, key.toStack(1))) {
                    return;
                }
                long remainder = storage.insert(key, carried.getCount(), Actionable.MODULATE,
                        IActionSource.ofPlayer(player));
                int inserted = carried.getCount() - (int) remainder;
                if (inserted > 0) {
                    carried.shrink(inserted);
                    player.getInventory().setPickedItem(carried.isEmpty() ? ItemStack.EMPTY : carried);
                }
            }
            case SHIFT_FROM_ME -> {
                long taken = storage.extract(key, requested, Actionable.MODULATE, IActionSource.ofPlayer(player));
                if (taken > 0) {
                    ItemStack added = key.toStack((int) taken);
                    player.addItem(added);
                    if (!added.isEmpty()) {
                        storage.insert(key, added.getCount(), Actionable.MODULATE, IActionSource.ofPlayer(player));
                    }
                }
            }
            case SCROLL_ME -> {
                if (carried.isEmpty()) {
                    long taken = storage.extract(key, 1, Actionable.MODULATE, IActionSource.ofPlayer(player));
                    if (taken > 0) {
                        player.getInventory().setPickedItem(key.toStack(1));
                    }
                } else if (ItemStack.isSameItemSameTags(carried, key.toStack(1))) {
                    long remainder = storage.insert(key, 1, Actionable.MODULATE, IActionSource.ofPlayer(player));
                    if (remainder == 0) {
                        carried.shrink(1);
                        player.getInventory().setPickedItem(carried.isEmpty() ? ItemStack.EMPTY : carried);
                    }
                }
            }
            case CLEAR_GRID -> clearGrid();
            default -> {
                // EN: AUTO_CRAFT and essentia actions are not part of this menu.
                // RU: AUTO_CRAFT и действия с эссенцией к этому меню не относятся.
            }
        }
        broadcastChanges();
    }

    private void clearGrid() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = matrix.getItem(i);
            if (!stack.isEmpty()) {
                player.addItem(stack.copy());
                matrix.setItem(i, ItemStack.EMPTY);
            }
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
