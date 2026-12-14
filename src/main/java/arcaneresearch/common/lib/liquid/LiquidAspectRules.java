package arcaneresearch.common.lib.liquid;

/**
 * Pure rules for the liquid aspect bucket and its world blocks.
 *
 * <p>One bucket carries 20 aspects and one block holds 20 (one height level
 * per aspect), so a full bucket fills exactly one block. The rules are kept
 * free of Minecraft types so they can be unit-tested without bootstrapping the
 * game (see TESTING.md).</p>
 */
public final class LiquidAspectRules {

    /** Aspects a full liquid aspect block holds (20 height levels). */
    public static final int BLOCK_CAPACITY = 20;
    /** Aspects a full liquid aspect bucket carries. */
    public static final int BUCKET_CAPACITY = 20;
    /** Ticks between two evaporated aspects. */
    public static final int EVAPORATION_TICKS = 7200;

    private LiquidAspectRules() {
    }

    /** @return how many full blocks one full bucket can fill */
    public static int blocksPerBucket() {
        return BUCKET_CAPACITY / BLOCK_CAPACITY;
    }

    /**
     * Aspects the bucket takes from a block: as much as fits into the bucket,
     * but never more than the block holds.
     *
     * @return 0 when the bucket is full or the block is empty
     */
    public static int amountToCollect(int bucket, int block) {
        if (bucket >= BUCKET_CAPACITY || block <= 0) {
            return 0;
        }
        return Math.min(BUCKET_CAPACITY - bucket, block);
    }

    /**
     * Aspects the bucket pours into a block: as much as the block can take,
     * but never more than the bucket holds.
     *
     * @return 0 when the bucket is empty or the block is full
     */
    public static int amountToPour(int bucket, int block) {
        if (bucket <= 0 || block >= BLOCK_CAPACITY) {
            return 0;
        }
        return Math.min(bucket, BLOCK_CAPACITY - block);
    }

    /**
     * Plans one click. By default collecting has priority; with
     * {@code pourFirst} (shift) pouring is tried first instead, falling back
     * to collecting when there is nothing to pour.
     */
    public static Transfer planTransfer(int bucket, int block, boolean pourFirst) {
        if (pourFirst) {
            int pour = amountToPour(bucket, block);
            return pour > 0 ? new Transfer(0, pour)
                    : new Transfer(amountToCollect(bucket, block), 0);
        }
        int collect = amountToCollect(bucket, block);
        return collect > 0 ? new Transfer(collect, 0)
                : new Transfer(0, amountToPour(bucket, block));
    }

    /** @return aspects that evaporate after the given number of ticks */
    public static int evaporated(int ticks) {
        return Math.max(0, ticks) / EVAPORATION_TICKS;
    }

    /** @return ticks left over after the last evaporated aspect */
    public static int evaporationRemainder(int ticks) {
        return Math.max(0, ticks) % EVAPORATION_TICKS;
    }

    /**
     * Splits the combined amount of two touching blocks after their aspects
     * were mixed into one compound aspect.
     *
     * <p>The total is preserved and each block stays within
     * {@link #BLOCK_CAPACITY}. When the total is odd the first block gets the
     * larger half.</p>
     *
     * @param first  amount in the first block
     * @param second amount in the second block
     * @return amounts to store in the first and second block
     */
    public static Mix mixAmounts(int first, int second) {
        int total = Math.max(0, first) + Math.max(0, second);
        int a = Math.min(BLOCK_CAPACITY, (total + 1) / 2);
        return new Mix(a, total - a);
    }

    /** Amounts moved by one click; exactly one field is non-zero unless nothing moves. */
    public record Transfer(int collected, int poured) {
        public boolean isEmpty() {
            return collected == 0 && poured == 0;
        }
    }

    /** Amounts stored in two blocks after mixing; the sum is preserved. */
    public record Mix(int first, int second) {
    }
}
