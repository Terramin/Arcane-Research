package arcaneresearch.common.blocks.basic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ported from Thaumic Augmentation's BlockFortifiedGlassPane. Extends the
 * vanilla pane logic so it also connects to the ported glass blocks, which
 * plain {@link IronBarsBlock} does not know about.
 */
public class BlockFortifiedGlassPane extends IronBarsBlock {
    public BlockFortifiedGlassPane(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (connectsTo(context.getLevel().getBlockState(context.getClickedPos().relative(direction)))) {
                state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), true);
            }
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState result = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction.getAxis().isHorizontal() && connectsTo(neighborState)) {
            result = result.setValue(PROPERTY_BY_DIRECTION.get(direction), true);
        }
        return result;
    }

    private static boolean connectsTo(BlockState state) {
        return state.getBlock() instanceof BlockConnectedGlass;
    }
}
