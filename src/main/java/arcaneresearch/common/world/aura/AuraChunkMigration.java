package arcaneresearch.common.world.aura;

import net.minecraft.nbt.CompoundTag;

/**
 * Reads the aura stored in the chunk NBT by this branch (the layout a 1.20.1 world carries after an
 * upgrade to 26.4). Pure parsing only, so it is unit testable without a running server.
 *
 * <pre>
 *   arcaneresearch: { aura: { base: short, vis: float, flux: float } }
 *   Arcaneresearch: { base: short, vis: float, flux: float }
 * </pre>
 */
public final class AuraChunkMigration {

    public static final String LEGACY_ROOT = "arcaneresearch";
    public static final String LEGACY_AURA = "aura";
    public static final String LEGACY_ROOT_OLD = "Arcaneresearch";
    public static final String TAG_BASE = "base";
    public static final String TAG_VIS = "vis";
    public static final String TAG_FLUX = "flux";

    public record LegacyAura(short base, float vis, float flux) {
    }

    private AuraChunkMigration() {
    }

    /**
     * Returns {@code null} when the tag carries no legacy aura data.
     */
    public static LegacyAura readLegacyAura(CompoundTag data) {
        if (data == null) {
            return null;
        }
        if (data.contains(LEGACY_ROOT)) {
            CompoundTag arcaneresearchData = data.getCompound(LEGACY_ROOT);
            if (arcaneresearchData.contains(LEGACY_AURA)) {
                CompoundTag auraData = arcaneresearchData.getCompound(LEGACY_AURA);
                return new LegacyAura(
                        auraData.getShort(TAG_BASE),
                        auraData.getFloat(TAG_VIS),
                        auraData.getFloat(TAG_FLUX));
            }
        }
        if (data.contains(LEGACY_ROOT_OLD)) {
            CompoundTag arcaneresearchData = data.getCompound(LEGACY_ROOT_OLD);
            if (arcaneresearchData.contains(TAG_BASE)) {
                return new LegacyAura(
                        arcaneresearchData.getShort(TAG_BASE),
                        arcaneresearchData.contains(TAG_VIS) ? arcaneresearchData.getFloat(TAG_VIS) : 0.0f,
                        arcaneresearchData.contains(TAG_FLUX) ? arcaneresearchData.getFloat(TAG_FLUX) : 0.0f);
            }
        }
        return null;
    }
}
