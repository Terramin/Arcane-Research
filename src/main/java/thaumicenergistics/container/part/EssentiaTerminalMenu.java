package thaumicenergistics.container.part;

// EN: Server-side menu for the essentia terminal with a virtual 6-row ME grid (54 slots).
// RU: Серверное меню терминала эссенции с виртуальной сеткой ME на 6 строк (54 слота).
// EN: Slot coordinates are final in 1.20.1, so the screen rebuilds the slot list when the terminal style changes.
// RU: Координаты слотов final в 1.20.1, поэтому экран пересоздаёт список слотов при смене стиля терминала.
// EN: Virtual ME and player slot positions match RV6: grid (9,18), player base y=30.
// RU: Виртуальные слоты ME и позиции инвентаря совпадают с RV6: сетка (9,18), база игрока y=30.
// TODO(CONT-10E): shift-click inside the player inventory still uses vanilla behaviour only.
// RU: shift-клик в инвентаре игрока пока работает только по ванильной логике.

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import arcaneresearch.common.items.ItemEssentiaContainer;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.container.ActionType;
import thaumicenergistics.integration.appeng.AEEssentiaKey;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEEssentiaUpdate;

public final class EssentiaTerminalMenu extends AbstractContainerMenu {
    public static final int ME_SLOTS = 54;
    public static final int ME_X = 9, ME_Y = 18, PLAYER_Y = 30;

    private final BlockPos pos;
    private final Direction side;
    private final Level level;
    private final Player player;
    private final SimpleContainer meSlots = new SimpleContainer(ME_SLOTS);
    private final Inventory playerInventory;
    private int ticks;

    public EssentiaTerminalMenu(MenuType<?> type, int id, Inventory playerInventory, BlockPos pos, Direction side) {
        super(type, id);
        this.pos = pos;
        this.side = side;
        this.level = playerInventory.player.level();
        this.player = playerInventory.player;
        this.playerInventory = playerInventory;
        layoutGrid(3);
    }

