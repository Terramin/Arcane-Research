package arcaneresearch.common.fluids;

import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import arcaneresearch.init.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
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
import net.minecraftforge.fluids.FluidType;

/**
 * Finite liquid aspect fluid.
 *
 * <p>The fluid itself is inert: {@link arcaneresearch.common.blocks.misc.BlockLiquidAspect}
 * owns the cellular-automata flow so that the aspect type can travel with the
 * block entity. The fluid only supplies the render state, the height of the
 * current amount and the fluid type used for tinting.</p>
 */
public abstract class LiquidAspectFluid extends FlowingFluid {

    /** Aspects stored in the current block, 1..10. */
    public static final IntegerProperty AMOUNT =
            IntegerProperty.create("amount", 1, LiquidAspectRules.BLOCK_CAPACITY);

    @Override
    public Fluid getFlowing() {
        return ModFluids.LIQUID_ASPECT_FLOWING.get();
    }

    @Override
    public Fluid getSource() {
        return ModFluids.LIQUID_ASPECT.get();
    }

    @Override
    public FluidType getFluidType() {
        return ModFluids.LIQUID_ASPECT_TYPE.get();
    }

    @Override
    public boolean isSame(Fluid fluid) {
        // Source and flowing states are the same liquid for rendering and
        // for the height/flow calculations.
        return fluid instanceof LiquidAspectFluid;
    }

    @Override
    public Item getBucket() {
        // The custom bucket stores aspect and amount in NBT; vanilla buckets
        // cannot represent it.
        return Items.AIR;
    }

    @Override
    protected boolean canConvertToSource(Level level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        // No loot: the aspect is handled by the block itself.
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
                                        Fluid fluidIn, Direction direction) {
        return false;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        // The liquid aspect block owns placement; never restore a block from
        // the fluid state when the block is removed.
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        // FALLING is read by FlowingFluid#getFlow during fluid rendering even
        // though the block owns the actual flow. Keep it defined (always
        // false) instead of letting the inherited code crash on getValue.
        builder.add(AMOUNT, FALLING);
    }

    @Override
    public int getAmount(FluidState state) {
        return state.getValue(AMOUNT);
    }

    @Override
    public float getOwnHeight(FluidState state) {
        return getAmount(state) / (float) LiquidAspectRules.BLOCK_CAPACITY;
    }

    /** The fluid never spreads by itself. */
    @Override
    protected void spread(Level level, BlockPos pos, FluidState state) {
    }

    @Override
    public void tick(Level level, BlockPos pos, FluidState state) {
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
