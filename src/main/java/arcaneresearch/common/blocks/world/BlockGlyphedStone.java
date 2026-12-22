package arcaneresearch.common.blocks.world;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * TC 1.7.10 BlockEldritch meta 5: Glyphed Stone / Исписанный камень.
 * Light 12, hardness 2.0, resistance 30.0, drops knowledge fragment with XP.
 */
public class BlockGlyphedStone extends Block {
    public BlockGlyphedStone() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(2.0F, 30.0F)
                .lightLevel(s -> 12)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops());
    }

    @Override
    public int getExpDrop(BlockState state, LevelReader level, RandomSource randomSource, BlockPos pos,
                          int fortuneLevel, int silkTouchLevel) {
        return expDrop(silkTouchLevel, randomSource);
    }

    static int expDrop(int silkTouchLevel, RandomSource randomSource) {
        if (silkTouchLevel > 0) return 0;
        return 1 + randomSource.nextInt(4);
    }
}
