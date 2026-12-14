package arcaneresearch.common.lib.warp;

/**
 * Resolved values of a single warp event roll.
 *
 * <p>The 1.12.2 warp event averages the player's warp with the warp counter,
 * caps the result at 100 and then rolls an effect strength below that value.
 * Most effects scale their duration, amplifier or summon count with the
 * averaged warp, so both numbers travel together.</p>
 *
 * @param strength   rolled effect strength ({@code eff} in 1.12.2)
 * @param warp       averaged warp used for scaling, capped at 100
 * @param normalWarp current normal warp, consumed by the clarity outcome
 */
public record WarpRoll(int strength, int warp, int normalWarp) {

    /**
     * Effect amplifier shared by most warp effects.
     *
     * @return {@code min(3, warp / 15)}
     */
    public int amplifier() {
        return Math.min(3, this.warp / 15);
    }

    /**
     * Duration scaled by warp and capped.
     *
     * @param factor multiplier applied to the warp value
     * @param cap    maximum number of ticks
     * @return {@code min(cap, factor * warp)}
     */
    public int scaledTicks(int factor, int cap) {
        return Math.min(cap, factor * this.warp);
    }
}
