package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.tiles.TileArcaneresearchInventory;
import arcaneresearch.common.menu.HungryChestMenu;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Голодный сундук: контейнер на 27 слотов, который сам подбирает выпавшие
 * предметы рядом с собой и «съедает» коснувшиеся его предметы. Анимация
 * крышки повторяет поведение обычного сундука.
 */
public class TileHungryChest extends TileArcaneresearchInventory implements MenuProvider {

    /** Количество слотов сундука. */
    public static final int SIZE = 27;
    /** Радиус подбора предметов вокруг блока. */
    public static final double PICKUP_RANGE = 2.5;
    /** Период попытки подбора, тиков. */
    private static final int PICKUP_INTERVAL = 10;

    private final AABB pickupBox;
    private final InvWrapper itemHandler = new InvWrapper(this);

    /** Текущий угол открытия крышки (для рендера). */
    public float lidAngle = 0.0f;
    /** Угол открытия крышки в предыдущем тике (для интерполяции). */
    public float prevLidAngle = 0.0f;
    /** Сколько игроков сейчас использует сундук. */
    public int numPlayersUsing = 0;

    private int tickCount = 0;

    public TileHungryChest(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, SIZE);
        this.pickupBox = new AABB(
                pos.getX() - PICKUP_RANGE,
                pos.getY() - PICKUP_RANGE,
                pos.getZ() - PICKUP_RANGE,
                pos.getX() + 1 + PICKUP_RANGE,
                pos.getY() + 1 + PICKUP_RANGE,
                pos.getZ() + 1 + PICKUP_RANGE
        );
    }

    public TileHungryChest(BlockPos pos, BlockState state) {
        this(ModBlockEntities.HUNGRY_CHEST.get(), pos, state);
    }

    /**
     * Серверный тик: периодически подбирает предметы поблизости.
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, TileHungryChest tile) {
        if (++tile.tickCount % PICKUP_INTERVAL == 0) {
            tile.pickupNearbyItems();
        }
    }

    /**
     * Клиентский тик: плавно открывает и закрывает крышку.
     */
    public static void clientTick(Level level, BlockPos pos, BlockState state, TileHungryChest tile) {
        tile.prevLidAngle = tile.lidAngle;

        if (tile.numPlayersUsing > 0 && tile.lidAngle < 1.0f) {
            tile.lidAngle += 0.1f;
            if (tile.lidAngle > 1.0f) tile.lidAngle = 1.0f;
        }

        if (tile.numPlayersUsing == 0 && tile.lidAngle > 0.0f) {
            tile.lidAngle -= 0.1f;
            if (tile.lidAngle < 0.0f) tile.lidAngle = 0.0f;
        }
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.arcaneresearch.hungry_chest");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory,
                                           @NotNull Player player) {
        return new HungryChestMenu(containerId, playerInventory, this);
    }

    /** Подбирает все предметы в радиусе, у которых нет задержки подбора. */
    private void pickupNearbyItems() {
        if (level == null) {
            return;
        }
        for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, pickupBox)) {
            if (!itemEntity.hasPickUpDelay()) {
                absorb(itemEntity);
            }
        }
    }

    /**
     * Пытается поглотить предмет-сущность: вставляет её содержимое в сундук,
     * остаток оставляет сущности, а полный успех удаляет её.
     *
     * @param itemEntity предмет рядом с сундуком или внутри него
     */
    public void absorb(ItemEntity itemEntity) {
        if (level == null || level.isClientSide || itemEntity.isRemoved()) {
            return;
        }
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) {
            return;
        }

        int before = stack.getCount();
        ItemStack leftover = insertItem(stack);

        if (leftover.getCount() == before) {
            return;
        }

        playPickupSound();
        level.blockEvent(worldPosition, getBlockState().getBlock(), 2, 2);
        if (leftover.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(leftover);
        }
        setChanged();
        // содержимое изменилось - обновляем компаратор и соседние сигналы
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    /**
     * Вставляет предмет в сундук, как это делает воронка.
     *
     * @param stack предмет
     * @return остаток, который не поместился
     */
    public ItemStack insertItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return ItemHandlerHelper.insertItemStacked(itemHandler, stack, false);
    }

    private void playPickupSound() {
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2f,
                    0.8f + level.random.nextFloat() * 0.4f);
        }
    }

    @Override
    public void startOpen(Player player) {
        if (player.isSpectator() || level == null) {
            return;
        }
        if (numPlayersUsing < 0) numPlayersUsing = 0;
        numPlayersUsing++;
        level.blockEvent(worldPosition, getBlockState().getBlock(), 1, numPlayersUsing);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.updateNeighborsAt(worldPosition.below(), getBlockState().getBlock());
    }

    @Override
    public void stopOpen(Player player) {
        if (player.isSpectator() || level == null) {
            return;
        }
        if (numPlayersUsing > 0) numPlayersUsing--;
        level.blockEvent(worldPosition, getBlockState().getBlock(), 1, numPlayersUsing);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.updateNeighborsAt(worldPosition.below(), getBlockState().getBlock());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 1) {
            numPlayersUsing = param;
            return true;
        }
        if (id == 2) {
            if (lidAngle < param / 10.0f) {
                lidAngle = param / 10.0f;
            }
            return true;
        }
        return super.triggerEvent(id, param);
    }
}
