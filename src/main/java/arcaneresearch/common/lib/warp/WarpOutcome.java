package arcaneresearch.common.lib.warp;

import net.minecraft.world.entity.player.Player;

/**
 * One possible result of a warp event.
 *
 * <p>Outcomes are looked up by effect strength in a {@link WarpOutcomeTable}
 * and applied on the server thread.</p>
 */
@FunctionalInterface
public interface WarpOutcome {

    /**
     * Applies this outcome.
     *
     * @param player server-side player the event happened to
     * @param roll   resolved roll values used for scaling
     */
    void apply(Player player, WarpRoll roll);
}
