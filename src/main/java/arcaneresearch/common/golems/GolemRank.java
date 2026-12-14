package arcaneresearch.common.golems;

import arcaneresearch.api.golems.IGolemProperties;

/**
 * Rank progression of smart golems.
 */
public final class GolemRank {

    public static final int MAX_RANK = 10;
    public static final int XP_MULTIPLIER = 1000;

    private GolemRank() {
    }

    public record Result(int remainingXp, boolean leveled) {
    }

    /** XP needed to go from {@code rank} to {@code rank + 1}. */
    public static int xpForNextRank(int rank) {
        return (rank + 1) * (rank + 1) * XP_MULTIPLIER;
    }

    /**
     * Applies gained XP, possibly leveling several ranks at once, and writes the new rank into
     * {@code props} when at least one rank was gained.
     */
    public static Result apply(IGolemProperties props, int currentXp, int gained) {
        int rank = props.getRank();
        if (rank >= MAX_RANK || gained <= 0) {
            return new Result(currentXp, false);
        }
        int xp = currentXp + gained;
        boolean leveled = false;
        while (rank < MAX_RANK) {
            int needed = xpForNextRank(rank);
            if (xp < needed) {
                break;
            }
            xp -= needed;
            rank++;
            leveled = true;
        }
        if (leveled) {
            props.setRank(rank);
        }
        return new Result(xp, leveled);
    }
}
