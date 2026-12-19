package arcaneresearch.common.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * Flux goo fluid, matching the original {@code FluidFluxGoo} (density 8, viscosity 6000).
 * The flux goo block owns the finite cellular-automata flow, so this fluid is inert.
 */
public class FluxGooFluid extends BaseFlowingFluid {

    /** Ticks between flow updates, matching the block's flow tick rate. */
    public static final int TICK_DELAY = 20;

    public FluxGooFluid(Fluid.Properties properties) {
        super(properties, null);
    }

    /** The flux goo block runs the finite-fluid algorithm itself, so the fluid must not spread. */
    @Override
    protected void spread(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
    }

    @Override
    public void tick(ServerLevel level, BlockPos pos, BlockState state, FluidState fluidState) {
    }

    /**
     * The original compared fluid densities. Density no longer exists in 26.4 fluid
     * properties, so goo simply refuses to be replaced by another fluid; touching
     * fluids still evaporate the goo from its own tick.
     */
    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                                        FluidState other, Direction direction) {
        return false;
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
