package arcaneresearch.common.blocks.basic;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
public class BlockLogTC extends RotatedPillarBlock {
    public BlockLogTC(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Direction.Axis.Y));
    }
    public static BlockLogTC createGreatwood() {
        return new BlockLogTC(
                RegistrationId.block(Properties.of())
                        .mapColor(state -> state.getValue(AXIS) == Direction.Axis.Y ?
                                MapColor.COLOR_BROWN : MapColor.PODZOL)
                        .strength(2.0f, 5.0f)
                        .sound(BlockSoundSets.WOOD)
        );
    }
    public static BlockLogTC createSilverwood() {
        return new BlockLogTC(
                RegistrationId.block(Properties.of())
                        .mapColor(state -> state.getValue(AXIS) == Direction.Axis.Y ?
                                MapColor.QUARTZ : MapColor.WOOL)
                        .strength(2.0f, 5.0f)
                        .sound(BlockSoundSets.WOOD)
        );
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }
    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }
    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }



    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!state.is(level.getBlockState(pos).getBlock())) {
            int radius = 4;
            int checkRadius = radius + 1;
            if (level.isAreaLoaded(pos, checkRadius)) {
                for (BlockPos checkPos : BlockPos.betweenClosed(
                        pos.offset(-radius, -radius, -radius),
                        pos.offset(radius, radius, radius))) {
                    BlockState checkState = level.getBlockState(checkPos);
                    if (checkState.is(BlockTags.LEAVES)) {
                        level.scheduleTick(checkPos.immutable(), checkState.getBlock(), 1);
                    }
                }
            }
            super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        }
    }
}
