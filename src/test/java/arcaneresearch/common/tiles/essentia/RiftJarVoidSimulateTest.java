package arcaneresearch.common.tiles.essentia;

import arcaneresearch.api.event.RiftJarVoidItemEvent;
import arcaneresearch.api.capabilities.RiftJar;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Rift jar void inventory: simulate flag follows the transaction")
class RiftJarVoidSimulateTest {

    private static final AtomicReference<RiftJarVoidItemEvent> LAST = new AtomicReference<>();
    private static final Object LISTENER = new Object() {
        @SubscribeEvent
        public void onVoid(RiftJarVoidItemEvent event) {
            LAST.set(event);
        }
    };

    @BeforeAll
    static void setUp() {
        TestGame.ensureBootstrapped();
        Items.STONE.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        // The game bus starts in shutdown mode until FML starts it.
        RiftJarVoidItemEvent.BUS.start();
        RiftJarVoidItemEvent.BUS.register(LISTENER);
    }

    @AfterAll
    static void tearDown() {
        RiftJarVoidItemEvent.BUS.unregister(LISTENER);
        LAST.set(null);
    }

    private static TileRiftJar jar() {
        return new TileRiftJar(TestGame.blockEntityType(), TestGame.pos(), TestGame.blockState());
    }

    private static ItemResource stone() {
        return ItemResource.of(new ItemStack(Items.STONE));
    }

    @Test
    @DisplayName("a transactional insert reports the transaction and simulate=true")
    void transactionalInsertIsProvisional() {
        TileRiftJar jar = jar();
        try (Transaction tx = Transaction.openRoot()) {
            assertEquals(2, jar.voidInventory.insert(0, stone(), 2, tx));

            RiftJarVoidItemEvent event = LAST.get();
            assertTrue(event.isSimulated());
            assertSame(tx, event.getTransaction());
        }
    }

    @Test
    @DisplayName("a direct insert has no transaction and simulate=false")
    void directInsertIsImmediate() {
        TileRiftJar jar = jar();
        assertEquals(2, jar.voidInventory.insert(0, stone(), 2, null));

        RiftJarVoidItemEvent event = LAST.get();
        assertFalse(event.isSimulated());
        assertNull(event.getTransaction());
    }

    @Test
    @DisplayName("voiding items drains stability and clamps at the rift minimum")
    void voidingClampsAtMinimum() {
        TileRiftJar jar = jar();
        jar.voidInventory.insert(0, stone(), 1000, null);

        assertEquals(RiftJar.MIN_STABILITY, jar.getStability());
    }

    @Test
    @DisplayName("aborting the transaction restores the rift stability")
    void abortedTransactionRestoresStability() {
        TileRiftJar jar = jar();
        float before = jar.getStability();
        try (Transaction tx = Transaction.openRoot()) {
            jar.voidInventory.insert(0, stone(), 4, tx);
            assertEquals(before - 12.0f, jar.getStability());
        }
        assertEquals(before, jar.getStability());
    }
}
