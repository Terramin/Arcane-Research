package arcaneresearch.common.tiles.devices;

import arcaneresearch.common.blocks.devices.RelayDialGeometry;
import arcaneresearch.common.tiles.crafting.TilePatternCrafter;
import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Pattern crafter, redstone relay and arcane ear")
class PatternRelayEarTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    @Test
    void relayDialValuesSurviveRoundTrip() {
        TileRedstoneRelay server = new TileRedstoneRelay(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        server.setInputThreshold(7);
        server.setOutputStrength(13);
        CompoundTag saved = NbtSync.save(server);

        TileRedstoneRelay client = new TileRedstoneRelay(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(client, saved);

        assertEquals(7, client.getInputThreshold());
        assertEquals(13, client.getOutputStrength());
    }

    @Test
    void relayDialValuesAreClamped() {
        TileRedstoneRelay relay = new TileRedstoneRelay(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        relay.setInputThreshold(0);
        relay.setOutputStrength(99);
        assertEquals(TileRedstoneRelay.MIN_DIAL_VALUE, relay.getInputThreshold());
        assertEquals(TileRedstoneRelay.MAX_DIAL_VALUE, relay.getOutputStrength());
    }

    @Test
    void relayDialGeometryResolvesEveryFacing() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            assertFalse(RelayDialGeometry.selectionShape(facing).isEmpty());
            for (RelayDialGeometry.Dial dial : RelayDialGeometry.Dial.values()) {
                AABB bounds = RelayDialGeometry.bounds(facing, dial);
                assertTrue(bounds.minX >= 0.0D && bounds.maxX <= 1.0D);
                assertTrue(bounds.minY >= 0.0D && bounds.maxY <= 1.0D);
                assertTrue(bounds.minZ >= 0.0D && bounds.maxZ <= 1.0D);
                assertEquals(dial, RelayDialGeometry.hit(bounds.getCenter(), facing));
            }
        }
    }

    @Test
    void earNoteStateSurvivesRoundTrip() {
        TileArcaneEar ear = new TileArcaneEar(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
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
        assertEquals(12, saved.getByteOr("note", (byte) -1));
        assertEquals(3, saved.getByteOr("tone", (byte) -1));
        assertTrue(saved.getBooleanOr("Toggle", false));
        assertTrue(saved.getBooleanOr("ToggleState", false));
    }

    @Test
    void earAcceptsLegacyNoteKeys() {
        TileArcaneEar ear = new TileArcaneEar(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        CompoundTag tag = new CompoundTag();
        tag.putByte("Note", (byte) 20);
        tag.putByte("Instrument", (byte) 6);
        NbtSync.load(ear, tag);

        assertEquals(20, ear.getNote());
        assertEquals(6, ear.getInstrument());
    }

    @Test
    void earClampsNoteToRange() {
        TileArcaneEar ear = new TileArcaneEar(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        CompoundTag tag = new CompoundTag();
        tag.putByte("note", (byte) 99);
        NbtSync.load(ear, tag);
        assertEquals(TileArcaneEar.MAX_NOTE, ear.getNote());
    }

    @Test
    void patternCrafterModeAndPowerSurviveRoundTrip() {
        TilePatternCrafter server = new TilePatternCrafter(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        CompoundTag tag = new CompoundTag();
        tag.putByte("type", (byte) 5);
        tag.putFloat("power", 3.5F);
        NbtSync.load(server, tag);

        assertEquals(5, server.type);

        CompoundTag saved = NbtSync.save(server);
        assertEquals(5, saved.getByteOr("type", (byte) -1));
        assertEquals(3.5F, saved.getFloatOr("power", -1.0F), 1.0E-6F);

        TilePatternCrafter client = new TilePatternCrafter(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(client, saved);
        assertEquals(5, client.type);
    }

    @Test
    void patternCrafterClampsInvalidMode() {
        TilePatternCrafter crafter = new TilePatternCrafter(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        CompoundTag tag = new CompoundTag();
        tag.putByte("type", (byte) 42);
        NbtSync.load(crafter, tag);
        assertEquals(9, crafter.type);
    }
}
