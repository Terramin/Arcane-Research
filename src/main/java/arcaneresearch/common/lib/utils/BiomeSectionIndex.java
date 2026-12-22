package arcaneresearch.common.lib.utils;

/**
 * Coordinate math for the 4x4x4 quart biome cells used by 1.20.1 chunk sections.
 * Kept free of Minecraft classes so it can be unit tested without bootstrapping the game.
 */
public final class BiomeSectionIndex {

    private BiomeSectionIndex() {
    }

    /**
     * Index of a block inside one axis of a section's biome container: 16 blocks map to 4 quart cells.
     * Identical to {@code QuartPos.fromBlock(blockCoord) & 3}.
     */
    public static int quartIndex(int blockCoord) {
        return (blockCoord & 15) >> 2;
    }
}
