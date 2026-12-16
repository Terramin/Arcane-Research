package arcaneresearch.common.blocks.basic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;





public abstract class BlockConnectedGlass extends TransparentBlock {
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
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                  Direction direction, BlockPos neighborPos, BlockState neighborState,
                                  RandomSource random) {
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random)
                .setValue(connection(direction), neighborState.is(this));
    }
}
