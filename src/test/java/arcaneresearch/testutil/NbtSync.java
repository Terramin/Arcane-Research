package arcaneresearch.testutil;

import arcaneresearch.common.tiles.TileArcaneresearch;
import net.minecraft.nbt.CompoundTag;

/**
 * NBT round-trip helpers for block entity unit tests.
 *
 * <p>1.20.1 saves block entities through {@code saveAdditional} /
 * {@code load}; the {@code TagValueOutput} pipeline used by the 26.4 branch
 * does not exist here.</p>
 */
public final class NbtSync {

    private NbtSync() {
    }

    public static CompoundTag save(TileArcaneresearch tile) {
        return tile.saveWithoutMetadata();
    }

    public static void load(TileArcaneresearch tile, CompoundTag tag) {
        tile.load(tag);
    }
}