    /** EN: Recreates ME and player slots with positions for the selected row count. RU: Пересоздаёт слоты ME и игрока с координатами под выбранное число строк. */
    public void layoutGrid(int rows) {
        int visibleRows = Math.max(1, Math.min(6, rows));
        int rowOffset = visibleRows * 18; // EN: RV6 recalculateY offset. RU: смещение recalculateY из RV6.
        slots.clear();
        getItems().clear();
        for (int i = 0; i < visibleRows * 9; i++) {
            addSlot(new Slot(meSlots, i, ME_X + (i % 9) * 18, ME_Y + (i / 9) * 18) {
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
                    // EN: Virtual slot: all interactions are handled by PacketUIAction.
                    // RU: Виртуальный слот: все взаимодействия идут через PacketUIAction.
                }
            });
        }
        int inventoryTop = PLAYER_Y + 2 + rowOffset;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        8 + col * 18, inventoryTop + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, PLAYER_Y + 60 + rowOffset));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // EN: RV6 ContainerBase returned EMPTY for shift-clicks; only explicit UI actions move essentia.
        // RU: В RV6 ContainerBase возвращал EMPTY при shift-клике; эссенция перемещается только через UI-действия.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) != null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (++ticks % 20 != 0) {
            return;
        }
        MEStorage storage = getStorage();
        if (storage == null) {
            return;
        }
        KeyCounter counter = new KeyCounter();
        storage.getAvailableStacks(counter);
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new PacketMEEssentiaUpdate(counter));
        }
    }

    private MEStorage getStorage() {
        var node = GridHelper.getExposedNode(level, pos, side);
        if (node == null || node.getGrid() == null) {
            return null;
        }
        return node.getGrid().getStorageService().getInventory();
    }

    /** EN: Builds crystal stacks for a filtered/sorted client view. RU: Собирает кристаллы для отфильтрованного клиентского списка. */
    public static ItemStack[] buildView(KeyCounter counter, String search) {
        ItemStack[] result = new ItemStack[ME_SLOTS];
        java.util.Arrays.fill(result, ItemStack.EMPTY);
        String query = search == null ? "" : search.toLowerCase();
        int i = 0;
        for (Object2LongMap.Entry<AEKey> entry : counter) {
            if (i >= ME_SLOTS || !(entry.getKey() instanceof AEEssentiaKey key)) {
                continue;
            }
            Aspect aspect = key.getAspect();
            if (!query.isEmpty() && !aspect.getTag().contains(query)
                    && !aspect.getName().toLowerCase().contains(query)) {
                continue;
            }
            ItemStack stack = ArcaneresearchApiHelper.makeCrystal(aspect);
            stack.setCount((int) Math.max(1, Math.min(64, entry.getLongValue())));
            result[i++] = stack;
        }
        return result;
    }

    /** EN: Fills or empties the essentia container on the cursor (RV6 uses inventory.getItemStack()). RU: Заполняет/опустошает контейнер эссенции на курсоре (в RV6 — inventory.getItemStack()). */
    public void onAction(ActionType action, GenericStack generic, long amount) {
        if (player.level().isClientSide) {
            return;
        }
        ItemStack held = getCarried();
        if (!(held.getItem() instanceof IEssentiaContainerItem containerItem)) {
            return;
        }
        MEStorage storage = getStorage();
        if (storage == null) {
            return;
        }
        AspectList aspects = containerItem.getAspects(held);
        if (aspects == null) {
            aspects = new AspectList();
        }

        if (action == ActionType.FILL_ESSENTIA_ITEM && generic != null
                && generic.what() instanceof AEEssentiaKey key) {
            // EN: RV6 fills only empty containers and only up to their configured capacity.
            // RU: В RV6 контейнер наполняется только если пуст, и только до настроенной ёмкости.
            int capacity = held.getItem() instanceof ItemEssentiaContainer container
                    ? container.getCapacity() : 0;
            if (capacity < 1 || aspects.size() > 0) {
                return;
            }
            long available = storage.extract(key, capacity, Actionable.SIMULATE, IActionSource.ofPlayer(player));
            if (available < capacity) {
                return;
            }
            ItemStack filled = held.getItem() instanceof ItemEssentiaContainer container
                    ? container.createFilled(key.getAspect(), capacity) : held.copy();
            if (filled.isEmpty() || !(filled.getItem() instanceof IEssentiaContainerItem filledItem)) {
                return;
            }
            filled.setCount(1);
            filledItem.setAspects(filled, new AspectList().add(key.getAspect(), capacity));
            if (held.getCount() > 1) {
                ItemStack single = filled.copy();
                if (!player.getInventory().add(single)) {
                    return;
                }
                ItemStack remainder = held.copy();
                remainder.shrink(1);
                setCarried(remainder);
            } else {
                setCarried(filled);
            }
            storage.extract(key, capacity, Actionable.MODULATE, IActionSource.ofPlayer(player));
        } else if (action == ActionType.EMPTY_ESSENTIA_ITEM) {
            if (aspects.size() < 1) {
                return;
            }
            for (Aspect aspect : aspects.getAspects()) {
                int count = aspects.getAmount(aspect);
                long remainder = storage.insert(AEEssentiaKey.of(aspect), count, Actionable.MODULATE,
                        IActionSource.ofPlayer(player));
                if (remainder > 0) {
                    aspects.remove(aspect, (int) (count - remainder));
                }
            }
            ItemStack emptied = held.copy();
            emptied.setCount(1);
            emptied.setTag(null);
            if (held.getCount() > 1) {
                if (!player.getInventory().add(emptied)) {
                    return;
                }
                ItemStack remainder = held.copy();
                remainder.shrink(1);
                setCarried(remainder);
            } else {
                setCarried(emptied);
            }
        }
        broadcastChanges();
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getSide() {
        return side;
    }
}
