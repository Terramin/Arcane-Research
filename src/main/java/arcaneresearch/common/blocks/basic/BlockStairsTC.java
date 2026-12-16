package arcaneresearch.common.blocks.basic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Supplier;
public class BlockStairsTC extends StairBlock {
    private final boolean wood;
    public BlockStairsTC(Supplier<BlockState> baseState, Properties properties, boolean wood) {
        super(baseState.get(), properties);
        this.wood = wood;
    }
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return wood ? 20 : 0;
    }
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return wood ? 5 : 0;
    }
}
