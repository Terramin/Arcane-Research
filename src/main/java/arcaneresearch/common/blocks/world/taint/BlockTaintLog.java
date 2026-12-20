package arcaneresearch.common.blocks.world.taint;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModSounds;
public class BlockTaintLog extends RotatedPillarBlock implements ITaintBlock {
    public BlockTaintLog() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(3.0f, 100.0f)
                .sound(ModSounds.GORE_TYPE.getKey())
                .randomTicks());
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Y));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
    }
    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 4;
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 4;
    }
    @Override
    public void die(Level level, BlockPos pos, BlockState state) {
        if (ModBlocks.FLUX_GOO != null) {
            level.setBlockAndUpdate(pos, ModBlocks.FLUX_GOO.get().defaultBlockState());
        } else {
            level.removeBlock(pos, false);
        }
    }
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!TaintHelper.isNearTaintSeed(level, pos)) {
            die(level, pos, state);
        } else {
            TaintHelper.spreadFibres(level, pos);
        }
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!state.is(level.getBlockState(pos).getBlock())) {
            int radius = 4;
            int checkRadius = radius + 1;
            if (level.isAreaLoaded(pos, checkRadius)) {
                for (BlockPos checkPos : BlockPos.betweenClosed(
                        pos.offset(-radius, -radius, -radius),
                        pos.offset(radius, radius, radius))) {
                    BlockState checkState = level.getBlockState(checkPos);
                    if (checkState.is(net.minecraft.tags.BlockTags.LEAVES)) {
                        level.scheduleTick(checkPos.immutable(), checkState.getBlock(), 1);
                    }
                }
            }
            super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        }
    }
}
