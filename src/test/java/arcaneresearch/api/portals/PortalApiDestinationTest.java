package arcaneresearch.api.portals;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import arcaneresearch.testutil.TestGame;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Свиток портала: точка назначения в NBT")
class PortalApiDestinationTest {

    private static final BlockPos TARGET = new BlockPos(12, 64, -30);
    private static final ResourceKey<Level> OUTER_LANDS = ResourceKey.create(Registries.DIMENSION,
            Identifier.fromNamespaceAndPath("arcaneresearch", "outer_lands"));

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    @Test
    void roundTripKeepsPositionDimensionAndSize() {
        CompoundTag tag = new CompoundTag();
        PortalApi.writeDestination(tag, TARGET, OUTER_LANDS, 3.5F, 5.25F);

        PortalDestination destination = PortalApi.readDestination(tag);

        assertEquals(TARGET, destination.pos());
        assertEquals(OUTER_LANDS, destination.dimension());
        assertEquals(3.5F, destination.width());
        assertEquals(5.25F, destination.height());
    }

    @Test
    void missingCoordinatesReadAsNoDestination() {
        assertNull(PortalApi.readDestination(new CompoundTag()));

        CompoundTag partial = new CompoundTag();
        partial.putInt(PortalApi.TAG_X, 1);
        partial.putInt(PortalApi.TAG_Y, 2);
        assertNull(PortalApi.readDestination(partial));
    }

    @Test
    void unknownDimensionFallsBackToTheOverworld() {
        CompoundTag tag = new CompoundTag();
        PortalApi.writeDestination(tag, TARGET, OUTER_LANDS, 1.0F, 1.0F);
        tag.putString(PortalApi.TAG_DIM, "not a valid id");

        assertEquals(Level.OVERWORLD, PortalApi.readDestination(tag).dimension());
    }

    @Test
    void absentSizeAndDimensionUseDefaults() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(PortalApi.TAG_X, TARGET.getX());
        tag.putInt(PortalApi.TAG_Y, TARGET.getY());
        tag.putInt(PortalApi.TAG_Z, TARGET.getZ());

        PortalDestination destination = PortalApi.readDestination(tag);

        assertEquals(Level.OVERWORLD, destination.dimension());
        assertEquals(PortalDestination.DEFAULT_WIDTH, destination.width());
        assertEquals(PortalDestination.DEFAULT_HEIGHT, destination.height());
    }
}
