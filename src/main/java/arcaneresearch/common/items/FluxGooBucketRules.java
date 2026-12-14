package arcaneresearch.common.items;

/**
 * Pure transfer rules for the flux goo bucket. Flux goo is a finite fluid, so
 * amounts are quanta (8 per full block) instead of millibuckets.
 *
 * <p>Kept free of Minecraft types so the rules can be unit-tested without
 * bootstrapping the game (see TESTING.md).</p>
 */
public final class FluxGooBucketRules {

    private FluxGooBucketRules() {
    }

    /**
     * Quanta the bucket takes from a goo block: as much as fits into the
     * bucket, but never more than the block holds.
     *
     * @return 0 when the bucket is full or the block is empty
     */
    public static int amountToCollect(int bucket, int block, int capacity) {
        if (bucket >= capacity || block <= 0) {
            return 0;
        }
        return Math.min(capacity - bucket, block);
    }

    /**
     * Quanta the bucket pours back into a goo block: as much as the block can
     * take, but never more than the bucket holds.
     *
     * @return 0 when the bucket is empty or the block is full
     */
    public static int amountToPour(int bucket, int block, int capacity) {
        if (bucket <= 0 || block >= capacity) {
            return 0;
        }
        return Math.min(bucket, capacity - block);
    }

    /**
     * Plans one click. By default collecting has priority; with
     * {@code pourFirst} (shift) pouring is tried first instead, falling back
     * to collecting when there is nothing to pour.
     */
    public static Transfer planTransfer(int bucket, int block, int capacity, boolean pourFirst) {
        if (pourFirst) {
            int pour = amountToPour(bucket, block, capacity);
            return pour > 0 ? new Transfer(0, pour)
                    : new Transfer(amountToCollect(bucket, block, capacity), 0);
        }
        int collect = amountToCollect(bucket, block, capacity);
        return collect > 0 ? new Transfer(collect, 0)
                : new Transfer(0, amountToPour(bucket, block, capacity));
    }

    /** Amounts moved by one click; exactly one field is non-zero unless nothing moves. */
    public record Transfer(int collected, int poured) {
        public boolean isEmpty() {
            return collected == 0 && poured == 0;
        }
    }
}
