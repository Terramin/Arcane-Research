package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.items.consumables.ItemBathSalts;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileSpa extends TileArcaneresearch implements WorldlyContainer {

    /** Ёмкость бака, мБ. */
    public static final int TANK_CAPACITY = 5000;
    /** Период работы спа, тиков. */
    public static final int CYCLE_TICKS = 40;
    /** Сколько жидкости тратится за одну операцию, мБ. */
    public static final int FLUID_PER_OPERATION = 1000;
    /** Радиус, в котором жидкость растекается вокруг спа. */
    public static final int SPREAD_RADIUS = 2;

    private static final int[] SLOTS_UP = new int[0];
    private static final int[] SLOTS_OTHER = {0};
    private static final Direction[] DIRECTIONS = Direction.values();

    // как в оригинальном TileSpa.fill/drain: любое изменение бака помечает
    // тайл грязным и синхронизирует его с клиентом (GUI/трубы)
    public final FluidTank tank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            syncTile(false);
        }
    };
    private final LazyOptional<IFluidHandler> fluidHandler = LazyOptional.of(() -> tank);

    public boolean mixMode = true;
    private ItemStack bathSalts = ItemStack.EMPTY;
    private int counter = 0;

    public TileSpa(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileSpa(BlockPos pos, BlockState state) {
        this(ModBlockEntities.SPA.get(), pos, state);
    }

    /**
     * Серверный тик: раз в {@link #CYCLE_TICKS} тиков (и без редстоун-сигнала)
     * пытается вылить жидкость из бака в мир.
     *
     * @param level мир
     * @param pos   позиция спа
     * @param state состояние блока
     * @param tile  тайл спа
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, TileSpa tile) {
        tile.tick();
    }

    private void tick() {
        counter++;
        if (counter % CYCLE_TICKS != 0 || level == null || level.hasNeighborSignal(worldPosition)) {
            return;
        }
        if (mixMode) {
            tryMixAndPlace();
        } else {
            tryPlaceStoredFluid();
        }
    }

    /** Режим смешивания: вода + соль превращаются в очищающую жидкость. */
    private void tryMixAndPlace() {
        FluidStack stored = tank.getFluid();
        if (tank.getFluidAmount() < FLUID_PER_OPERATION
                || stored.getFluid() != Fluids.WATER
                || bathSalts.isEmpty()
                || !(bathSalts.getItem() instanceof ItemBathSalts)) {
            return;
        }
        if (placeFluid(ModBlocks.PURIFYING_FLUID.get().defaultBlockState())) {
            bathSalts.shrink(1);
            tank.drain(FLUID_PER_OPERATION, IFluidHandler.FluidAction.EXECUTE);
            markDirtyAndSync();
        }
    }

    /** Обычный режим: выливает то, что залито в бак. */
    private void tryPlaceStoredFluid() {
        FluidStack stored = tank.getFluid();
        if (stored.isEmpty() || stored.getAmount() < FLUID_PER_OPERATION) {
            return;
        }
        BlockState target = fluidSourceState(stored.getFluid());
        if (target == null) {
            return;
        }
        if (placeFluid(target)) {
            tank.drain(FLUID_PER_OPERATION, IFluidHandler.FluidAction.EXECUTE);
            markDirtyAndSync();
        }
    }

    private boolean placeFluid(BlockState target) {
        BlockPos placePos = findPlacePos(target);
        if (placePos == null) {
            return false;
        }
        level.setBlock(placePos, target, 3);
        return true;
    }

    @Nullable
    private static BlockState fluidSourceState(Fluid fluid) {
        Fluid source = fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
        FluidState sourceState = source.defaultFluidState();
        if (sourceState.isEmpty()) {
            return null;
        }
        BlockState legacy = sourceState.createLegacyBlock();
        return legacy.isAir() ? null : legacy;
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("mix", mixMode);
        tank.writeToNBT(tag);
        if (!bathSalts.isEmpty()) {
            tag.put("BathSalts", bathSalts.save(new CompoundTag()));
        }
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        mixMode = tag.contains("mix") ? tag.getBoolean("mix")
                : (!tag.contains("MixMode") || tag.getBoolean("MixMode"));
        tank.readFromNBT(tag);
        bathSalts = tag.contains("BathSalts") ? ItemStack.of(tag.getCompound("BathSalts")) : ItemStack.EMPTY;
    }

    /**
     * Куда ставить жидкость, как в оригинале: если над спа уже стоит такая же
     * жидкость — распространяем её на соседнюю клетку, иначе занимаем клетку
     * сверху (приоритет не переставляем).
     */
    @Nullable
    private BlockPos findPlacePos(BlockState target) {
        if (level == null) {
            return null;
        }
        BlockPos above = worldPosition.above();
        if (level.getBlockState(above).getBlock() == target.getBlock()) {
            return findPlacePos(target, true);
        }
        return isValidLocation(above, false, target) ? above : null;
    }

    @Nullable
    private BlockPos findPlacePos(BlockState target, boolean mustBeAdjacent) {
        if (level == null) {
            return null;
        }
        if (!mustBeAdjacent) {
            BlockPos above = worldPosition.above();
            if (isValidLocation(above, false, target)) {
                return above;
            }
            return null;
        }
        for (int xx = -SPREAD_RADIUS; xx <= SPREAD_RADIUS; xx++) {
            for (int zz = -SPREAD_RADIUS; zz <= SPREAD_RADIUS; zz++) {
                BlockPos candidate = worldPosition.offset(xx, 1, zz);
                if (isValidLocation(candidate, true, target)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private boolean isValidLocation(BlockPos pos, boolean mustBeAdjacent, BlockState target) {
        FluidState targetFluid = target.getFluidState();
        Fluid targetType = targetFluid.getType();
        if ((targetType == Fluids.WATER || targetType == Fluids.LAVA)
                && (level != null && level.dimensionType().ultraWarm())) {
            return false;
        }
        BlockPos below = pos.below();
        if (!(level != null && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP))) {
            return false;
        }
        BlockState current = level.getBlockState(pos);
        if (!current.canBeReplaced()) {
            return false;
        }
        if (current.getBlock() == target.getBlock()) {
            FluidState currentFluid = current.getFluidState();
            if (currentFluid.isSource() && currentFluid.getType() == targetType) {
                return false;
            }
        }
        if (mustBeAdjacent) {
            for (Direction dir : DIRECTIONS) {
                BlockState neighbor = level.getBlockState(pos.relative(dir));
                if (neighbor.getBlock() == target.getBlock()) {
                    FluidState neighborFluid = neighbor.getFluidState();
                    if (neighborFluid.isSource() && neighborFluid.getType() == targetType) {
                        return true;
                    }
                }
            }
            return false;
        }
        return true;
    }

    public void toggleMix() {
        mixMode = !mixMode;
        markDirtyAndSync();
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return bathSalts.isEmpty();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return slot == 0 ? bathSalts : ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        if (slot != 0 || amount <= 0 || bathSalts.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = bathSalts.split(amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack result = bathSalts;
        bathSalts = ItemStack.EMPTY;
        return result;
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (slot == 0) {
            bathSalts = stack;
            setChanged();
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        bathSalts = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    public int[] getSlotsForFace(@NotNull Direction face) {
        return face == Direction.UP ? SLOTS_UP : SLOTS_OTHER;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, @Nullable Direction face) {
        return face != Direction.UP && slot == 0 && stack.getItem() instanceof ItemBathSalts;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction face) {
        return face != Direction.UP;
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return fluidHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }
}