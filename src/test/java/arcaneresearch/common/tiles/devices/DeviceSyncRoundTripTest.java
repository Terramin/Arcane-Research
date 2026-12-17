package arcaneresearch.common.tiles.devices;

import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Devices: dioptra and levitator sync state survives NBT")
class DeviceSyncRoundTripTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    @Test
    void levitatorRangeAndVisSurviveRoundTrip() {
        TileLevitator server = new TileLevitator(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        CompoundTag tag = new CompoundTag();
        tag.putByte("range", (byte) 2);
        tag.putInt("vis", 120);
        NbtSync.load(server, tag);

        CompoundTag saved = NbtSync.save(server);
        assertEquals(2, saved.getByteOr("range", (byte) -1));
        assertEquals(120, saved.getIntOr("vis", -1));
    }

    @Test
    void dioptraGridSurvivesRoundTrip() {
        TileDioptra server = new TileDioptra(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        server.grid_amt[0] = (byte) 42;
        server.grid_amt[server.grid_amt.length - 1] = (byte) 200;

        CompoundTag saved = NbtSync.save(server);
        TileDioptra client = new TileDioptra(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(client, saved);

        assertEquals(42, client.getGridValue(0, 0));
        assertEquals(200, client.getGridValue(12, 12));
    }
}
