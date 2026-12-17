package arcaneresearch.nbt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.tiles.aura.TileNodeEnergized;
import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("NBT: energized node aspect sync")
class EnergizedNodeSyncTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    @Test
    void aspectsSurviveUpdateTagRoundTrip() {
        TileNodeEnergized server = new TileNodeEnergized(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        server.setAspects(new AspectList()
                .add(Aspect.AIR, 40)
                .add(Aspect.FIRE, 30)
                .add(Aspect.ORDER, 20));
        server.setupNode();

        CompoundTag update = NbtSync.save(server);
        assertTrue(update.contains("AEB"), "AEB key must be present in the update tag");
        assertTrue(update.getListOrEmpty("AEB").size() > 0);

        TileNodeEnergized client = new TileNodeEnergized(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(client, update);

        AspectList restored = client.getAspects();
        assertEquals(server.getAspects().size(), restored.size(),
                "client must see the same aspects as the server");
        for (Aspect a : server.getAspects().getAspects()) {
            assertEquals(server.getAspects().getAmount(a), restored.getAmount(a));
        }
    }

    @Test
    void aspectsSurviveEvenWhenCustomAebKeyIsMissing() {
        
        
        
        TileNodeEnergized server = new TileNodeEnergized(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        server.setAspects(new AspectList()
                .add(Aspect.AIR, 40)
                .add(Aspect.FIRE, 30)
                .add(Aspect.ORDER, 20));
        server.setupNode();

        CompoundTag update = NbtSync.save(server);
        update.remove("AEB");

        TileNodeEnergized client = new TileNodeEnergized(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(client, update);

        assertTrue(client.getAspects().size() > 0,
                "goggles popup must still have aspects when only the aura synced");
    }
}
