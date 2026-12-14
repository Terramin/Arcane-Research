package arcaneresearch.common.blocks.basic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Shared base for the ported Thaumic Augmentation glass. One connection
 * property per direction drives the connected frame borders.
 */
public abstract class BlockConnectedGlass extends AbstractGlassBlock {
    private static final BooleanProperty[] CONNECTIONS = new BooleanProperty[Direction.values().length];

    static {
        for (Direction direction : Direction.values()) {
            CONNECTIONS[direction.ordinal()] = BooleanProperty.create(direction.getName());
        }
    }

    protected BlockConnectedGlass(BlockBehaviour.Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any();
        for (Direction direction : Direction.values()) {
            state = state.setValue(connection(direction), false);
        }
        this.registerDefaultState(state);
    }

    public static BooleanProperty connection(Direction direction) {
        return CONNECTIONS[direction.ordinal()];
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Direction direction : Direction.values()) {
            builder.add(connection(direction));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(connection(direction),
                    context.getLevel().getBlockState(context.getClickedPos().relative(direction)).is(this));
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos)
                .setValue(connection(direction), neighborState.is(this));
    }
}
