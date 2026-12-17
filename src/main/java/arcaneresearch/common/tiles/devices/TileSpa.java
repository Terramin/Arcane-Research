package arcaneresearch.common.tiles.devices;
import org.jetbrains.annotations.NotNull;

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
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;

public class TileSpa extends TileArcaneresearch implements WorldlyContainer {

     
    public static final int TANK_CAPACITY = 5000;
     
    public static final int CYCLE_TICKS = 40;
     
    public static final int FLUID_PER_OPERATION = 1000;
     
    public static final int SPREAD_RADIUS = 2;

    private static final int[] SLOTS_UP = new int[0];
    private static final int[] SLOTS_OTHER = {0};
    private static final Direction[] DIRECTIONS = Direction.values();



    public final class Tank extends FluidStacksResourceHandler {
        Tank() {
            super(1, TANK_CAPACITY);
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
            syncTile(false);
        }

        public int getFluidAmount() {
            return getAmountAsInt(0);
        }

        public int getCapacity() {
            return capacity;
        }

        public FluidStack getFluid() {
            return getResource(0).toStack(getAmountAsInt(0));
        }

        public int fill(FluidStack stack) {
            if (stack.isEmpty()) {
                return 0;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int filled = insert(FluidResource.of(stack), stack.getAmount(), tx);
                tx.commit();
                return filled;
            }
        }

        public FluidStack drain(int maxDrain) {
            FluidResource resource = getResource(0);
            if (resource.isEmpty() || maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int drained = extract(0, resource, maxDrain, tx);
                tx.commit();
                return resource.toStack(drained);
            }
        }

        public void writeToNBT(CompoundTag tag) {
            tag.store("tank", FluidStack.OPTIONAL_CODEC, getFluid());
        }

        public void readFromNBT(CompoundTag tag) {
            setFluid(tag.read("tank", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY));
        }

        public void setFluid(FluidStack stack) {
            stacks.set(0, stack);
        }
    }

    public final Tank tank = new Tank();

    public boolean mixMode = true;
    private ItemStack bathSalts = ItemStack.EMPTY;
    private int counter = 0;

    public TileSpa(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileSpa(BlockPos pos, BlockState state) {
        this(ModBlockEntities.SPA.get(), pos, state);
    }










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
            tank.drain(FLUID_PER_OPERATION);
            markDirtyAndSync();
        }
    }

     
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
            tank.drain(FLUID_PER_OPERATION);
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
        FluidState sourceState = fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid.defaultFluidState();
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
            tag.store("BathSalts", ItemStack.CODEC, bathSalts);
        }
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        mixMode = tag.contains("mix") ? tag.getBooleanOr("mix", false)
                : (!tag.contains("MixMode") || tag.getBooleanOr("MixMode", false));
        bathSalts = tag.read("BathSalts", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        tank.setFluid(input.read("tank", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY));
    }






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
                && level != null
                && level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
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

    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T getCapability(BlockCapability<T, Direction> cap, @Nullable Direction side) {
        if (cap == Capabilities.Fluid.BLOCK) {
            return (T) tank;
        }
        return null;
    }
}