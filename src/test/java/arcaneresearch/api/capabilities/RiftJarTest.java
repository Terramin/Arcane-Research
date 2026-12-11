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
}
