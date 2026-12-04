package arcaneresearch.common.lib.network;

import arcaneresearch.message.api.PacketStoryMessage;
import arcaneresearch.message.api.PacketStoryMessageAck;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.fx.*;
import arcaneresearch.common.lib.network.misc.*;
import arcaneresearch.common.lib.network.playerdata.*;
import arcaneresearch.common.lib.network.wards.PacketWardControlToServer;
import arcaneresearch.common.lib.network.wards.PacketWardSync;
import arcaneresearch.common.lib.network.tiles.PacketTileToClient;
import arcaneresearch.common.lib.network.tiles.PacketTileToServer;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    public static final SimpleChannel ARMOR_TOGGLE = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "armor_toggle"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
    public static final SimpleChannel SOUL_HEARTS = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "soulhearts"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
    public static final SimpleChannel SHADOWBEAM = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "shadowbeam"),
            () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
    private static int packetId = 0;

    private static int nextId() {
        return packetId++;
    }

    public static void init() {
        Arcaneresearch.LOGGER.info("Registering Arcaneresearch network packets");
        INSTANCE.messageBuilder(PacketSealToClient.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSealToClient::encode)
                .decoder(PacketSealToClient::decode)
                .consumerMainThread(PacketSealToClient::handle)
                .add();
        INSTANCE.messageBuilder(PacketSyncKnowledge.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncKnowledge::encode)
                .decoder(PacketSyncKnowledge::decode)
                .consumerMainThread(PacketSyncKnowledge::handle)
                .add();
        INSTANCE.messageBuilder(PacketSyncWarp.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncWarp::encode)
                .decoder(PacketSyncWarp::decode)
                .consumerMainThread(PacketSyncWarp::handle)
                .add();
        INSTANCE.messageBuilder(PacketWarpMessage.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketWarpMessage::encode)
                .decoder(PacketWarpMessage::decode)
                .consumerMainThread(PacketWarpMessage::handle)
                .add();
        INSTANCE.messageBuilder(PacketAuraToClient.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketAuraToClient::encode)
                .decoder(PacketAuraToClient::decode)
                .consumerMainThread(PacketAuraToClient::handle)
                .add();
        INSTANCE.messageBuilder(PacketTileToClient.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketTileToClient::encode)
                .decoder(PacketTileToClient::decode)
                .consumerMainThread(PacketTileToClient::handle)
                .add();
        INSTANCE.messageBuilder(PacketTileToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketTileToServer::encode)
                .decoder(PacketTileToServer::decode)
                .consumerMainThread(PacketTileToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXSlash.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXSlash::encode)
                .decoder(PacketFXSlash::decode)
                .consumerMainThread(PacketFXSlash::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXBlockArc.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXBlockArc::encode)
                .decoder(PacketFXBlockArc::decode)
                .consumerMainThread(PacketFXBlockArc::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXBlockBamf.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXBlockBamf::encode)
                .decoder(PacketFXBlockBamf::decode)
                .consumerMainThread(PacketFXBlockBamf::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXZap.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXZap::encode)
                .decoder(PacketFXZap::decode)
                .consumerMainThread(PacketFXZap::handle)
                .add();
        INSTANCE.messageBuilder(PacketCultistRitual.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketCultistRitual::encode)
                .decoder(PacketCultistRitual::decode)
                .consumerMainThread(PacketCultistRitual::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXBlockZap.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXBlockZap::encode)
                .decoder(PacketFXBlockZap::decode)
                .consumerMainThread(PacketFXBlockZap::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXNodeBolt.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXNodeBolt::encode)
                .decoder(PacketFXNodeBolt::decode)
                .consumerMainThread(PacketFXNodeBolt::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXEssentiaSource.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXEssentiaSource::encode)
                .decoder(PacketFXEssentiaSource::decode)
                .consumerMainThread(PacketFXEssentiaSource::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXShield.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXShield::encode)
                .decoder(PacketFXShield::decode)
                .consumerMainThread(PacketFXShield::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.playerdata.PacketRunicCharge.class,
                        nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(arcaneresearch.common.lib.network.playerdata.PacketRunicCharge::encode)
                .decoder(arcaneresearch.common.lib.network.playerdata.PacketRunicCharge::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.playerdata.PacketRunicCharge::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXWispZap.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXWispZap::encode)
                .decoder(PacketFXWispZap::decode)
                .consumerMainThread(PacketFXWispZap::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXFocusEffect.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXFocusEffect::encode)
                .decoder(PacketFXFocusEffect::decode)
                .consumerMainThread(PacketFXFocusEffect::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXFocusPartImpact.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXFocusPartImpact::encode)
                .decoder(PacketFXFocusPartImpact::decode)
                .consumerMainThread(PacketFXFocusPartImpact::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXFocusPartImpactBurst.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXFocusPartImpactBurst::encode)
                .decoder(PacketFXFocusPartImpactBurst::decode)
                .consumerMainThread(PacketFXFocusPartImpactBurst::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXInfusionSource.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXInfusionSource::encode)
                .decoder(PacketFXInfusionSource::decode)
                .consumerMainThread(PacketFXInfusionSource::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXInfusionStream.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXInfusionStream::encode)
                .decoder(PacketFXInfusionStream::decode)
                .consumerMainThread(PacketFXInfusionStream::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXPollute.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXPollute::encode)
                .decoder(PacketFXPollute::decode)
                .consumerMainThread(PacketFXPollute::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXBoreDig.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXBoreDig::encode)
                .decoder(PacketFXBoreDig::decode)
                .consumerMainThread(PacketFXBoreDig::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXScanSource.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXScanSource::encode)
                .decoder(PacketFXScanSource::decode)
                .consumerMainThread(PacketFXScanSource::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXSonic.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXSonic::encode)
                .decoder(PacketFXSonic::decode)
                .consumerMainThread(PacketFXSonic::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXBlockMist.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXBlockMist::encode)
                .decoder(PacketFXBlockMist::decode)
                .consumerMainThread(PacketFXBlockMist::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXMagicDustSparkles.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXMagicDustSparkles::encode)
                .decoder(PacketFXMagicDustSparkles::decode)
                .consumerMainThread(PacketFXMagicDustSparkles::handle)
                .add();
        INSTANCE.messageBuilder(PacketWardSync.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketWardSync::encode)
                .decoder(PacketWardSync::decode)
                .consumerMainThread(PacketWardSync::handle)
                .add();
        INSTANCE.messageBuilder(PacketWardControlToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketWardControlToServer::encode)
                .decoder(PacketWardControlToServer::decode)
                .consumerMainThread(PacketWardControlToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketSyncProgressToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketSyncProgressToServer::encode)
                .decoder(PacketSyncProgressToServer::decode)
                .consumerMainThread(PacketSyncProgressToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketSyncResearchFlagsToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketSyncResearchFlagsToServer::encode)
                .decoder(PacketSyncResearchFlagsToServer::decode)
                .consumerMainThread(PacketSyncResearchFlagsToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketFocusChangeToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketFocusChangeToServer::encode)
                .decoder(PacketFocusChangeToServer::decode)
                .consumerMainThread(PacketFocusChangeToServer::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.wand.PacketWandFocusChangeToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(arcaneresearch.common.lib.network.wand.PacketWandFocusChangeToServer::encode)
                .decoder(arcaneresearch.common.lib.network.wand.PacketWandFocusChangeToServer::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.wand.PacketWandFocusChangeToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketItemKeyToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketItemKeyToServer::encode)
                .decoder(PacketItemKeyToServer::decode)
                .consumerMainThread(PacketItemKeyToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketFocusNodesToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketFocusNodesToServer::encode)
                .decoder(PacketFocusNodesToServer::decode)
                .consumerMainThread(PacketFocusNodesToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketPlayerFlagToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketPlayerFlagToServer::encode)
                .decoder(PacketPlayerFlagToServer::decode)
                .consumerMainThread(PacketPlayerFlagToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketMiscEvent.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketMiscEvent::encode)
                .decoder(PacketMiscEvent::decode)
                .consumerMainThread(PacketMiscEvent::handle)
                .add();
        INSTANCE.messageBuilder(PacketKnowledgeGain.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketKnowledgeGain::encode)
                .decoder(PacketKnowledgeGain::decode)
                .consumerMainThread(PacketKnowledgeGain::handle)
                .add();
        INSTANCE.messageBuilder(PacketNotificationToClient.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketNotificationToClient::encode)
                .decoder(PacketNotificationToClient::decode)
                .consumerMainThread(PacketNotificationToClient::handle)
                .add();
        INSTANCE.messageBuilder(PacketSealFilterToClient.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSealFilterToClient::encode)
                .decoder(PacketSealFilterToClient::decode)
                .consumerMainThread(PacketSealFilterToClient::handle)
                .add();
        INSTANCE.messageBuilder(PacketBiomeChange.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketBiomeChange::encode)
                .decoder(PacketBiomeChange::decode)
                .consumerMainThread(PacketBiomeChange::handle)
                .add();
        INSTANCE.messageBuilder(PacketLogisticsRequestToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketLogisticsRequestToServer::encode)
                .decoder(PacketLogisticsRequestToServer::decode)
                .consumerMainThread(PacketLogisticsRequestToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketMiscStringToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketMiscStringToServer::encode)
                .decoder(PacketMiscStringToServer::decode)
                .consumerMainThread(PacketMiscStringToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketStartTheoryToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketStartTheoryToServer::encode)
                .decoder(PacketStartTheoryToServer::decode)
                .consumerMainThread(PacketStartTheoryToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketSelectThaumotoriumRecipeToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketSelectThaumotoriumRecipeToServer::encode)
                .decoder(PacketSelectThaumotoriumRecipeToServer::decode)
                .consumerMainThread(PacketSelectThaumotoriumRecipeToServer::handle)
                .add();
        INSTANCE.messageBuilder(PacketFocusNameToServer.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketFocusNameToServer::encode)
                .decoder(PacketFocusNameToServer::decode)
                .consumerMainThread(PacketFocusNameToServer::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.misc.PacketItemToClientContainer.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(arcaneresearch.common.lib.network.misc.PacketItemToClientContainer::encode)
                .decoder(arcaneresearch.common.lib.network.misc.PacketItemToClientContainer::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.misc.PacketItemToClientContainer::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.misc.PacketNote.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(arcaneresearch.common.lib.network.misc.PacketNote::encode)
                .decoder(arcaneresearch.common.lib.network.misc.PacketNote::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.misc.PacketNote::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.misc.PacketNote.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(arcaneresearch.common.lib.network.misc.PacketNote::encode)
                .decoder(arcaneresearch.common.lib.network.misc.PacketNote::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.misc.PacketNote::handle)
                .add();
        INSTANCE.messageBuilder(PacketStoryMessage.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketStoryMessage::encode)
                .decoder(PacketStoryMessage::decode)
                .consumerMainThread(PacketStoryMessage::handle)
                .add();
        INSTANCE.messageBuilder(PacketStoryMessageAck.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketStoryMessageAck::encode)
                .decoder(PacketStoryMessageAck::decode)
                .consumerMainThread(PacketStoryMessageAck::handle)
                .add();
        INSTANCE.messageBuilder(PacketFXTeleport.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketFXTeleport::encode)
                .decoder(PacketFXTeleport::decode)
                .consumerMainThread(PacketFXTeleport::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.fx.PacketFXVisDrain.class,
                        nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(arcaneresearch.common.lib.network.fx.PacketFXVisDrain::encode)
                .decoder(arcaneresearch.common.lib.network.fx.PacketFXVisDrain::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.fx.PacketFXVisDrain::handle)
                .add();
        INSTANCE.messageBuilder(arcaneresearch.common.lib.network.fx.PacketFXWardSparkle.class,
                        nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(arcaneresearch.common.lib.network.fx.PacketFXWardSparkle::encode)
                .decoder(arcaneresearch.common.lib.network.fx.PacketFXWardSparkle::decode)
                .consumerMainThread(arcaneresearch.common.lib.network.fx.PacketFXWardSparkle::handle)
                .add();
        ARMOR_TOGGLE.messageBuilder(arcaneresearch.common.items.armor.ArmorToggle.TogglePacket.class,
                        0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((packet, buf) -> {
                })
                .decoder(buf -> new arcaneresearch.common.items.armor.ArmorToggle.TogglePacket())
                .consumerMainThread((packet, supplier) -> {
                    ServerPlayer player = supplier.get().getSender();
                    if (player != null) {
                        arcaneresearch.common.lib.events.AwakenedArmorEvents.setEnabled(player,
                                !arcaneresearch.common.lib.events.AwakenedArmorEvents.isEnabled(player));
                    }
                    supplier.get().setPacketHandled(true);
                })
                .add();
        SOUL_HEARTS.messageBuilder(arcaneresearch.common.items.armor.SoulHearts.HeartsPayload.class,
                        0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((payload, buf) -> buf.writeVarInt(payload.hearts()))
                .decoder(buf -> new arcaneresearch.common.items.armor.SoulHearts.HeartsPayload(buf.readVarInt()))
                .consumerMainThread((payload, supplier) -> {
                    arcaneresearch.common.items.armor.SoulHearts.handleHeartsPayload(payload);
                    supplier.get().setPacketHandled(true);
                })
                .add();
        SHADOWBEAM.messageBuilder(arcaneresearch.common.items.wands.foci.Shadowbeam.BeamPayload.class,
                        0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(arcaneresearch.common.items.wands.foci.Shadowbeam.BeamPayload::encode)
                .decoder(arcaneresearch.common.items.wands.foci.Shadowbeam.BeamPayload::decode)
                .consumerMainThread((payload, supplier) -> {
                    arcaneresearch.client.fx.FXDispatcher fx = arcaneresearch.client.fx.FXDispatcher.INSTANCE;
                    for (int i = 0; i < payload.path.size(); i++) {
                        net.minecraft.world.phys.Vec3 point = payload.path.get(i);
                        fx.spark(point.x, point.y, point.z, 3.0F, 0.25F, 0.0F, 0.35F, 0.9F);
                        if (i % 3 == 0) {
                            fx.spark(point.x, point.y, point.z, 4.0F, 0.1F, 0.0F, 0.15F, 0.8F);
                        }
                    }
                    supplier.get().setPacketHandled(true);
                })
                .add();
        Arcaneresearch.LOGGER.info("Arcaneresearch network packets registered");
    }

    public static <MSG> void sendToPlayer(MSG packet, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static <MSG> void sendToAll(MSG packet) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), packet);
    }

    public static <MSG> void sendToAllTracking(MSG packet, net.minecraft.world.entity.Entity entity) {
        INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }

    public static <MSG> void sendToServer(MSG packet) {
        INSTANCE.sendToServer(packet);
    }

    public static <MSG> void sendToNear(MSG packet, PacketDistributor.TargetPoint targetPoint) {
        INSTANCE.send(PacketDistributor.NEAR.with(() -> targetPoint), packet);
    }

    public static <MSG> void sendToDimension(MSG packet, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
        INSTANCE.send(PacketDistributor.DIMENSION.with(() -> dimension), packet);
    }

    public static <MSG> void sendToAllTracking(MSG packet, BlockEntity blockEntity) {
        if (blockEntity.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = blockEntity.getBlockPos();
            serverLevel.getChunkSource().chunkMap.getPlayers(
                    new net.minecraft.world.level.ChunkPos(pos), false
            ).forEach(player -> sendToPlayer(packet, player));
        }
    }

    public static <MSG> void sendToAllTrackingChunk(MSG packet, ServerLevel level, BlockPos pos) {
        INSTANCE.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)), packet);
    }
}
