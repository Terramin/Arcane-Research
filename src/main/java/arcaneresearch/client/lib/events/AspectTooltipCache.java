package arcaneresearch.client.lib.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.LongSupplier;

import arcaneresearch.api.aspects.AspectList;
import net.minecraft.world.item.ItemStack;

/**
 * Bounded memo for the aspect lists shown in item tooltips.
 *
 * <p>Tooltips are rebuilt on every rendered frame, so the aspect lookup runs
 * dozens of times per second for the same hovered stack. The full lookup
 * ({@code ArcaneresearchCraftingManager.getObjectTags}) may walk recipes and
 * ingredients, which is far too expensive for that cadence. This cache keeps
 * the result per item + component set so the work happens once.</p>
 *
 * <p>The cache never computes anything ahead of time and never waits for a
 * background result: a miss resolves synchronously and stores the outcome, so
 * the first tooltip always shows the complete, correct aspect list. Entries are
 * dropped when the aspect registry changes (the generation supplied by
 * {@link arcaneresearch.api.aspects.AspectHelper#aspectGeneration()}), and the
 * owner also invalidates it on session, tag and recipe changes. Empty results
 * are cached too - otherwise unregistered items would be re-resolved forever -
 * but a generation change forces them to be resolved again, so a late
 * registration can never be hidden by a stale empty entry.</p>
 */
final class AspectTooltipCache {

    private static final int DEFAULT_LIMIT = 512;

    private record Entry(ItemStack stack, AspectList aspects, int hash) {
    }

    private final int limit;
    private final Map<Integer, List<Entry>> byHash = new HashMap<>();
    /**
     * Access-ordered recency list: a cache hit re-inserts the entry at the
     * tail, so eviction always drops the least recently used entry. A plain
     * insertion-order queue would be FIFO and evict hot entries that were
     * just displayed.
     */
    private final LinkedHashMap<Entry, Boolean> recency = new LinkedHashMap<>(16, 0.75f, true);
    private long generation = Long.MIN_VALUE;
    private int size;

    AspectTooltipCache() {
        this(DEFAULT_LIMIT);
    }

    AspectTooltipCache(int limit) {
        this.limit = Math.max(1, limit);
    }

    /**
     * Returns the aspects for {@code stack}, resolving them synchronously on a
     * miss.
     *
     * @param stack              stack to inspect, must not be empty
     * @param generationSupplier current aspect-registry generation
     * @param resolver           full aspect lookup
     * @return resolved aspects, never null
     */
    synchronized AspectList get(ItemStack stack, LongSupplier generationSupplier,
                                Function<ItemStack, AspectList> resolver) {
        if (stack == null || stack.isEmpty()) {
            AspectList direct = resolver.apply(stack);
            return direct == null ? new AspectList() : direct;
        }
        long current = generationSupplier.getAsLong();
        if (current != generation) {
            clearLocked();
            generation = current;
        }
        int hash = ItemStack.hashItemAndComponents(stack);
        List<Entry> bucket = byHash.get(hash);
        if (bucket != null) {
            for (Entry entry : bucket) {
                if (ItemStack.isSameItemSameComponents(entry.stack(), stack)) {
                    // Access-ordered map: touching the entry marks it as recently used.
                    recency.get(entry);
                    return entry.aspects().copy();
                }
            }
        }
        AspectList resolved = resolver.apply(stack);
        if (resolved == null) {
            resolved = new AspectList();
        }
        // Resolving may register new aspects as a side effect (recipe fallback
        // caches its result). The value we just resolved was computed against
        // the old state, so if the generation moved it must not be inserted
        // under the new generation: drop everything and resolve again next
        // call instead of serving a possibly stale entry.
        long afterResolution = generationSupplier.getAsLong();
        if (afterResolution != generation) {
            clearLocked();
            generation = afterResolution;
            return resolved;
        }
        insert(stack, hash, resolved.copy());
        return resolved;
    }

    synchronized void invalidate() {
        clearLocked();
        generation = Long.MIN_VALUE;
    }

    synchronized int size() {
        return size;
    }

    private void insert(ItemStack stack, int hash, AspectList aspects) {
        while (size >= limit && !recency.isEmpty()) {
            evictLeastRecentlyUsed();
        }
        Entry entry = new Entry(stack.copyWithCount(1), aspects, hash);
        byHash.computeIfAbsent(hash, key -> new ArrayList<>(2)).add(entry);
        recency.put(entry, Boolean.TRUE);
        size++;
    }

    private void evictLeastRecentlyUsed() {
        Iterator<Map.Entry<Entry, Boolean>> iterator = recency.entrySet().iterator();
        if (!iterator.hasNext()) {
            return;
        }
        Entry oldest = iterator.next().getKey();
        iterator.remove();
        List<Entry> bucket = byHash.get(oldest.hash());
        if (bucket != null) {
            Iterator<Entry> bucketIterator = bucket.iterator();
            while (bucketIterator.hasNext()) {
                if (bucketIterator.next() == oldest) {
                    bucketIterator.remove();
                    break;
                }
            }
            if (bucket.isEmpty()) {
                byHash.remove(oldest.hash());
            }
        }
        size--;
    }

    private void clearLocked() {
        byHash.clear();
        recency.clear();
        size = 0;
    }
}
