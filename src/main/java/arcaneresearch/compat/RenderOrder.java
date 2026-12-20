package arcaneresearch.compat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;

/**
 * Shared submit-order bands for the mod's custom geometry.
 *
 * <p>26.4 executes submits from the {@code Int2ObjectAVLTreeMap} of a
 * {@link SubmitNodeStorage} in ascending order, but only inside one phase kind: every
 * {@code solid} submit of every bucket runs before every {@code translucent} submit.
 * An order bucket therefore cannot put opaque geometry after translucent geometry;
 * it only decides the order between submits that land in the same phase.</p>
 *
 * <p>Bands are wide ranges so independent renderers can allocate buckets without
 * colliding with each other's fixed constants:</p>
 * <ul>
 *   <li>{@link #DEFAULT} - un-ordered submits (vanilla's implicit bucket 0).</li>
 *   <li>{@link #WORLD} - dynamic, depth-tested custom geometry.</li>
 *   <li>{@link #POST_WORLD} - reserved for geometry that must follow the whole
 *       world band (e.g. future post-processing overlays).</li>
 *   <li>{@link #ALWAYS_ON_TOP} - overlay/x-ray geometry that must draw last.</li>
 * </ul>
 */
public final class RenderOrder {
    public static final int DEFAULT = 0;
    public static final int WORLD = 100;
    public static final int POST_WORLD = 10_100;
    public static final int ALWAYS_ON_TOP = 20_100;
    public static final int BAND_SIZE = 10_000;

    private static final ThreadLocal<Map<Integer, Integer>> FALLBACK =
            ThreadLocal.withInitial(HashMap::new);

    private RenderOrder() {
    }

    /**
     * Allocates the next free bucket inside {@code band}. When the collector exposes its
     * submit map (a {@link SubmitNodeStorage}) the highest used key <em>inside that band</em>
     * decides; keys of other bands are ignored so a later band never collapses this one.
     * Otherwise a per-thread counter keeps buckets of one band increasing.
     */
    public static int next(SubmitNodeCollector collector, int band) {
        int max = band + BAND_SIZE - 1;
        if (collector instanceof SubmitNodeStorage storage) {
            int highest = band - 1;
            for (int key : storage.getSubmitsPerOrder().keySet()) {
                // Only keys of this band decide the next bucket of this band. A key
                // from a later band (for example an ALWAYS_ON_TOP overlay submitted
                // before this geometry) must not collapse this band onto its last
                // bucket, which would merge every run into one hash-ordered bucket.
                if (key >= band && key <= max) {
                    highest = key;
                }
            }
            return Math.clamp((long) highest + 1L, band, max);
        }
        Map<Integer, Integer> counters = FALLBACK.get();
        int value = counters.getOrDefault(band, band);
        counters.put(band, value >= max ? max : value + 1);
        return value;
    }

    /** Number of order buckets currently in use, or {@code -1} when the collector hides them. */
    public static int bucketCount(SubmitNodeCollector collector) {
        return collector instanceof SubmitNodeStorage storage
                ? storage.getSubmitsPerOrder().size() : -1;
    }
}
