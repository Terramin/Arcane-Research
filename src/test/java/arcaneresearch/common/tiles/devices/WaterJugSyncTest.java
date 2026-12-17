package arcaneresearch.common.tiles.devices;

import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Water jug tank survives NBT round trip")
class WaterJugSyncTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
        BuiltInRegistries.FLUID.get(BuiltInRegistries.FLUID.getKey(Fluids.WATER))
                .orElseThrow()
                .bindComponents(DataComponentMap.EMPTY);
    }

    @Test
    void emptyTankRoundTrips() {
        TileWaterJug jug = new TileWaterJug(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        CompoundTag saved = NbtSync.save(jug);

        TileWaterJug loaded = new TileWaterJug(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(loaded, saved);

        assertEquals(0, loaded.getWaterLevel());
    }

    @Test
    void tankContentsSurviveRoundTrip() {
        TileWaterJug jug = new TileWaterJug(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        assertEquals(500, jug.tank.fill(new FluidStack(Fluids.WATER, 500)));

        CompoundTag saved = NbtSync.save(jug);
        assertTrue(saved.contains("tank"));

        TileWaterJug loaded = new TileWaterJug(TestGame.blockEntityType(), BlockPos.ZERO, TestGame.blockState());
        NbtSync.load(loaded, saved);

        assertEquals(500, loaded.getWaterLevel());
    }
}
