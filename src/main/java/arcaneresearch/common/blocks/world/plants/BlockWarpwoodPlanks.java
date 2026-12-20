package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.common.blocks.BlockTC;

public class BlockWarpwoodPlanks extends BlockTC {
    public BlockWarpwoodPlanks(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockWarpwoodPlanks createWarpwood() {
        return new BlockWarpwoodPlanks(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_BLACK)
                .strength(0.8F, 2.0F)
                .sound(BlockSoundSets.WOOD));
    }

    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }
}
