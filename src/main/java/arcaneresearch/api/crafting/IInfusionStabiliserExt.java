package arcaneresearch.api.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IInfusionStabiliserExt extends IInfusionStabiliser {
    float getStabilizationAmount(Level level, BlockPos pos);

    default boolean hasSymmetryPenalty(Level level, BlockPos pos1, BlockPos pos2) {
        return false;
    }

    // TODO: Takes one pos while hasSymmetryPenalty takes the pair, and TileInfusionMatrix queries it only
    //  for pos1, so asymmetric implementations give order-dependent results. Accept both positions.
    default float getSymmetryPenalty(Level level, BlockPos pos) {
        return 0;
    }
}
