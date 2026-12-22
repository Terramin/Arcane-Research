package arcaneresearch.api.event;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("RiftJarVoidItemEvent: simulate flag")
class RiftJarVoidItemEventTest {

    @Test
    @DisplayName("the constructor preserves the simulate flag")
    void simulateFlagIsPreserved() {
        // The stack is irrelevant for this check, and null keeps the test free
        // of item-registry initialization.
        assertTrue(new RiftJarVoidItemEvent(null, null, null, BlockPos.ZERO, true).isSimulated());
        assertFalse(new RiftJarVoidItemEvent(null, null, null, BlockPos.ZERO, false).isSimulated());
    }
}
