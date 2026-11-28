package thaumicenergistics.container.part;

// EN: Server-side menu for the essentia terminal, with a virtual ME list.
// RU: Серверное меню терминала эссенции с виртуальным списком ME.
// EN: TODO(CONT-10): full ME actions (fill/empty essentia containers) and config sync are still missing.
// RU: TODO(CONT-10): полные действия ME (заполнение/опустошение контейнеров) и синхронизация настроек ещё не готовы.
// EN: TODO(CONT-10F): ME updates are resent every 20 ticks instead of using IStackWatcher.
// RU: TODO(CONT-10F): обновления ME отправляются каждые 20 тиков вместо IStackWatcher.

import appeng.api.networking.GridHelper;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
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
                    // EN: TODO(CONT-10G): implement click actions (fill/empty essentia container).
                    // RU: TODO(CONT-10G): реализовать действия по клику (заполнить/опустошить контейнер).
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
        // EN: TODO(CONT-10D): implement shift-click handling (ME <-> inventory).
        // RU: TODO(CONT-10D): реализовать shift-click (ME <-> инвентарь).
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

    public void updateView(KeyCounter counter) {
        for (int i = 0; i < ME_SLOTS; i++) {
            meSlots.setItem(i, ItemStack.EMPTY);
        }
        int i = 0;
        for (Object2LongMap.Entry<AEKey> entry : counter) {
            if (i >= ME_SLOTS || !(entry.getKey() instanceof AEEssentiaKey key)) {
                continue;
            }
            Aspect aspect = key.getAspect();
            ItemStack stack = ArcaneresearchApiHelper.makeCrystal(aspect);
            stack.setCount((int) Math.max(1, Math.min(64, entry.getLongValue())));
            meSlots.setItem(i++, stack);
        }
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getSide() {
        return side;
    }
}
