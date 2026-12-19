package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.blocks.devices.RelayDialGeometry;
import arcaneresearch.common.tiles.crafting.TilePatternCrafter;
import arcaneresearch.testutil.NbtSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Pattern crafter, redstone relay and arcane ear")
class PatternRelayEarTest {

    @Test
    void relayDialValuesSurviveRoundTrip() {
        TileRedstoneRelay server = new TileRedstoneRelay(null, BlockPos.ZERO, null);
        server.setInputThreshold(7);
        server.setOutputStrength(13);
        CompoundTag saved = NbtSync.save(server);

        TileRedstoneRelay client = new TileRedstoneRelay(null, BlockPos.ZERO, null);
        NbtSync.load(client, saved);

        assertEquals(7, client.getInputThreshold());
        assertEquals(13, client.getOutputStrength());
    }

    @Test
    void relayDialValuesAreClamped() {
        TileRedstoneRelay relay = new TileRedstoneRelay(null, BlockPos.ZERO, null);
        relay.setInputThreshold(0);
        relay.setOutputStrength(99);
        assertEquals(TileRedstoneRelay.MIN_DIAL_VALUE, relay.getInputThreshold());
        assertEquals(TileRedstoneRelay.MAX_DIAL_VALUE, relay.getOutputStrength());
    }

    @Test
    void earNoteStateSurvivesRoundTrip() {
        TileArcaneEar ear = new TileArcaneEar(null, BlockPos.ZERO, null);
        CompoundTag tag = new CompoundTag();
        tag.putByte("note", (byte) 12);
        tag.putByte("tone", (byte) 3);
        tag.putBoolean("Toggle", true);
        tag.putBoolean("ToggleState", true);
        NbtSync.load(ear, tag);

        assertEquals(12, ear.getNote());
        assertEquals(3, ear.getInstrument());
        assertTrue(ear.isToggleMode());
        assertTrue(ear.getToggleState());
        assertEquals(15, ear.getRedstoneOutput());

        CompoundTag saved = NbtSync.save(ear);
        assertEquals(12, saved.getByte("note"));
        assertEquals(3, saved.getByte("tone"));
        assertTrue(saved.getBoolean("Toggle"));
        assertTrue(saved.getBoolean("ToggleState"));
    }

    @Test
    void earAcceptsLegacyNoteKeys() {
        TileArcaneEar ear = new TileArcaneEar(null, BlockPos.ZERO, null);
        CompoundTag tag = new CompoundTag();
        tag.putByte("Note", (byte) 20);
        tag.putByte("Instrument", (byte) 6);
        NbtSync.load(ear, tag);

        assertEquals(20, ear.getNote());
        assertEquals(6, ear.getInstrument());
    }

    @Test
    void earClampsNoteToRange() {
        TileArcaneEar ear = new TileArcaneEar(null, BlockPos.ZERO, null);
        CompoundTag tag = new CompoundTag();
        tag.putByte("note", (byte) 99);
        NbtSync.load(ear, tag);
        assertEquals(TileArcaneEar.MAX_NOTE, ear.getNote());
    }
}
