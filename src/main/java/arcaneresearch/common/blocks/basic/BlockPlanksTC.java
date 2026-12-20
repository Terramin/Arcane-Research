package arcaneresearch.common.blocks.basic;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.common.blocks.BlockTC;
public class BlockPlanksTC extends BlockTC {
    public BlockPlanksTC(Properties properties) {
        super(properties);
    }
    public static BlockPlanksTC createGreatwood() {
        return new BlockPlanksTC(
                RegistrationId.block(Properties.of())
                        .mapColor(MapColor.COLOR_BROWN)
                        .strength(2.0f, 2.0f)
                        .sound(BlockSoundSets.WOOD)
        );
    }
    public static BlockPlanksTC createSilverwood() {
        return new BlockPlanksTC(
                RegistrationId.block(Properties.of())
                        .mapColor(MapColor.QUARTZ)
                        .strength(2.0f, 2.0f)
                        .sound(BlockSoundSets.WOOD)
        );
    }
    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 20;
    }
    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }
}
