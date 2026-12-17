package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.common.world.aura.AuraHandler;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

public class TileVisGenerator extends TileArcaneresearch implements EnergyHandler {

    private static final int CAPACITY = 1000;
    private static final int MAX_EXTRACT = 20;
    private static final float VIS_PER_RECHARGE = 1.0f;
    private static final int ENERGY_PER_VIS = 1000;

    protected int energy = 0;

    @Nullable
    private BlockState cachedFacingState;
    @Nullable
    private Direction cachedFacing;

    public TileVisGenerator(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileVisGenerator(BlockPos pos, BlockState state) {
        this(ModBlockEntities.VIS_GENERATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileVisGenerator tile) {
        if (!tile.isEnabled(state)) return;
        tile.recharge();
        tile.outputEnergy();
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putInt("energy", energy);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        int loaded = tag.getIntOr("energy", 0);
        if (loaded < 0) loaded = 0;
        if (loaded > CAPACITY) loaded = CAPACITY;
        energy = loaded;
    }

     
    public int getEnergyStored() {
        return energy;
    }

     
    public int getMaxEnergyStored() {
        return CAPACITY;
    }

    @Override
    public long getAmountAsLong() {
        return energy;
    }

    @Override
    public long getCapacityAsLong() {
        return CAPACITY;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        return 0;
    }

    private void recharge() {
        if (energy > 0) return;
        if (level == null) return;
        float vis = AuraHandler.drainVis(level, worldPosition, VIS_PER_RECHARGE, false);
        if (vis <= 0) return;
        energy = (int) (vis * ENERGY_PER_VIS);
        markDirtyAndSync();
    }

    private void outputEnergy() {
        if (energy <= 0) return;
        if (level == null) return;
        Direction facing = getFacing();
        BlockPos targetPos = worldPosition.relative(facing);
        EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, targetPos, facing.getOpposite());
        if (handler == null) return;
        int toExtract = Math.min(energy, MAX_EXTRACT);
        int accepted;
        try (Transaction tx = Transaction.openRoot()) {
            accepted = handler.insert(toExtract, tx);
            tx.commit();
        }
        if (accepted > 0) {
            energy -= accepted;
            if (energy == 0) markDirtyAndSync();
            else setChanged();
        }
    }

    public Direction getFacing() {
        BlockState state = getBlockState();
        Direction cached = cachedFacing;
        if (state != cachedFacingState || cached == null) {
            cached = state.hasProperty(BlockStateProperties.FACING)
                    ? state.getValue(BlockStateProperties.FACING)
                    : Direction.NORTH;
            cachedFacingState = state;
            cachedFacing = cached;
        }
        return cached;
    }

    private boolean isEnabled(BlockState state) {
        if (state.hasProperty(BlockStateProperties.ENABLED)) {
            return state.getValue(BlockStateProperties.ENABLED);
        }
        return true;
    }

}