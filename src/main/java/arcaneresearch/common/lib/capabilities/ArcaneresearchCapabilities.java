package arcaneresearch.common.lib.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.common.golems.seals.SealHandler;
import arcaneresearch.discovered.scan.ScanWallet;

import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class ArcaneresearchCapabilities {
    public static final EntityCapability<IPlayerKnowledge, Void> KNOWLEDGE =
            arcaneresearch.api.capabilities.ArcaneresearchCapabilities.KNOWLEDGE;
    public static final EntityCapability<IPlayerWarp, Void> WARP =
            arcaneresearch.api.capabilities.ArcaneresearchCapabilities.WARP;
    public static final BlockCapability<IRiftJar, @Nullable Direction> RIFT_JAR = BlockCapability.createSided(
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "rift_jar"), IRiftJar.class);
    public static final Identifier KNOWLEDGE_ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "knowledge");
    public static final Identifier WARP_ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "warp");

    private static final String DEATH_BACKUP = "arcaneresearch_death_backup";




    private static final String[] ROOT_KEYS = {
            "TC.RunicCharge",
            "arcaneresearch_armor_disabled",
            "arcaneresearch_armor_flight_granted"
    };

    @Nullable
    public static IPlayerKnowledge getKnowledge(Player player) {
        return player.getCapability(KNOWLEDGE);
    }

    @Nullable
    public static IPlayerWarp getWarp(Player player) {
        return player.getCapability(WARP);
    }

    public static boolean isResearchKnown(Player player, String research) {
        IPlayerKnowledge knowledge = getKnowledge(player);
        return knowledge != null && knowledge.isResearchKnown(research);
    }

    public static boolean isResearchComplete(Player player, String research) {
        IPlayerKnowledge knowledge = getKnowledge(player);
        return knowledge != null && knowledge.isResearchComplete(research);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        try {
            CompoundTag snapshot = new CompoundTag();
            IPlayerKnowledge knowledge = getKnowledge(player);
            if (knowledge != null) {
                snapshot.put("knowledge", knowledge.serializeNBT());
            }
            IPlayerWarp warp = getWarp(player);
            if (warp != null) {
                snapshot.put("warp", warp.serializeNBT());
            }
            snapshot.put("wallet", ScanWallet.serialize(player));
            CompoundTag rootData = player.getPersistentData();
            for (String key : ROOT_KEYS) {
                if (rootData.contains(key)) {
                    snapshot.put("root:" + key, rootData.get(key).copy());
                }
            }

            persisted(player).put(DEATH_BACKUP, snapshot);
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("Could not snapshot player [{}] research data on death",
                    player.getName().getString(), e);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }
        try {
            IPlayerKnowledge oldKnowledge = getKnowledge(event.getOriginal());
            IPlayerKnowledge newKnowledge = getKnowledge(event.getEntity());
            if (oldKnowledge != null && newKnowledge != null) {
                newKnowledge.deserializeNBT(oldKnowledge.serializeNBT());
            }
            IPlayerWarp oldWarp = getWarp(event.getOriginal());
            IPlayerWarp newWarp = getWarp(event.getEntity());
            if (oldWarp != null && newWarp != null) {
                newWarp.deserializeNBT(oldWarp.serializeNBT());
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("Could not clone player [{}] knowledge when respawning",
                    event.getOriginal().getName().getString(), e);
        }
        restoreDeathSnapshot(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            restoreDeathSnapshot(serverPlayer);
            syncAll(serverPlayer);
            net.minecraft.server.MinecraftServer server = serverPlayer.level().getServer();
            if (server != null) {


                server.submit(() -> {
                    if (!serverPlayer.isRemoved() && serverPlayer.connection != null) {
                        syncAll(serverPlayer);
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            KnowledgeMigration.migrateOnLogin(serverPlayer);
            syncAll(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            syncAll(serverPlayer);
        }
    }

    private static CompoundTag persisted(Player player) {
        CompoundTag persistent = player.getPersistentData();
        CompoundTag persisted = persistent.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        persistent.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    private static void restoreDeathSnapshot(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        try {
            CompoundTag snapshot = persisted(player).getCompoundOrEmpty(DEATH_BACKUP);
            if (snapshot.isEmpty()) {
                return;
            }
            if (snapshot.contains("knowledge")) {
                IPlayerKnowledge knowledge = getKnowledge(player);
                if (knowledge != null) {
                    knowledge.deserializeNBT(snapshot.getCompoundOrEmpty("knowledge"));
                }
            }
            if (snapshot.contains("warp")) {
                IPlayerWarp warp = getWarp(player);
                if (warp != null) {
                    warp.deserializeNBT(snapshot.getCompoundOrEmpty("warp"));
                }
            }
            if (snapshot.contains("wallet")) {
                ScanWallet.restore(player, snapshot.getCompoundOrEmpty("wallet"));
            }
            for (String key : ROOT_KEYS) {
                String snapshotKey = "root:" + key;
                if (snapshot.contains(snapshotKey)) {
                    player.getPersistentData().put(key, snapshot.get(snapshotKey).copy());
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("Could not restore player [{}] research snapshot after death",
                    player.getName().getString(), e);
        }
    }

    private static void syncAll(net.minecraft.server.level.ServerPlayer serverPlayer) {
        IPlayerKnowledge knowledge = getKnowledge(serverPlayer);
        if (knowledge != null) {
            knowledge.sync(serverPlayer);
        }
        IPlayerWarp warp = getWarp(serverPlayer);
        if (warp != null) {
            warp.sync(serverPlayer);
        }
        SealHandler.syncAllSealsToPlayer(serverPlayer);
        syncScanWallet(serverPlayer);
    }

    private static void syncScanWallet(net.minecraft.server.level.ServerPlayer serverPlayer) {
        try {
            arcaneresearch.discovered.scan.MsgWalletRequest.push(serverPlayer);
        } catch (Exception ignored) {

        }
    }
}
