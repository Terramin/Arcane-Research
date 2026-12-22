package arcaneresearch.common.tiles.devices;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Pure helpers for the mirror's buffered output list.
 *
 * <p>They live outside the block entity so they can be unit-tested in a plain
 * JVM: touching {@link TileMirror} would initialize {@code BlockEntity} and
 * with it the game registries.</p>
 */
public final class MirrorBufferRules {

    private MirrorBufferRules() {
    }

    /**
     * Decodes a list entry by entry. A corrupted entry is skipped and never
     * discards the entries around it (the 1.20.1 behaviour).
     *
     * @param entries serialized entries
     * @param decoder per-entry decoder
     * @param keep    filter applied to each successfully decoded entry
     * @return the surviving entries, in their original order
     */
    public static <T> List<T> decodeEach(ListTag entries, Function<CompoundTag, T> decoder, Predicate<T> keep) {
        List<T> decoded = new ArrayList<>(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            T value;
            try {
                value = decoder.apply(entries.getCompound(i));
            } catch (RuntimeException corrupted) {
                continue;
            }
            if (keep.test(value)) {
                decoded.add(value);
            }
        }
        return decoded;
    }
}
