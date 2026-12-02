package arcaneresearch.common.blocks.world.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.common.blocks.BlockTC;

public class BlockWarpwoodPlanks extends BlockTC {
    public BlockWarpwoodPlanks(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockWarpwoodPlanks createWarpwood() {
        return new BlockWarpwoodPlanks(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(0.8F, 2.0F)
                .sound(SoundType.WOOD));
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
