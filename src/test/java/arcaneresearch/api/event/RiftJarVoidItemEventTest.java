package arcaneresearch.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("RiftJarVoidItemEvent: game bus and simulate flag")
class RiftJarVoidItemEventTest {

    @Test
    @DisplayName("the event is posted on the game bus, not a private bus")
    void busIsTheGameBus() {
        assertSame(NeoForge.EVENT_BUS, RiftJarVoidItemEvent.BUS);
    }

    @Test
    @DisplayName("the constructor preserves the simulate flag")
    void simulateFlagIsPreserved() {
        assertTrue(new RiftJarVoidItemEvent(ItemStack.EMPTY, null, null, BlockPos.ZERO, true).isSimulated());
        assertFalse(new RiftJarVoidItemEvent(ItemStack.EMPTY, null, null, BlockPos.ZERO, false).isSimulated());
    }

    @Test
    @DisplayName("listeners registered on the game bus receive and can cancel the event")
    void listenersOnTheGameBusAreNotified() {
        AtomicBoolean seen = new AtomicBoolean();
        Object listener = new Object() {
            @SubscribeEvent
            public void onVoid(RiftJarVoidItemEvent event) {
                seen.set(true);
                event.setCanceled(true);
            }
        };

        // The game bus starts in shutdown mode until FML starts it.
        RiftJarVoidItemEvent.BUS.start();
        RiftJarVoidItemEvent.BUS.register(listener);
        try {
            RiftJarVoidItemEvent event =
                    new RiftJarVoidItemEvent(ItemStack.EMPTY, null, null, BlockPos.ZERO, false);
            RiftJarVoidItemEvent.BUS.post(event);

            assertTrue(seen.get());
            assertTrue(event.isCanceled());
        } finally {
            RiftJarVoidItemEvent.BUS.unregister(listener);
        }
    }
}
