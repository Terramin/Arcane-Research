package arcaneresearch.common.lib.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.common.golems.seals.SealHandler;
import arcaneresearch.discovered.scan.ScanWallet;

@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ArcaneresearchCapabilities {
    public static final Capability<IPlayerKnowledge> KNOWLEDGE = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<IPlayerWarp> WARP = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final Capability<IRiftJar> RIFT_JAR = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final ResourceLocation KNOWLEDGE_ID = ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "knowledge");
    public static final ResourceLocation WARP_ID = ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "warp");
    /** Death snapshot inside {@link Player#PERSISTED_NBT_TAG}, which vanilla copies to the respawned player. */
    private static final String DEATH_BACKUP = "arcaneresearch_death_backup";
    /**
     * Root-level ForgeData keys that vanilla does NOT copy on respawn (only PlayerPersisted is).
     * Stored in the death snapshot under "root:&lt;key&gt;".
     */
    private static final String[] ROOT_KEYS = {
            "TC.RunicCharge",
            "arcaneresearch_armor_disabled",
            "arcaneresearch_armor_flight_granted"
    };

    public static LazyOptional<IPlayerKnowledge> getKnowledge(Player player) {
        return player.getCapability(KNOWLEDGE);
    }

    public static LazyOptional<IPlayerWarp> getWarp(Player player) {
        return player.getCapability(WARP);
    }

    public static boolean isResearchKnown(Player player, String research) {
        return getKnowledge(player)
                .map(k -> k.isResearchKnown(research))
                .orElse(false);
    }

    public static boolean isResearchComplete(Player player, String research) {
        return getKnowledge(player)
                .map(k -> k.isResearchComplete(research))
                .orElse(false);
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(KNOWLEDGE).isPresent()) {
                event.addCapability(KNOWLEDGE_ID, new PlayerKnowledge.Provider());
            }
            if (!event.getObject().getCapability(WARP).isPresent()) {
                event.addCapability(WARP_ID, new PlayerWarp.Provider());
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        try {
            CompoundTag snapshot = new CompoundTag();
            getKnowledge(player).ifPresent(k -> snapshot.put("knowledge", k.serializeNBT()));
            getWarp(player).ifPresent(w -> snapshot.put("warp", w.serializeNBT()));
            snapshot.put("wallet", ScanWallet.serialize(player));
            CompoundTag rootData = player.getPersistentData();
            for (String key : ROOT_KEYS) {
                if (rootData.contains(key)) {
                    snapshot.put("root:" + key, rootData.get(key).copy());
                }
            }
            // PlayerPersisted is copied to the respawned player by vanilla restoreFrom().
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
            event.getOriginal().getCapability(KNOWLEDGE).ifPresent(oldKnowledge -> event.getEntity().getCapability(KNOWLEDGE).ifPresent(newKnowledge -> newKnowledge.deserializeNBT(oldKnowledge.serializeNBT())));
            event.getOriginal().getCapability(WARP).ifPresent(oldWarp -> event.getEntity().getCapability(WARP).ifPresent(newWarp -> newWarp.deserializeNBT(oldWarp.serializeNBT())));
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
                // The client installs a fresh LocalPlayer on respawn; re-send one tick later
                // so the sync packets cannot be dropped on the old client-side player.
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
        CompoundTag persisted = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        persistent.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    private static void restoreDeathSnapshot(Player player) {
        if (player == null || player.level().isClientSide) {
            return;
        }
        try {
            CompoundTag snapshot = persisted(player).getCompound(DEATH_BACKUP);
            if (snapshot.isEmpty()) {
                return;
            }
            if (snapshot.contains("knowledge", Tag.TAG_COMPOUND)) {
                getKnowledge(player).ifPresent(k -> k.deserializeNBT(snapshot.getCompound("knowledge")));
            }
            if (snapshot.contains("warp", Tag.TAG_COMPOUND)) {
                getWarp(player).ifPresent(w -> w.deserializeNBT(snapshot.getCompound("warp")));
            }
            if (snapshot.contains("wallet", Tag.TAG_COMPOUND)) {
                ScanWallet.restore(player, snapshot.getCompound("wallet"));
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
        getKnowledge(serverPlayer).ifPresent(k -> k.sync(serverPlayer));
        getWarp(serverPlayer).ifPresent(w -> w.sync(serverPlayer));
        SealHandler.syncAllSealsToPlayer(serverPlayer);
        syncScanWallet(serverPlayer);
    }

    private static void syncScanWallet(net.minecraft.server.level.ServerPlayer serverPlayer) {
        try {
            arcaneresearch.discovered.scan.MsgWalletRequest.push(serverPlayer);
        } catch (Exception ignored) {
            // Wallet sync is best-effort; server-side persistent data is the source of truth.
        }
    }
}
