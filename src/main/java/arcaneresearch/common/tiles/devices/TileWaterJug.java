package arcaneresearch.common.tiles.devices;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class TileWaterJug extends TileArcaneresearch {

    public static final int TANK_CAPACITY = 1000;
    private static final int SCAN_RANGE = 2;
    private static final int SCAN_SIZE = 5 * 3 * 5;

    public final class WaterTank extends FluidStacksResourceHandler {
        WaterTank() {
            super(1, TANK_CAPACITY);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.getFluid() == Fluids.WATER;
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            if (previousContents.getAmount() >= TANK_CAPACITY && getAmountAsInt(0) < TANK_CAPACITY) {
                syncTile(false);
            } else {
                setChanged();
            }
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

    public final WaterTank tank = new WaterTank();

     
    private final ResourceHandler<FluidResource> fluidHandler = new DelegatingResourceHandler<>(tank) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return false;
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int insert(FluidResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };

    private int zone = 0;
    private int counter = 0;
    private final List<Integer> handlers = new ArrayList<>();
    private final BitSet handlerSet = new BitSet(SCAN_SIZE);

    private int visualZone = 0;
    private int visualCounter = 0;

    public TileWaterJug(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWaterJug(BlockPos pos, BlockState state) {
        this(ModBlockEntities.WATER_JUG.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileWaterJug tile) {
        tile.counter++;
        if (tile.counter % 5 != 0) {
            return;
        }
        tile.zone++;
        int scanX = (tile.zone / 5) % 5;
        int scanY = (tile.zone / 5 / 5) % 3;
        int scanZ = tile.zone % 5;
        BlockPos scanPos = pos.offset(scanX - SCAN_RANGE, scanY - 1, scanZ - SCAN_RANGE);
        if (!tile.handlerSet.get(tile.zone) && tile.isValidFluidTarget(level, scanPos)) {
            tile.handlerSet.set(tile.zone);
            tile.handlers.add(tile.zone);
            tile.setChanged();
        }

        int handlerIndex = 0;
        while (handlerIndex < tile.handlers.size() && tile.tank.getFluidAmount() >= 25) {
            int handlerZone = tile.handlers.get(handlerIndex);
            int hx = (handlerZone / 5) % 5;
            int hy = (handlerZone / 5 / 5) % 3;
            int hz = handlerZone % 5;
            BlockPos handlerPos = pos.offset(hx - SCAN_RANGE, hy - 1, hz - SCAN_RANGE);
            if (!tile.tryFillTarget(level, handlerPos, handlerZone)) {
                tile.handlerSet.clear(handlerZone);
                tile.handlers.remove(handlerIndex);
                tile.setChanged();
                continue;
            }
            handlerIndex++;
        }

        if (tile.tank.getFluidAmount() < TANK_CAPACITY) {
            float visNeeded = (TANK_CAPACITY - tile.tank.getFluidAmount()) / 1000.0f;
            if (visNeeded > 0.1f) {
                visNeeded = 0.1f;
            }
            float visDrained = AuraHelper.drainVis(level, pos, visNeeded, false);
            int waterGenerated = (int) (1000.0f * visDrained);
            if (waterGenerated > 0) {
                tile.tank.fill(new FluidStack(Fluids.WATER, waterGenerated));
                tile.setChanged();
                if (tile.tank.getFluidAmount() >= TANK_CAPACITY) {
                    tile.syncTile(false);
                }
            }
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileWaterJug tile) {
        tile.counter++;
        if (tile.visualCounter > 0) {
            if (tile.visualCounter % 5 == 0) {
                int vx = (tile.visualZone / 5) % 5;
                int vy = (tile.visualZone / 5 / 5) % 3;
                int vz = tile.visualZone % 5;
                FXDispatcher.INSTANCE.waterTrailFx(pos,
                        pos.offset(vx - 2, vy - 1, vz - 2), tile.counter, 0x2870DA, 0.1f);
            }
            tile.visualCounter--;
        }
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tank.writeToNBT(tag);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        tank.readFromNBT(tag);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        handlers.clear();
        handlerSet.clear();
        if (tag.contains("handlers")) {
            int[] arr = tag.getIntArray("handlers").orElse(new int[0]);
            for (int h : arr) {
                if (h >= 0 && h < SCAN_SIZE) {
                    handlers.add(h);
                    handlerSet.set(h);
                }
            }
        }
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        int size = handlers.size();
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = handlers.get(i);
        }
        tag.putIntArray("handlers", arr);
    }

    private boolean isValidFluidTarget(Level level, BlockPos targetPos) {
        BlockState targetState = level.getBlockState(targetPos);
        if (targetState.is(Blocks.CAULDRON) || targetState.is(Blocks.WATER_CAULDRON)) {
            return true;
        }
        return level.getCapability(Capabilities.Fluid.BLOCK, targetPos, Direction.UP) != null;
    }

    private boolean tryFillTarget(Level level, BlockPos targetPos, int zoneId) {
        BlockState targetState = level.getBlockState(targetPos);
        if (targetState.is(Blocks.CAULDRON)) {
            if (tank.getFluidAmount() >= 333) {
                level.setBlock(targetPos, Blocks.WATER_CAULDRON.defaultBlockState()
                        .setValue(LayeredCauldronBlock.LEVEL, 1), 2);
                tank.drain(333);
                level.blockEvent(worldPosition, getBlockState().getBlock(), 1, zoneId);
                markDirtyAndSync();
            }
            return true;
        }
        if (targetState.is(Blocks.WATER_CAULDRON)) {
            int currentLevel = targetState.getValue(LayeredCauldronBlock.LEVEL);
            if (currentLevel < 3 && tank.getFluidAmount() >= 333) {
                level.setBlock(targetPos, targetState.setValue(LayeredCauldronBlock.LEVEL, currentLevel + 1), 2);
                tank.drain(333);
                level.blockEvent(worldPosition, getBlockState().getBlock(), 1, zoneId);
                markDirtyAndSync();
            }
            return true;
        }
        ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, targetPos, Direction.UP);
        if (handler != null) {
            int filled;
            try (Transaction tx = Transaction.openRoot()) {
                filled = handler.insert(FluidResource.of(new FluidStack(Fluids.WATER, 25)), 25, tx);
                tx.commit();
            }
            if (filled > 0) {
                tank.drain(filled);
                level.blockEvent(worldPosition, getBlockState().getBlock(), 1, zoneId);
                markDirtyAndSync();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 1) {
            if (level != null && level.isClientSide()) {
                visualZone = param;
                visualCounter = 5;
            }
            return true;
        }
        return super.triggerEvent(id, param);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T getCapability(BlockCapability<T, Direction> cap, @Nullable Direction side) {
        if (side == Direction.UP && cap == Capabilities.Fluid.BLOCK) {
            return (T) fluidHandler;
        }
        return null;
    }

    public int getWaterLevel() {
        return tank.getFluidAmount();
    }

    public boolean isFull() {
        return tank.getFluidAmount() >= TANK_CAPACITY;
    }

}