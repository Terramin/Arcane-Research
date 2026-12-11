package arcaneresearch.common.blocks.devices;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import arcaneresearch.common.tiles.devices.TileRiftMonitor;
import arcaneresearch.init.ModBlockEntities;
import javax.annotation.Nullable;

/**
 * Extradimensional Monitor: watches a nearby flux rift and displays its size or
 * stability as a hologram. Sneak-clicking retargets it, a normal click switches
 * between the size and stability modes.
 */
public class BlockRiftMonitor extends Block implements EntityBlock {
    public BlockRiftMonitor() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.0f, 10.0f)
                .sound(SoundType.METAL)
                .noOcclusion());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileRiftMonitor monitor) {
            return monitor.getComparatorOutput();
        }
        return 0;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileRiftMonitor monitor) {
            if (player.isShiftKeyDown()) {
                monitor.cycleTarget();
            } else {
                monitor.cycleMode();
            }
            return InteractionResult.CONSUME;
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileRiftMonitor(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (type == ModBlockEntities.RIFT_MONITOR.get()) {
            if (level.isClientSide) {
                return (lvl, pos, st, be) -> TileRiftMonitor.clientTick(lvl, pos, st, (TileRiftMonitor) be);
            }
            return (lvl, pos, st, be) -> TileRiftMonitor.serverTick(lvl, pos, st, (TileRiftMonitor) be);
        }
        return null;
    }
}
