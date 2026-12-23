package arcaneresearch.common.tiles.essentia;

import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.api.capabilities.RiftJar;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Rift in a Jar: block entity persistence")
class RiftJarPersistenceTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    private static TileRiftJar jar() {
        return new TileRiftJar(TestGame.blockEntityType(), TestGame.pos(), TestGame.blockState());
    }

    @Test
    @DisplayName("the complete state survives save/load through the whole-tag codec")
    void completeStateSurvivesBlockEntityRoundTrip() {
        TileRiftJar server = jar();
        IRiftJar rift = server.getRiftJar();
        rift.setRift(new FluxRiftReconstructor(1234, 56));
        rift.setRiftStability(-37.5f);
        rift.setCollapsing(true);
        rift.setRiftAge(4321);

        CompoundTag saved = NbtSync.save(server);
        assertTrue(saved.contains("RiftJar"), "the extra state must live in its child compound");

        TileRiftJar client = jar();
        NbtSync.load(client, saved);

        assertEquals(1234, client.getRift().getRiftSeed());
        assertEquals(56, client.getRift().getRiftSize());
        assertEquals(-37.5f, client.getStability());
        assertTrue(client.getRiftJar().isCollapsing());
        assertEquals(4321, client.getRiftJar().getRiftAge());
    }

    @Test
    @DisplayName("legacy flat saves with an int stability still load")
    void legacyFlatIntStabilityLoads() {
        TileRiftJar jar = jar();
        CompoundTag legacy = new CompoundTag();
        legacy.putInt("stability", -12);
        legacy.putLong("lastStabUpdate", 5000L);

        NbtSync.load(jar, legacy);

        assertEquals(-12.0f, jar.getStability());
        assertEquals(5000L, ((RiftJar) jar.getRiftJar()).getLastUpdate());
    }

    @Test
    @DisplayName("a legacy int stability inside the child compound still loads")
    void legacyChildIntStabilityLoads() {
        TileRiftJar jar = jar();
        CompoundTag legacy = new CompoundTag();
        CompoundTag child = new CompoundTag();
        child.putInt("stability", -33);
        child.putLong("lastStabUpdate", 42L);
        legacy.put("RiftJar", child);

        NbtSync.load(jar, legacy);

        assertEquals(-33.0f, jar.getStability());
        assertEquals(42L, ((RiftJar) jar.getRiftJar()).getLastUpdate());
    }
}
