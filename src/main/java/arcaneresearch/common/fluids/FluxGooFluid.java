package arcaneresearch.common.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.FluidType;
import arcaneresearch.init.ModFluids;

/**
 * Flux goo fluid, matching the original {@code FluidFluxGoo} (density 8, viscosity 6000).
 * The flux goo block owns the finite cellular-automata flow, so this fluid is inert.
 */
public abstract class FluxGooFluid extends FlowingFluid {
    @Override
    public Fluid getFlowing() {
        return ModFluids.FLUX_GOO_FLOWING.get();
    }

    @Override
    public Fluid getSource() {
        return ModFluids.FLUX_GOO.get();
    }

    @Override
    public FluidType getFluidType() {
        return ModFluids.FLUX_GOO_TYPE.get();
    }

    @Override
    public Item getBucket() {
        return Items.AIR;
    }

    @Override
    protected boolean canConvertToSource(Level level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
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
        return 20;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0f;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluidIn,
                                        Direction direction) {
        return fluidIn.getFluidType().getDensity() > getFluidType().getDensity();
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        // Flux goo must not be restored when its block is removed. Vanilla
        // Level#removeBlock replaces a block with its fluid's legacy block,
        // which made broken goo reappear instantly. The goo block owns all
        // placement itself, so the fluid's legacy form is air.
        return Blocks.AIR.defaultBlockState();
    }

    /** The flux goo block runs the finite-fluid algorithm itself, so the fluid must not spread. */
    @Override
    protected void spread(Level level, BlockPos pos, FluidState state) {
    }

    @Override
    public void tick(Level level, BlockPos pos, FluidState state) {
    }

    public static class Source extends FluxGooFluid {
        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }

    public static class Flowing extends FluxGooFluid {
        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }
}
