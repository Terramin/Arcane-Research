package arcaneresearch.common.fluids;

import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;









public abstract class LiquidAspectFluid extends FlowingFluid {


    public static final IntegerProperty AMOUNT =
            IntegerProperty.create("amount", 1, LiquidAspectRules.BLOCK_CAPACITY);

    protected LiquidAspectFluid() {
        super(Fluid.Properties.of().explosionResistance(100.0f));
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {

    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 4;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return 1;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return 10;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0f;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                                        FluidState other, Direction direction) {
        return false;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {


        return Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {


        super.createFluidStateDefinition(builder);
        builder.add(AMOUNT);
    }

    @Override
    public int getAmount(FluidState state) {
        return state.getValue(AMOUNT);
    }

    @Override
    public float getOwnHeight(FluidState state) {
        return getAmount(state) / (float) LiquidAspectRules.BLOCK_CAPACITY;
    }


    @Override
    protected void spread(ServerLevel level, BlockPos pos, BlockState blockState, FluidState fluidState) {
    }

    @Override
    public void tick(ServerLevel level, BlockPos pos, BlockState blockState, FluidState fluidState) {
    }

    public static class Source extends LiquidAspectFluid {
        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }

    public static class Flowing extends LiquidAspectFluid {
        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }
}
