package arcaneresearch.common.lib.liquid;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.blocks.misc.BlockLiquidAspect;
import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.Nullable;









public final class LiquidAspectHelper {

    private static final Direction[] HORIZONTALS = {
            Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH
    };

    private LiquidAspectHelper() {
    }

     
    @Nullable
    public static Aspect getAspect(BlockGetter level, BlockPos pos) {
        return LiquidAspectState.getAspect(level.getBlockState(pos));
    }

     
    public static int getAmount(BlockGetter level, BlockPos pos) {
        return LiquidAspectState.getAmount(level.getBlockState(pos));
    }





    public static void place(Level level, BlockPos pos, @Nullable Aspect aspect, int amount) {
        if (aspect == null || amount <= 0) {
            return;
        }
        BlockState state = ModBlocks.LIQUID_ASPECT.get().defaultBlockState();
        state = LiquidAspectState.withAmount(state, amount);
        state = LiquidAspectState.withAspect(state, aspect);
        level.setBlock(pos, state, 3);
    }







    public static int drain(Level level, BlockPos pos, BlockState state, int amount) {
        int current = LiquidAspectState.getAmount(state);
        int taken = Math.min(current, Math.max(0, amount));
        if (taken <= 0) {
            return 0;
        }
        int left = current - taken;
        if (left <= 0) {
            level.removeBlock(pos, false);
        } else {

            level.setBlock(pos, LiquidAspectState.withAmount(state, left), 3);
        }
        return taken;
    }






    public static int fill(Level level, BlockPos pos, BlockState state, Aspect aspect, int amount) {
        if (aspect == null || amount <= 0) {
            return 0;
        }
        Aspect current = LiquidAspectState.getAspect(state);
        if (current == null || !current.equals(aspect)) {
            return 0;
        }
        int currentAmount = LiquidAspectState.getAmount(state);
        int filled = Math.min(LiquidAspectRules.BLOCK_CAPACITY - currentAmount, amount);
        if (filled <= 0) {
            return 0;
        }



        level.setBlock(pos, LiquidAspectState.withAmount(state, currentAmount + filled), 3);
        level.scheduleTick(pos, state.getBlock(), BlockLiquidAspect.TICK_RATE);
        return filled;
    }








    public static boolean touchesForeignFluid(BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos offset = pos.relative(direction);
            FluidState fluid = level.getFluidState(offset);
            if (fluid.isEmpty()) {
                continue;
            }
            if (level.getBlockState(offset).getBlock() instanceof BlockLiquidAspect) {
                continue;
            }
            return true;
        }
        return false;
    }












    public static boolean tryMix(Level level, BlockPos pos, BlockState state) {
        Aspect aspect = LiquidAspectState.getAspect(state);
        if (aspect == null) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            BlockPos otherPos = pos.relative(direction);
            BlockState other = level.getBlockState(otherPos);
            if (!(other.getBlock() instanceof BlockLiquidAspect)) {
                continue;
            }
            Aspect otherAspect = LiquidAspectState.getAspect(other);
            if (otherAspect == null || otherAspect.equals(aspect)) {
                continue;
            }
            Aspect combined = AspectHelper.getCombinationResult(aspect, otherAspect);
            if (combined == null || combined.equals(aspect) || combined.equals(otherAspect)) {
                continue;
            }
            LiquidAspectRules.Mix split = LiquidAspectRules.mixAmounts(
                    LiquidAspectState.getAmount(state), LiquidAspectState.getAmount(other));
            level.setBlock(pos, mixedState(state, combined, split.first()), 3);
            level.setBlock(otherPos, mixedState(other, combined, split.second()), 3);

            level.scheduleTick(pos, state.getBlock(), BlockLiquidAspect.TICK_RATE);
            level.scheduleTick(otherPos, other.getBlock(), BlockLiquidAspect.TICK_RATE);
            return true;
        }
        return false;
    }

    private static BlockState mixedState(BlockState state, Aspect aspect, int amount) {
        return LiquidAspectState.withAmount(LiquidAspectState.withAspect(state, aspect), amount);
    }






    public static int evaporateIntoAura(Level level, BlockPos pos, BlockState state) {
        int amount = LiquidAspectState.getAmount(state);
        if (amount > 0) {
            AuraHelper.polluteAura(level, pos, amount, true);
        }
        level.removeBlock(pos, false);
        return amount;
    }





    public static void updateFlowing(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockLiquidAspect)) {
            return;
        }
        boolean flowing = computeFlowing(level, pos);
        if (LiquidAspectState.isFlowing(state) != flowing) {
            level.setBlock(pos, LiquidAspectState.withFlowing(state, flowing), 2);
        }
    }




    public static boolean computeFlowing(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockLiquidAspect)) {
            return false;
        }
        int amount = LiquidAspectState.getAmount(state);
        if (amount <= 1) {
            return false;
        }
        Aspect aspect = LiquidAspectState.getAspect(state);
        if (aspect == null) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below.isAir() || (below.getBlock() != state.getBlock() && below.canBeReplaced())) {
            return true;
        }
        if (below.getBlock() == state.getBlock() && aspect.equals(LiquidAspectState.getAspect(below))
                && LiquidAspectState.getAmount(below) < amount) {
            return true;
        }
        for (Direction side : HORIZONTALS) {
            BlockState other = level.getBlockState(pos.relative(side));
            if (other.getBlock() == state.getBlock()) {
                if (aspect.equals(LiquidAspectState.getAspect(other))
                        && LiquidAspectState.getAmount(other) < amount - 1) {
                    return true;
                }
            } else if (other.isAir() || other.canBeReplaced()) {
                return true;
            }
        }
        return false;
    }
}
