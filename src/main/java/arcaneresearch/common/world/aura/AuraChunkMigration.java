package arcaneresearch.common.world.aura;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Migrates the aura stored in the chunk NBT by the 1.20.1 branch into
 * {@link AuraSavedData}.
 *
 * <p>26.4 chunk loading goes through {@link net.minecraft.world.level.chunk.storage.SerializableChunkData},
 * which parses only known fields and drops every unknown top-level key before
 * {@link net.neoforged.neoforge.event.level.ChunkDataEvent.Load} is posted. The legacy tag is therefore captured
 * from the raw tag in {@code SerializableChunkDataMixin} (before parsing) and consumed by
 * {@link AuraChunkHandler} when the chunk-load event arrives.</p>
 *
 * <p>Legacy layouts understood:</p>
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

    private record Key(ResourceKey<Level> dimension, long chunkPos) {
    }

    private static final Map<Key, LegacyAura> PENDING = new ConcurrentHashMap<>();

    private AuraChunkMigration() {
    }

    /**
     * Pure parser for the legacy aura tag. Returns {@code null} when the tag carries no legacy aura data.
     */
    public static @Nullable LegacyAura readLegacyAura(@Nullable CompoundTag data) {
        if (data == null) {
            return null;
        }
        CompoundTag arcaneresearch = data.getCompoundOrEmpty(LEGACY_ROOT);
        if (arcaneresearch.contains(LEGACY_AURA)) {
            CompoundTag aura = arcaneresearch.getCompoundOrEmpty(LEGACY_AURA);
            return new LegacyAura(
                    aura.getShortOr(TAG_BASE, (short) 0),
                    aura.getFloatOr(TAG_VIS, 0.0f),
                    aura.getFloatOr(TAG_FLUX, 0.0f));
        }
        CompoundTag legacy = data.getCompoundOrEmpty(LEGACY_ROOT_OLD);
        if (legacy.contains(TAG_BASE)) {
            return new LegacyAura(
                    legacy.getShortOr(TAG_BASE, (short) 0),
                    legacy.getFloatOr(TAG_VIS, 0.0f),
                    legacy.getFloatOr(TAG_FLUX, 0.0f));
        }
        return null;
    }

    /**
     * Called from the chunk-parse mixin with the raw chunk tag before it is reduced to
     * {@code SerializableChunkData}. No-op for chunks without legacy aura data.
     */
    public static void capture(ResourceKey<Level> dimension, @Nullable CompoundTag chunkData) {
        if (dimension == null || chunkData == null) {
            return;
        }
        LegacyAura aura = readLegacyAura(chunkData);
        if (aura == null) {
            return;
        }
        ChunkPos pos = new ChunkPos(
                chunkData.getIntOr("xPos", 0),
                chunkData.getIntOr("zPos", 0));
        PENDING.put(new Key(dimension, pos.pack()), aura);
    }

    /**
     * Takes (and removes) the captured legacy aura for a chunk, if any.
     */
    public static @Nullable LegacyAura consume(ResourceKey<Level> dimension, ChunkPos pos) {
        if (dimension == null || pos == null) {
            return null;
        }
        return PENDING.remove(new Key(dimension, pos.pack()));
    }

    /** Visible for tests. */
    static int pendingCount() {
        return PENDING.size();
    }
}
