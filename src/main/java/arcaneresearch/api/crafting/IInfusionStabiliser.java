package arcaneresearch.api.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Legacy infusion stabilizer hook.
 * <p>
 * The current extension point is {@link IInfusionStabiliserExt} (for a custom amount) or this
 * interface's {@link #canStabaliseInfusion(Level, BlockPos)} for the default amount; the misspelled
 * method is kept as the abstract one for source compatibility.
 *
 * @deprecated implement {@link IInfusionStabiliserExt} when a custom amount is needed.
 */
@Deprecated
public interface IInfusionStabiliser {
    boolean canStabaliseInfusion(Level level, BlockPos pos);

    /** Correctly spelled delegate for {@link #canStabaliseInfusion(Level, BlockPos)}. */
    default boolean canStabiliseInfusion(Level level, BlockPos pos) {
        return canStabaliseInfusion(level, pos);
    }
}
