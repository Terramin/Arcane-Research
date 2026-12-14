package arcaneresearch.api.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

@Deprecated
public interface IInfusionStabiliser {
    boolean canStabaliseInfusion(Level level, BlockPos pos);

    /** Correctly spelled delegate for {@link #canStabaliseInfusion(Level, BlockPos)}. */
    default boolean canStabiliseInfusion(Level level, BlockPos pos) {
        return canStabaliseInfusion(level, pos);
    }
}
