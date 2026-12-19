package arcaneresearch.common.fluids;

import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * Finite liquid aspect fluid.
 *
 * <p>The fluid itself is inert: {@link arcaneresearch.common.blocks.misc.BlockLiquidAspect}
 * owns the cellular-automata flow so that the aspect type can travel with the
 * block state. The fluid only supplies the render state, the height of the
 * current amount and the fluid properties used for tinting.</p>
 */
public class LiquidAspectFluid extends BaseFlowingFluid {

    /** Ticks between flow updates, matching the block's flow tick rate. */
    public static final int TICK_DELAY = 10;

    /** Aspects stored in the current block, 1..{@link LiquidAspectRules#BLOCK_CAPACITY}. */
    public static final IntegerProperty AMOUNT =
            IntegerProperty.create("amount", 1, LiquidAspectRules.BLOCK_CAPACITY);

    public LiquidAspectFluid(Fluid.Properties properties) {
        super(properties, null);
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        super.createFluidStateDefinition(builder);
        builder.add(AMOUNT);
    }

    @Override
    protected FluidState makeDefaultState(FluidState state) {
        return super.makeDefaultState(state).setValue(AMOUNT, LiquidAspectRules.BLOCK_CAPACITY);
    }

    @Override
    public int getAmount(FluidState state) {
        return state.getValue(AMOUNT);
    }

    @Override
    public float getOwnHeight(FluidState state) {
        return getAmount(state) / (float) LiquidAspectRules.BLOCK_CAPACITY;
    }

    /** The block owns the flow, so the fluid never spreads by itself. */
    @Override
    protected void spread(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
    }

    @Override
    public void tick(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                                        FluidState other, Direction direction) {
        return false;
    }

    /** No loot: the aspect is handled by the block itself. */
    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return TICK_DELAY;
    }

    /** Entity motion scale of the 1.20.1 fluid type (0.014, the default). */
    @Override
    public double getFlowScale(Level level) {
        return 0.014;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0f;
    }
}
