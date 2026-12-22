package arcaneresearch.common.lib.capabilities;

import java.util.Map;
import java.util.Optional;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.research.knowledge.KnowledgeDataSerializer;
import arcaneresearch.api.research.knowledge.KnowledgeKey;
import arcaneresearch.api.research.knowledge.PlayerKnowledgeData;
import org.jetbrains.annotations.Nullable;

/**
 * One-time import of research knowledge from a 1.20.1 world.
 *
 * <p>1.20.1 stored the knowledge capability in Forge's
 * {@code ForgeCaps} compound of the player data, keyed by the capability id
 * {@code arcaneresearch:knowledge}; 26.4 stores it in a data attachment. The
 * legacy payload itself is the same versioned {@link KnowledgeDataSerializer}
 * format, so only the wrapper has to be unwrapped - the serializer's legacy
 * reader already understands old saves.</p>
 *
 * <p>The import runs on login, reads the player data file before the first
 * save rewrites it (a save drops {@code ForgeCaps}), and merges instead of
 * replacing so it can never overwrite newer data. A marker in the player's
 * persisted data makes it one-time even if the file survives a crashed
 * session.</p>
 */
public final class KnowledgeMigration {

    /** Root key Forge used for capability data in the player tag. */
    public static final String FORGE_CAPS_TAG = "ForgeCaps";

    /** Capability id 1.20.1 registered the knowledge provider under. */
    public static final String KNOWLEDGE_CAPABILITY = "arcaneresearch:knowledge";

    /** Persisted marker set once the import ran for a player. */
    public static final String MIGRATED_MARKER = "arcaneresearch_knowledge_migrated";

    private KnowledgeMigration() {
    }

    /**
     * Extracts the knowledge payload from a saved {@code ForgeCaps} compound.
     *
     * @param forgeCaps the {@code ForgeCaps} tag, may be {@code null}
     * @return the capability payload, or {@code null} when there is none
     */
    public static @Nullable CompoundTag legacyKnowledge(@Nullable CompoundTag forgeCaps) {
        if (forgeCaps == null) {
            return null;
        }
        CompoundTag payload = forgeCaps.getCompoundOrEmpty(KNOWLEDGE_CAPABILITY);
        return payload.isEmpty() ? null : payload;
    }

    /**
     * Extracts the knowledge payload from a whole saved player tag.
     *
     * @param playerData root player tag, may be {@code null}
     * @return the capability payload, or {@code null} when there is none
     */
    public static @Nullable CompoundTag legacyKnowledgeFromPlayerData(@Nullable CompoundTag playerData) {
        if (playerData == null) {
            return null;
        }
        return legacyKnowledge(playerData.getCompoundOrEmpty(FORGE_CAPS_TAG));
    }

    /**
     * Merges a legacy payload into the current model.
     *
     * <p>Research that is already known keeps its current stage and flags;
     * knowledge pools keep the larger amount (the legacy value can only be
     * older, so taking the max never loses progress); new presented
     * discoveries are added.</p>
     *
     * @param target current model, modified in place
     * @param legacyPayload payload produced by 1.20.1
     * @return {@code true} when anything was imported
     */
    public static boolean merge(PlayerKnowledgeData target, @Nullable CompoundTag legacyPayload) {
        if (target == null || legacyPayload == null || legacyPayload.isEmpty()) {
            return false;
        }
        PlayerKnowledgeData legacy = KnowledgeDataSerializer.read(legacyPayload);
        boolean changed = false;
        for (String key : legacy.getResearchList()) {
            if (!target.isResearchKnown(key)) {
                target.restoreResearch(key, legacy.getResearchState(key));
                changed = true;
            }
        }
        for (Map.Entry<KnowledgeKey, Integer> entry : legacy.knowledgeEntries().entrySet()) {
            int current = target.knowledgeEntries().getOrDefault(entry.getKey(), 0);
            if (entry.getValue() != null && entry.getValue() > current) {
                target.restoreKnowledge(entry.getKey(), entry.getValue());
                changed = true;
            }
        }
        for (String key : legacy.getPresentedDiscoveries()) {
            if (target.addPresentedDiscovery(key)) {
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Runs the import once for a logging-in player.
     *
     * @param player joining player
     */
    public static void migrateOnLogin(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        CompoundTag persistent = player.getPersistentData();
        CompoundTag persisted = persistent.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        if (persisted.getBooleanOr(MIGRATED_MARKER, false)) {
            return;
        }
        net.minecraft.server.MinecraftServer server = player.level().getServer();
        if (server == null) {
            return;
        }
        try {
            Optional<CompoundTag> saved = server.getPlayerList().loadPlayerData(
                    new net.minecraft.server.players.NameAndId(
                            player.getUUID(), player.getName().getString()));
            if (saved.isEmpty()) {
                return;
            }
            CompoundTag legacy = legacyKnowledgeFromPlayerData(saved.get());
            if (legacy == null) {
                return;
            }
            IPlayerKnowledge knowledge = player.getCapability(ArcaneresearchCapabilities.KNOWLEDGE);
            if (!(knowledge instanceof PlayerKnowledge.DefaultImpl impl)) {
                return;
            }
            if (impl.migrateLegacy(legacy)) {
                impl.sync(player);
                Arcaneresearch.LOGGER.info("Migrated 1.20.1 research knowledge for {}",
                        player.getName().getString());
            }
            persisted.putBoolean(MIGRATED_MARKER, true);
            persistent.put(Player.PERSISTED_NBT_TAG, persisted);
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Could not migrate 1.20.1 research knowledge for {}",
                    player.getName().getString(), e);
        }
    }
}
