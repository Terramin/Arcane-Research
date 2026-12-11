package arcaneresearch.common.blocks.devices;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.common.tiles.devices.TileRiftMoverInput;
import arcaneresearch.init.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

/** Metaspatial Accumulator: pulls a nearby flux rift into the jar below. */
public class BlockRiftMoverInput extends BlockRiftMover {
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileRiftMoverInput(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (type != ModBlockEntities.RIFT_MOVER_INPUT.get()) {
            return null;
        }
        if (level.isClientSide) {
            return (lvl, pos, st, be) -> TileRiftMoverInput.clientTick(lvl, pos, st, (TileRiftMoverInput) be);
        }
        return (lvl, pos, st, be) -> TileRiftMoverInput.serverTick(lvl, pos, st, (TileRiftMoverInput) be);
    }
}
