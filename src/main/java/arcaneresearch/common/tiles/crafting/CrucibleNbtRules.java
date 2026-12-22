package arcaneresearch.common.tiles.crafting;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Optional;

 
public final class CrucibleNbtRules {

     
    public static final String HEAT = "Heat";
     
    public static final String EMPTY = "Empty";

    /** Current (26.4) key of the water tank. */
    public static final String TANK = "tank";
    /** Legacy key written by Forge's FluidTank in 1.20.1 worlds. */
    public static final String LEGACY_TANK = "Tank";
    /** Legacy fluid id key inside {@link #LEGACY_TANK}. */
    public static final String LEGACY_FLUID_NAME = "FluidName";
    /** Legacy fluid amount key inside {@link #LEGACY_TANK}. */
    public static final String LEGACY_AMOUNT = "Amount";

    private CrucibleNbtRules() {
    }

     
    public static short readHeat(CompoundTag tag) {
        return tag.getShortOr(HEAT, (short)0);
    }

     
    public static void writeHeat(CompoundTag tag, int heat) {
        tag.putShort(HEAT, (short) clampHeat(heat));
    }

     
    public static int clampHeat(int heat) {
        return Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, heat));
    }

     
    public static boolean hasEmptyFlag(CompoundTag tag) {
        return tag.contains(EMPTY);
    }

    /** Writes the tank under the current key; the legacy layout is never written again. */
    public static void writeTank(CompoundTag tag, FluidStack fluid) {
        tag.store(TANK, FluidStack.OPTIONAL_CODEC, fluid);
    }

    /**
     * Reads the tank from the current key, falling back to the 1.20.1 layout
     * ({@code Tank: {FluidName, Amount, Tag}}) when the current key is absent.
     */
    public static FluidStack readTank(CompoundTag tag) {
        Optional<FluidStack> current = tag.read(TANK, FluidStack.OPTIONAL_CODEC);
        return current.isPresent() ? current.get() : readLegacyTank(tag);
    }

    /**
     * Reads a 1.20.1 Forge tank. Older data wraps it in a {@code Tank}
     * compound; the 1.20.1 code actually wrote the fluid fields flat
     * ({@code FluidName}/{@code Amount}/{@code Tag}) into the block-entity
     * tag, so both layouts are accepted. The old {@code Tag} held fluid NBT,
     * which has no lossless mapping to 26.4 data components; the crucible only
     * accepts water (a component-less fluid), so only fluid and amount are
     * restored.
     */
    public static FluidStack readLegacyTank(CompoundTag tag) {
        CompoundTag legacy = tag.getCompoundOrEmpty(LEGACY_TANK);
        if (legacy.isEmpty()) {
            legacy = tag;
        }
        Identifier fluidId = Identifier.tryParse(legacy.getStringOr(LEGACY_FLUID_NAME, ""));
        int amount = legacy.getIntOr(LEGACY_AMOUNT, 0);
        if (fluidId == null || amount <= 0) {
            return FluidStack.EMPTY;
        }
        Fluid fluid = BuiltInRegistries.FLUID.getValue(fluidId);
        if (fluid == null || fluid == Fluids.EMPTY) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(fluid, amount);
    }
}
