package arcaneresearch.client.lib.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aspect tooltip cache: one resolution per stack, never a stale drop")
class AspectTooltipCacheTest {

    @BeforeAll
    static void bootstrapGame() {
        TestGame.ensureBootstrapped();
        // Item components are normally bound while a server datapack loads.
        // These are plain unit tests, so bind an empty map for the items used.
        bindItemComponents(Items.STONE);
        bindItemComponents(Items.DIAMOND_SWORD);
    }

    private static void bindItemComponents(Item item) {
        item.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    private static AspectList fire(int amount) {
        return new AspectList().add(Aspect.FIRE, amount);
    }

    @Test
    @DisplayName("the same stack is resolved once and served from cache afterwards")
    void resolvesOncePerStack() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);

        AspectList first = cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(5);
        });
        AspectList second = cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(5);
        });

        assertEquals(1, calls.get());
        assertEquals(5, first.getAmount(Aspect.FIRE));
        assertEquals(5, second.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("stack size does not split the cache: aspects are per item")
    void countIsIgnored() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack stack = new ItemStack(Items.STONE);

        cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        cache.get(stack.copyWithCount(16), generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });

        assertEquals(1, calls.get());
    }

    @Test
    @DisplayName("different components are different cache entries")
    void componentsArePartOfTheKey() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack plain = new ItemStack(Items.STONE);
        ItemStack named = new ItemStack(Items.STONE);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("named"));

        cache.get(plain, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        cache.get(named, generation::get, s -> {
            calls.incrementAndGet();
            return fire(2);
        });

        assertEquals(2, calls.get());
    }

    @Test
    @DisplayName("a generation change re-resolves instead of returning stale aspects")
    void generationChangeInvalidates() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack stack = new ItemStack(Items.STONE);

        cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        generation.incrementAndGet();
        AspectList after = cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(2);
        });

        assertEquals(2, calls.get());
        assertEquals(2, after.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("a value resolved across a generation change is not cached under the new generation")
    void generationChangedDuringResolutionIsHandled() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        ItemStack stack = new ItemStack(Items.STONE);

        cache.get(stack, generation::get, s -> {
            generation.incrementAndGet();
            return fire(3);
        });
        AtomicInteger calls = new AtomicInteger();
        AspectList after = cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(3);
        });

        assertEquals(1, calls.get(), "the value was resolved against the old generation and must not be served");
        assertEquals(3, after.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("explicit invalidation clears every entry")
    void explicitInvalidate() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack stack = new ItemStack(Items.STONE);

        cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        cache.invalidate();
        cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });

        assertEquals(2, calls.get());
    }

    @Test
    @DisplayName("empty results are cached (no per-frame rescan) but revalidated on generation change")
    void emptyResultsAreCachedAndRevalidated() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack stack = new ItemStack(Items.STONE);

        cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return new AspectList();
        });
        cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return new AspectList();
        });
        assertEquals(1, calls.get());

        generation.incrementAndGet();
        AspectList late = cache.get(stack, generation::get, s -> {
            calls.incrementAndGet();
            return fire(4);
        });

        assertEquals(2, calls.get());
        assertEquals(4, late.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("the cache is bounded")
    void boundedSize() {
        AspectTooltipCache cache = new AspectTooltipCache(4);
        AtomicLong generation = new AtomicLong(1);
        for (int i = 0; i < 20; i++) {
            ItemStack stack = new ItemStack(Items.STONE);
            stack.set(DataComponents.CUSTOM_NAME, Component.literal("entry-" + i));
            cache.get(stack, generation::get, s -> fire(1));
        }
        assertTrue(cache.size() <= 4, "cache grew to " + cache.size());
    }

    @Test
    @DisplayName("eviction drops the least recently used entry, not the oldest inserted")
    void evictionIsLru() {
        AspectTooltipCache cache = new AspectTooltipCache(2);
        AtomicLong generation = new AtomicLong(1);
        AtomicInteger calls = new AtomicInteger();
        ItemStack a = named("a");
        ItemStack b = named("b");
        ItemStack c = named("c");

        cache.get(a, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        cache.get(b, generation::get, s -> {
            calls.incrementAndGet();
            return fire(2);
        });
        // Touch A so B becomes the least recently used entry.
        cache.get(a, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        assertEquals(2, calls.get(), "A was served from cache");

        cache.get(c, generation::get, s -> {
            calls.incrementAndGet();
            return fire(3);
        });
        assertEquals(3, calls.get());

        // A must still be cached; B was evicted and is resolved again.
        cache.get(a, generation::get, s -> {
            calls.incrementAndGet();
            return fire(1);
        });
        assertEquals(3, calls.get(), "A was evicted although it was used recently");
        cache.get(b, generation::get, s -> {
            calls.incrementAndGet();
            return fire(2);
        });
        assertEquals(4, calls.get(), "B should have been evicted as least recently used");
    }

    private static ItemStack named(String name) {
        ItemStack stack = new ItemStack(Items.STONE);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    @Test
    @DisplayName("callers cannot mutate the cached entry through the returned list")
    void returnedListIsIndependent() {
        AspectTooltipCache cache = new AspectTooltipCache();
        AtomicLong generation = new AtomicLong(1);
        ItemStack stack = new ItemStack(Items.STONE);

        AspectList first = cache.get(stack, generation::get, s -> fire(2));
        first.add(Aspect.AIR, 99);
        AspectList second = cache.get(stack, generation::get, s -> fire(2));

        assertNotSame(first, second);
        assertEquals(0, second.getAmount(Aspect.AIR));
        assertEquals(2, second.getAmount(Aspect.FIRE));
    }
}
