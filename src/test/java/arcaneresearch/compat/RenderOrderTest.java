package arcaneresearch.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Слои рендера: диапазоны порядка отрисовки")
class RenderOrderTest {

    @Test
    @DisplayName("диапазоны не пересекаются и идут по возрастанию")
    void bandsAreDisjointAndOrdered() {
        assertEquals(0, RenderOrder.DEFAULT);
        assertEquals(100, RenderOrder.WORLD);
        assertEquals(10_100, RenderOrder.POST_WORLD);
        assertEquals(20_100, RenderOrder.ALWAYS_ON_TOP);
        assertEquals(10_000, RenderOrder.BAND_SIZE);

        assertTrue(RenderOrder.WORLD + RenderOrder.BAND_SIZE <= RenderOrder.POST_WORLD,
                "WORLD must end before POST_WORLD starts");
        assertTrue(RenderOrder.POST_WORLD + RenderOrder.BAND_SIZE <= RenderOrder.ALWAYS_ON_TOP,
                "POST_WORLD must end before ALWAYS_ON_TOP starts");
    }

    @Test
    @DisplayName("запасной счётчик монотонен внутри диапазона и не смешивает диапазоны")
    void fallbackAllocatesMonotonicallyInsideEachBand() {
        List<Integer> allocated = onFreshThread(() -> {
            SubmitNodeCollector collector = nonStorageCollector();
            List<Integer> values = new ArrayList<>();
            values.add(RenderOrder.next(collector, RenderOrder.WORLD));
            values.add(RenderOrder.next(collector, RenderOrder.WORLD));
            values.add(RenderOrder.next(collector, RenderOrder.ALWAYS_ON_TOP));
            values.add(RenderOrder.next(collector, RenderOrder.WORLD));
            values.add(RenderOrder.next(collector, RenderOrder.POST_WORLD));
            values.add(RenderOrder.next(collector, RenderOrder.ALWAYS_ON_TOP));
            return values;
        });

        assertEquals(List.of(100, 101, 20_100, 102, 10_100, 20_101), allocated);
    }

    @Test
    @DisplayName("запасной счётчик упирается в конец диапазона и не выходит за него")
    void fallbackSaturatesAtBandEnd() {
        List<Integer> values = onFreshThread(() -> {
            SubmitNodeCollector collector = nonStorageCollector();
            List<Integer> result = new ArrayList<>();
            for (int i = 0; i < RenderOrder.BAND_SIZE + 5; i++) {
                result.add(RenderOrder.next(collector, RenderOrder.WORLD));
            }
            return result;
        });

        for (int i = 0; i < RenderOrder.BAND_SIZE; i++) {
            assertEquals(RenderOrder.WORLD + i, values.get(i), "allocation " + i);
        }
        for (int i = RenderOrder.BAND_SIZE; i < values.size(); i++) {
            assertEquals(RenderOrder.WORLD + RenderOrder.BAND_SIZE - 1, values.get(i),
                    "a saturated band must keep returning its last bucket");
        }
    }

    @Test
    @DisplayName("хранилище submit-ов выделяет бакет после последнего занятого")
    void storageAllocatesAfterHighestUsedBucket() {
        SubmitNodeStorage storage = new SubmitNodeStorage();

        assertEquals(RenderOrder.WORLD, RenderOrder.next(storage, RenderOrder.WORLD));
        storage.order(RenderOrder.WORLD);
        assertEquals(RenderOrder.WORLD + 1, RenderOrder.next(storage, RenderOrder.WORLD));

        storage.order(RenderOrder.WORLD + 50);
        assertEquals(RenderOrder.WORLD + 51, RenderOrder.next(storage, RenderOrder.WORLD));

        storage.order(RenderOrder.WORLD + RenderOrder.BAND_SIZE - 1);
        assertEquals(RenderOrder.WORLD + RenderOrder.BAND_SIZE - 1,
                RenderOrder.next(storage, RenderOrder.WORLD),
                "the allocation must clamp to the last bucket of the band");
    }

    @Test
    @DisplayName("выделение всегда остаётся в своём диапазоне, даже если заняты чужие")
    void allocationStaysInsideItsBand() {
        SubmitNodeStorage storage = new SubmitNodeStorage();
        storage.order(RenderOrder.DEFAULT);

        assertEquals(RenderOrder.WORLD, RenderOrder.next(storage, RenderOrder.WORLD));

        storage.order(RenderOrder.ALWAYS_ON_TOP + 5);
        int world = RenderOrder.next(storage, RenderOrder.WORLD);
        assertTrue(world >= RenderOrder.WORLD
                        && world <= RenderOrder.WORLD + RenderOrder.BAND_SIZE - 1,
                "WORLD allocation left its band: " + world);

        int top = RenderOrder.next(storage, RenderOrder.ALWAYS_ON_TOP);
        assertTrue(top >= RenderOrder.ALWAYS_ON_TOP
                        && top <= RenderOrder.ALWAYS_ON_TOP + RenderOrder.BAND_SIZE - 1,
                "ALWAYS_ON_TOP allocation left its band: " + top);
    }

    @Test
    @DisplayName("bucketCount видит хранилище и скрыт за интерфейсом")
    void bucketCountReportsStorageBucketsAndHidesFallback() {
        SubmitNodeStorage storage = new SubmitNodeStorage();
        assertEquals(0, RenderOrder.bucketCount(storage));
        storage.order(7);
        storage.order(RenderOrder.WORLD);
        assertEquals(2, RenderOrder.bucketCount(storage));

        assertEquals(-1, RenderOrder.bucketCount(nonStorageCollector()),
                "a collector without an order map must report -1");
    }

    /**
     * A proxy is a {@link SubmitNodeCollector} but not a {@link SubmitNodeStorage},
     * which is exactly the fallback case of {@link RenderOrder#next}.
     */
    private static SubmitNodeCollector nonStorageCollector() {
        return (SubmitNodeCollector) Proxy.newProxyInstance(
                SubmitNodeCollector.class.getClassLoader(),
                new Class<?>[]{SubmitNodeCollector.class},
                (proxy, method, arguments) -> null);
    }

    /** Runs on a new thread so the per-thread fallback counter starts empty. */
    private static <T> T onFreshThread(Supplier<T> action) {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread thread = new Thread(() -> {
            try {
                result.set(action.get());
            } catch (Throwable t) {
                failure.set(t);
            }
        }, "render-order-test");
        thread.start();
        try {
            thread.join(10_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("interrupted while waiting for the allocation thread", e);
        }
        if (failure.get() != null) {
            throw new AssertionError("allocation thread failed", failure.get());
        }
        return result.get();
    }
}
