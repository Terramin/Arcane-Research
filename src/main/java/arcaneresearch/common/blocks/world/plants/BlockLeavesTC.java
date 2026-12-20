package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.api.aura.AuraHelper;
public class BlockLeavesTC extends LeavesBlock {
    private final boolean glows;
    public BlockLeavesTC(Properties properties, boolean glows) {
        super(java.util.Optional.empty(), properties);
        this.glows = glows;
    }
    public static BlockLeavesTC createGreatwood() {
        return new BlockLeavesTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.PLANT)
                .strength(0.2f)
                .randomTicks()
                .sound(BlockSoundSets.GRASS)
                .noOcclusion()
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false),
                false);
    }
    public static BlockLeavesTC createSilverwood() {
        return new BlockLeavesTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .strength(0.2f)
                .randomTicks()
                .sound(BlockSoundSets.GRASS)
                .noOcclusion()
                .lightLevel(state -> 5)
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false),
                true);
    }
    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state != null && context.getPlayer() != null) {
            return state.setValue(PERSISTENT, Boolean.TRUE);
        }
        return state;
    }
    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 60;
    }
    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 30;
    }
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (glows && AuraHelper.getVis(level, pos) < AuraHelper.getAuraBase(level, pos)) {
            AuraHelper.addVis(level, pos, 0.01f);
        }
    }
}
