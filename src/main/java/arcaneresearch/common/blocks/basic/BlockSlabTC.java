package arcaneresearch.common.blocks.basic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
public class BlockSlabTC extends SlabBlock {
    private final boolean wood;
    public BlockSlabTC(Properties properties, boolean wood) {
        super(properties);
        this.wood = wood;
    }
    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return wood ? 20 : super.getBurnOdds(state, level, pos, direction);
    }
    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return wood ? 5 : super.getIgniteOdds(state, level, pos, direction);
    }
}
