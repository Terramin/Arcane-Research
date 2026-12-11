package arcaneresearch.common.blocks.devices;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.common.tiles.devices.TileRiftMoverOutput;
import arcaneresearch.init.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

/** Metaspatial Extruder: projects the rift stored in the jar below back out. */
public class BlockRiftMoverOutput extends BlockRiftMover {
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileRiftMoverOutput(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (type != ModBlockEntities.RIFT_MOVER_OUTPUT.get()) {
            return null;
        }
        if (level.isClientSide) {
            return (lvl, pos, st, be) -> TileRiftMoverOutput.clientTick(lvl, pos, st, (TileRiftMoverOutput) be);
        }
        return (lvl, pos, st, be) -> TileRiftMoverOutput.serverTick(lvl, pos, st, (TileRiftMoverOutput) be);
    }
}
