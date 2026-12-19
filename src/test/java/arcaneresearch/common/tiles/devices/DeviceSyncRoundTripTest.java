package arcaneresearch.common.tiles.devices;

import arcaneresearch.testutil.NbtSync;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Devices: dioptra and levitator sync state survives NBT")
class DeviceSyncRoundTripTest {

    @Test
    void levitatorRangeAndVisSurviveRoundTrip() {
        TileLevitator server = new TileLevitator(null, BlockPos.ZERO, null);
        CompoundTag tag = new CompoundTag();
        tag.putByte("range", (byte) 2);
        tag.putInt("vis", 120);
        NbtSync.load(server, tag);

        CompoundTag saved = NbtSync.save(server);
        assertEquals(2, saved.getByte("range"));
        assertEquals(120, saved.getInt("vis"));
    }

    @Test
    void dioptraGridSurvivesRoundTrip() {
        TileDioptra server = new TileDioptra(null, BlockPos.ZERO, null);
        server.grid_amt[0] = (byte) 42;
        server.grid_amt[server.grid_amt.length - 1] = (byte) 200;

        CompoundTag saved = NbtSync.save(server);
        TileDioptra client = new TileDioptra(null, BlockPos.ZERO, null);
        NbtSync.load(client, saved);

        assertEquals(42, client.getGridValue(0, 0));
        assertEquals(200, client.getGridValue(12, 12));
    }
}
