package arcaneresearch.api.capabilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import arcaneresearch.api.util.FluxRiftReconstructor;

@DisplayName("Rift in a Jar: состояние и NBT")
class RiftJarTest {

    @Test
    void emptyJarHasNoRift() {
        assertFalse(new RiftJar().hasRift());
    }

    @Test
    void serializationKeepsSeedAndSize() {
        RiftJar jar = new RiftJar(1234, 56);
        CompoundTag tag = jar.serializeNBT();

        RiftJar restored = new RiftJar();
        restored.deserializeNBT(tag);

        assertEquals(1234, restored.getRift().getRiftSeed());
        assertEquals(56, restored.getRift().getRiftSize());
        assertTrue(restored.hasRift());
    }

    @Test
    void riftCanBeReplaced() {
        RiftJar jar = new RiftJar(1, 2);
        jar.setRift(new FluxRiftReconstructor(3, 4));

        assertEquals(3, jar.getRift().getRiftSeed());
        assertEquals(4, jar.getRift().getRiftSize());
    }

    @Test
    @DisplayName("the complete rift state survives an NBT round trip")
    void completeStateSurvivesNbtRoundTrip() {
        RiftJar jar = new RiftJar(99, 42);
        jar.setRiftStability(-37.5f);
        jar.setCollapsing(true);
        jar.setRiftAge(4321);
        jar.setLastUpdate(9876L);

        RiftJar restored = new RiftJar();
        restored.deserializeNBT(jar.serializeNBT());

        assertEquals(99, restored.getRiftSeed());
        assertEquals(42, restored.getRiftSize());
        assertEquals(-37.5f, restored.getRiftStability());
        assertTrue(restored.isCollapsing());
        assertEquals(4321, restored.getRiftAge());
        assertEquals(9876L, restored.getLastUpdate());
    }

    @Test
    @DisplayName("legacy saves with an int stability are still readable")
    void legacyIntStabilityIsRead() {
        CompoundTag legacy = new CompoundTag();
        legacy.putInt("seed", 7);
        legacy.putInt("size", 8);
        legacy.putInt("stability", -12);
        legacy.putLong("lastStabUpdate", 5000L);

        RiftJar jar = new RiftJar();
        jar.deserializeNBT(legacy);

        assertEquals(-12.0f, jar.getRiftStability());
        assertEquals(5000L, jar.getLastUpdate());
    }

    @Test
    @DisplayName("stability is clamped to the live rift entity's range")
    void stabilityIsClampedToRiftRange() {
        // EntityFluxRift clamps to IRiftState.MIN_STABILITY..MAX_STABILITY.
        assertEquals(-100.0f, IRiftState.MIN_STABILITY);
        assertEquals(100.0f, IRiftState.MAX_STABILITY);
        RiftJar jar = new RiftJar(1, 2);
        jar.setRiftStability(-1000.0f);
        assertEquals(IRiftState.MIN_STABILITY, jar.getRiftStability());
        jar.setRiftStability(1000.0f);
        assertEquals(IRiftState.MAX_STABILITY, jar.getRiftStability());
    }

    @Test
    @DisplayName("recovery is based on elapsed time, not on absolute world time")
    void recoveryUsesElapsedTime() {
        float stability = -10.0f;
        long lastUpdate = 5000L;
        long now = 5100L;
        // The buggy original expression: it adds the absolute world time, so a
        // single interval already snaps the rift back to zero.
        float absolute = Math.min(0.0f, stability + lastUpdate / 100.0f);

        RiftJar jar = new RiftJar(1, 10);
        jar.setRiftStability(stability);
        jar.setLastUpdate(lastUpdate);

        assertTrue(jar.tick(now));

        assertEquals(0.0f, absolute, "the absolute-time formula fully recovered");
        assertEquals(-9.0f, jar.getRiftStability(), "elapsed-time recovery moves one point");
    }

    @Test
    @DisplayName("recovery keeps the sub-interval remainder")
    void recoveryKeepsRemainder() {
        RiftJar jar = new RiftJar(1, 10);
        jar.setRiftStability(-10.0f);
        jar.setLastUpdate(5000L);

        jar.tick(5250L); // 2 intervals and 50 ticks remainder
        assertEquals(-8.0f, jar.getRiftStability());
        jar.tick(5300L); // the remainder completes a third interval
        assertEquals(-7.0f, jar.getRiftStability());
    }

    @Test
    @DisplayName("recovery never raises stability above zero")
    void recoveryStopsAtZero() {
        RiftJar jar = new RiftJar(1, 10);
        jar.setRiftStability(-1.0f);
        jar.setLastUpdate(100L);

        jar.tick(100_000L);

        assertEquals(0.0f, jar.getRiftStability());
    }

    @Test
    @DisplayName("age only advances while a rift is stored")
    void ageAdvancesWithStoredRift() {
        RiftJar jar = new RiftJar(0, 0);
        jar.tick(1L);
        assertEquals(0, jar.getRiftAge());

        jar.setRift(new FluxRiftReconstructor(5, 5));
        jar.tick(1L);
        assertEquals(1, jar.getRiftAge());
    }

    @Test
    @DisplayName("voiding drains stability and clamps at the rift minimum")
    void drainingClampsAtMinimum() {
        RiftJar jar = new RiftJar(1, 2);

        jar.addRiftStability(-RiftJar.STABILITY_PER_ITEM * 1000);

        assertEquals(IRiftState.MIN_STABILITY, jar.getRiftStability());
    }
}
