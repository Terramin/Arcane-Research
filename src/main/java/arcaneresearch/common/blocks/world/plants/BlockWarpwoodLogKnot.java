package arcaneresearch.common.blocks.world.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public class BlockWarpwoodLogKnot extends BlockWarpwoodLog {
    public BlockWarpwoodLogKnot(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockWarpwoodLogKnot createWarpwoodKnot() {
        return new BlockWarpwoodLogKnot(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(25.0F, 5.0F)
                .sound(net.minecraft.world.level.block.SoundType.WOOD));
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }
}
