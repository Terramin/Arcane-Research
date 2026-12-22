package arcaneresearch.common.tiles.crafting;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.AspectListCodec;
import arcaneresearch.testutil.TestGame;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Тигель: NBT-нормализация")
class CrucibleNbtRulesTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
        // Fluid components are normally bound while a datapack loads.
        BuiltInRegistries.FLUID.get(BuiltInRegistries.FLUID.getKey(Fluids.WATER))
                .orElseThrow()
                .bindComponents(DataComponentMap.EMPTY);
    }

    @Test
    @DisplayName("heat is stored as a signed short and round-trips")
    void heatRoundTrip() {
        CompoundTag tag = new CompoundTag();
        CrucibleNbtRules.writeHeat(tag, 151);

        assertEquals(151, tag.getShortOr("Heat", (short)0));
        assertEquals(151, CrucibleNbtRules.readHeat(tag));
    }

    @Test
    @DisplayName("out-of-range heat is clamped instead of silently wrapping")
    void heatClamping() {
        assertEquals(32767, CrucibleNbtRules.clampHeat(Integer.MAX_VALUE));
        assertEquals(-32768, CrucibleNbtRules.clampHeat(Integer.MIN_VALUE));
        assertEquals(0, CrucibleNbtRules.clampHeat(0));
        assertEquals(200, CrucibleNbtRules.clampHeat(200));

        CompoundTag tag = new CompoundTag();
        CrucibleNbtRules.writeHeat(tag, Integer.MAX_VALUE);
        assertEquals(32767, CrucibleNbtRules.readHeat(tag));
    }

    @Test
    @DisplayName("legacy Empty flag is detected and absent by default")
    void emptyFlag() {
        CompoundTag tag = new CompoundTag();
        assertFalse(CrucibleNbtRules.hasEmptyFlag(tag));

        tag.putBoolean(CrucibleNbtRules.EMPTY, true);
        assertTrue(CrucibleNbtRules.hasEmptyFlag(tag));
    }

    @Test
    @DisplayName("missing heat key reads as zero")
    void missingHeat() {
        assertEquals(0, CrucibleNbtRules.readHeat(new CompoundTag()));
    }

    @Test
    @DisplayName("negative heat from a corrupted tag is preserved as short")
    void negativeHeat() {
        CompoundTag tag = new CompoundTag();
        tag.putShort(CrucibleNbtRules.HEAT, (short) -5);
        assertEquals(-5, CrucibleNbtRules.readHeat(tag));
        assertEquals(0, Math.max(0, CrucibleNbtRules.readHeat(tag)));
    }

    @Test
    @DisplayName("1.20.1-style Tank compound is read when the new key is absent")
    void legacyTankIsRead() {
        CompoundTag legacyTank = new CompoundTag();
        legacyTank.putString(CrucibleNbtRules.LEGACY_FLUID_NAME, "minecraft:water");
        legacyTank.putInt(CrucibleNbtRules.LEGACY_AMOUNT, 1000);

        CompoundTag tag = new CompoundTag();
        tag.put(CrucibleNbtRules.LEGACY_TANK, legacyTank);
        AspectList aspects = new AspectList().add(Aspect.AIR, 7).add(Aspect.WATER, 3);
        aspects.writeToNBT(tag);

        FluidStack fluid = CrucibleNbtRules.readTank(tag);
        assertEquals(Fluids.WATER, fluid.getFluid());
        assertEquals(1000, fluid.getAmount());

        AspectList restored = new AspectList();
        restored.readFromNBT(tag);
        assertEquals(7, restored.getAmount(Aspect.AIR));
        assertEquals(3, restored.getAmount(Aspect.WATER));
    }

    @Test
    @DisplayName("flat 1.20.1 FluidTank fields are read as a fallback")
    void flatLegacyTankIsRead() {
        CompoundTag tag = new CompoundTag();
        tag.putString(CrucibleNbtRules.LEGACY_FLUID_NAME, "minecraft:water");
        tag.putInt(CrucibleNbtRules.LEGACY_AMOUNT, 750);

        FluidStack fluid = CrucibleNbtRules.readTank(tag);
        assertEquals(Fluids.WATER, fluid.getFluid());
        assertEquals(750, fluid.getAmount());
    }

    @Test
    @DisplayName("the current tank key round-trips and wins over a legacy Tank")
    void currentTankWins() {
        CompoundTag tag = new CompoundTag();
        CrucibleNbtRules.writeTank(tag, new FluidStack(Fluids.WATER, 400));
        assertEquals(Fluids.WATER, CrucibleNbtRules.readTank(tag).getFluid());
        assertEquals(400, CrucibleNbtRules.readTank(tag).getAmount());

        CompoundTag legacyTank = new CompoundTag();
        legacyTank.putString(CrucibleNbtRules.LEGACY_FLUID_NAME, "minecraft:water");
        legacyTank.putInt(CrucibleNbtRules.LEGACY_AMOUNT, 1000);
        tag.put(CrucibleNbtRules.LEGACY_TANK, legacyTank);

        // The new key is authoritative; the legacy compound is only a fallback.
        assertEquals(400, CrucibleNbtRules.readTank(tag).getAmount());
    }

    @Test
    @DisplayName("an empty/unknown legacy Tank reads as an empty stack")
    void malformedLegacyTank() {
        assertTrue(CrucibleNbtRules.readTank(new CompoundTag()).isEmpty());

        CompoundTag unknown = new CompoundTag();
        unknown.putString(CrucibleNbtRules.LEGACY_FLUID_NAME, "arcaneresearch:not_a_fluid");
        unknown.putInt(CrucibleNbtRules.LEGACY_AMOUNT, 10);
        CompoundTag tag = new CompoundTag();
        tag.put(CrucibleNbtRules.LEGACY_TANK, unknown);
        assertTrue(CrucibleNbtRules.readTank(tag).isEmpty());
    }

    @Test
    @DisplayName("aspects survive the same tag as the legacy tank")
    void aspectsRoundTrip() {
        CompoundTag tag = new CompoundTag();
        new AspectList().add(Aspect.FIRE, 2).add(Aspect.ORDER, 9).writeToNBT(tag);
        assertEquals(2, AspectListCodec.read(tag).getAmount(Aspect.FIRE));
        assertEquals(9, AspectListCodec.read(tag).getAmount(Aspect.ORDER));
    }
}
