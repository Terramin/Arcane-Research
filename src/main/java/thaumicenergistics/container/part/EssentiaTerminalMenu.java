package thaumicenergistics.container.part;

// EN: Server-side menu for the essentia terminal, with a virtual ME list.
// RU: Серверное меню терминала эссенции с виртуальным списком ME.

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
    private static final int ME_SLOTS = 18;

    private final BlockPos pos;
    private final Direction side;
    private final Level level;
    private final Player player;
    private final SimpleContainer meSlots = new SimpleContainer(ME_SLOTS);
    private int ticks;

    public EssentiaTerminalMenu(MenuType<?> type, int id, Inventory playerInventory, BlockPos pos, Direction side) {
        super(type, id);
        this.pos = pos;
        this.side = side;
        this.level = playerInventory.player.level();
        this.player = playerInventory.player;

        for (int i = 0; i < ME_SLOTS; i++) {
            addSlot(new Slot(meSlots, i, 8 + (i % 9) * 18, 18 + (i / 9) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 58 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 116));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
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

    public void updateView(KeyCounter counter, String search) {
        for (int i = 0; i < ME_SLOTS; i++) {
            meSlots.setItem(i, ItemStack.EMPTY);
        }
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
            meSlots.setItem(i++, stack);
        }
    }

    /** EN: Fills or empties an essentia container held by the player. RU: Заполняет/опустошает контейнер эссенции в руке. */
    public void onAction(ActionType action, GenericStack generic, long amount) {
        ItemStack held = player.getMainHandItem();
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
            long taken = storage.extract(key, Math.max(1, amount), Actionable.MODULATE,
                    IActionSource.ofPlayer(player));
            if (taken > 0) {
                aspects.add(key.getAspect(), (int) taken);
            }
        } else if (action == ActionType.EMPTY_ESSENTIA_ITEM) {
            for (Aspect aspect : aspects.getAspects()) {
                int count = aspects.getAmount(aspect);
                long remainder = storage.insert(AEEssentiaKey.of(aspect), count, Actionable.MODULATE,
                        IActionSource.ofPlayer(player));
                if (remainder < count) {
                    aspects.remove(aspect, (int) (count - remainder));
                }
            }
        }
        containerItem.setAspects(held, aspects);
        broadcastChanges();
    }

    public void updateView(KeyCounter counter) {
        updateView(counter, "");
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getSide() {
        return side;
    }
}
