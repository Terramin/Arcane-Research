package arcaneresearch.common.lib.network;

import arcaneresearch.message.api.PacketStoryMessage;
import arcaneresearch.message.api.PacketStoryMessageAck;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.fx.*;
import arcaneresearch.common.lib.network.misc.*;
import arcaneresearch.common.lib.network.playerdata.*;
import arcaneresearch.common.lib.network.wards.PacketWardControlToServer;
import arcaneresearch.common.lib.network.wards.PacketWardSync;
import arcaneresearch.common.lib.network.tiles.PacketTileToClient;
import arcaneresearch.common.lib.network.tiles.PacketTileToServer;
import arcaneresearch.common.lib.network.wand.PacketWandFocusChangeToServer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class PacketHandler {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(PacketSealToClient.TYPE, PacketSealToClient.STREAM_CODEC, PacketSealToClient::handle);
        registrar.playToClient(PacketSyncKnowledge.TYPE, PacketSyncKnowledge.STREAM_CODEC);
        registrar.playToClient(PacketSyncWarp.TYPE, PacketSyncWarp.STREAM_CODEC);
        registrar.playToClient(PacketWarpMessage.TYPE, PacketWarpMessage.STREAM_CODEC);
        registrar.playToClient(PacketAuraToClient.TYPE, PacketAuraToClient.STREAM_CODEC);
        registrar.playToClient(PacketTileToClient.TYPE, PacketTileToClient.STREAM_CODEC);
        registrar.playToServer(PacketTileToServer.TYPE, PacketTileToServer.STREAM_CODEC, PacketTileToServer::handle);
        registrar.playToClient(PacketFXSlash.TYPE, PacketFXSlash.STREAM_CODEC);
        registrar.playToClient(PacketFXBlockArc.TYPE, PacketFXBlockArc.STREAM_CODEC);
        registrar.playToClient(PacketFXBlockBamf.TYPE, PacketFXBlockBamf.STREAM_CODEC);
        registrar.playToClient(PacketFXZap.TYPE, PacketFXZap.STREAM_CODEC);
        registrar.playToClient(PacketCultistRitual.TYPE, PacketCultistRitual.STREAM_CODEC);
        registrar.playToClient(PacketFXBlockZap.TYPE, PacketFXBlockZap.STREAM_CODEC);
        registrar.playToClient(PacketFXNodeBolt.TYPE, PacketFXNodeBolt.STREAM_CODEC);
        registrar.playToClient(PacketFXEssentiaSource.TYPE, PacketFXEssentiaSource.STREAM_CODEC);
        registrar.playToClient(PacketFXShield.TYPE, PacketFXShield.STREAM_CODEC);
        registrar.playToClient(PacketRunicCharge.TYPE, PacketRunicCharge.STREAM_CODEC);
        registrar.playToClient(PacketFXWispZap.TYPE, PacketFXWispZap.STREAM_CODEC);
        registrar.playToClient(PacketFXFocusEffect.TYPE, PacketFXFocusEffect.STREAM_CODEC);
        registrar.playToClient(PacketFXFocusPartImpact.TYPE, PacketFXFocusPartImpact.STREAM_CODEC);
        registrar.playToClient(PacketFXFocusPartImpactBurst.TYPE, PacketFXFocusPartImpactBurst.STREAM_CODEC);
        registrar.playToClient(PacketFXInfusionSource.TYPE, PacketFXInfusionSource.STREAM_CODEC);
        registrar.playToClient(PacketFXInfusionStream.TYPE, PacketFXInfusionStream.STREAM_CODEC);
        registrar.playToClient(PacketFXPollute.TYPE, PacketFXPollute.STREAM_CODEC);
        registrar.playToClient(PacketFXBoreDig.TYPE, PacketFXBoreDig.STREAM_CODEC);
        registrar.playToClient(PacketFXScanSource.TYPE, PacketFXScanSource.STREAM_CODEC);
        registrar.playToClient(PacketFXSonic.TYPE, PacketFXSonic.STREAM_CODEC);
        registrar.playToClient(PacketFXBlockMist.TYPE, PacketFXBlockMist.STREAM_CODEC);
        registrar.playToClient(PacketFXMagicDustSparkles.TYPE, PacketFXMagicDustSparkles.STREAM_CODEC);
        registrar.playToClient(PacketWardSync.TYPE, PacketWardSync.STREAM_CODEC);
        registrar.playToServer(PacketWardControlToServer.TYPE, PacketWardControlToServer.STREAM_CODEC, PacketWardControlToServer::handle);
        registrar.playToServer(PacketSyncProgressToServer.TYPE, PacketSyncProgressToServer.STREAM_CODEC, PacketSyncProgressToServer::handle);
        registrar.playToServer(PacketSyncResearchFlagsToServer.TYPE, PacketSyncResearchFlagsToServer.STREAM_CODEC, PacketSyncResearchFlagsToServer::handle);
        registrar.playToServer(PacketFocusChangeToServer.TYPE, PacketFocusChangeToServer.STREAM_CODEC, PacketFocusChangeToServer::handle);
        registrar.playToServer(PacketWandFocusChangeToServer.TYPE, PacketWandFocusChangeToServer.STREAM_CODEC, PacketWandFocusChangeToServer::handle);
        registrar.playToServer(PacketItemKeyToServer.TYPE, PacketItemKeyToServer.STREAM_CODEC, PacketItemKeyToServer::handle);
        registrar.playToServer(PacketFocusNodesToServer.TYPE, PacketFocusNodesToServer.STREAM_CODEC, PacketFocusNodesToServer::handle);
        registrar.playToServer(PacketPlayerFlagToServer.TYPE, PacketPlayerFlagToServer.STREAM_CODEC, PacketPlayerFlagToServer::handle);
        registrar.playToClient(PacketMiscEvent.TYPE, PacketMiscEvent.STREAM_CODEC);
        registrar.playToClient(PacketKnowledgeGain.TYPE, PacketKnowledgeGain.STREAM_CODEC);
        registrar.playToClient(PacketNotificationToClient.TYPE, PacketNotificationToClient.STREAM_CODEC);
        registrar.playToClient(PacketSealFilterToClient.TYPE, PacketSealFilterToClient.STREAM_CODEC);
        registrar.playToClient(PacketBiomeChange.TYPE, PacketBiomeChange.STREAM_CODEC);
        registrar.playToServer(PacketLogisticsRequestToServer.TYPE, PacketLogisticsRequestToServer.STREAM_CODEC, PacketLogisticsRequestToServer::handle);
        registrar.playToServer(PacketMiscStringToServer.TYPE, PacketMiscStringToServer.STREAM_CODEC, PacketMiscStringToServer::handle);
        registrar.playToServer(PacketStartTheoryToServer.TYPE, PacketStartTheoryToServer.STREAM_CODEC, PacketStartTheoryToServer::handle);
        registrar.playToServer(PacketSelectThaumotoriumRecipeToServer.TYPE, PacketSelectThaumotoriumRecipeToServer.STREAM_CODEC, PacketSelectThaumotoriumRecipeToServer::handle);
        registrar.playToServer(PacketFocusNameToServer.TYPE, PacketFocusNameToServer.STREAM_CODEC, PacketFocusNameToServer::handle);
        registrar.playToClient(PacketItemToClientContainer.TYPE, PacketItemToClientContainer.STREAM_CODEC);
        registrar.playBidirectional(PacketNote.TYPE, PacketNote.STREAM_CODEC, PacketNote::handle);

        registrar.playToClient(PacketStoryMessage.TYPE, PacketStoryMessage.STREAM_CODEC, PacketStoryMessage::handle);
        registrar.playToServer(PacketStoryMessageAck.TYPE, PacketStoryMessageAck.STREAM_CODEC, PacketStoryMessageAck::handle);
        registrar.playToClient(PacketFXTeleport.TYPE, PacketFXTeleport.STREAM_CODEC);
        registrar.playToClient(PacketFXVisDrain.TYPE, PacketFXVisDrain.STREAM_CODEC);
        registrar.playToClient(PacketFXWardSparkle.TYPE, PacketFXWardSparkle.STREAM_CODEC);
    }

     
    public record TargetPoint(double x, double y, double z, double r, ResourceKey<Level> dimension) {}

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToPlayer(MSG packet, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToAll(MSG packet) {
        PacketDistributor.sendToAllPlayers(packet);
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToAllTracking(MSG packet, net.minecraft.world.entity.Entity entity) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, packet);
    }






    @FunctionalInterface
    public interface ServerPacketSender {
        void send(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload);
    }

    private static ServerPacketSender serverPacketSender = payload -> {
    };

    public static void setServerPacketSender(ServerPacketSender sender) {
        serverPacketSender = sender;
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToServer(MSG packet) {
        serverPacketSender.send(packet);
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToNear(MSG packet, TargetPoint targetPoint) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        ServerLevel level = server.getLevel(targetPoint.dimension());
        if (level == null) return;
        PacketDistributor.sendToPlayersNear(level, null, targetPoint.x(), targetPoint.y(), targetPoint.z(), targetPoint.r(), packet);
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToDimension(MSG packet, ResourceKey<Level> dimension) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        ServerLevel level = server.getLevel(dimension);
        if (level != null) PacketDistributor.sendToPlayersInDimension(level, packet);
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToAllTracking(MSG packet, BlockEntity blockEntity) {
        if (blockEntity.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = blockEntity.getBlockPos();
            serverLevel.getChunkSource().chunkMap.getPlayers(
                    net.minecraft.world.level.ChunkPos.containing(pos), false
            ).forEach(player -> sendToPlayer(packet, player));
        }
    }

    public static <MSG extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> void sendToAllTrackingChunk(MSG packet, ServerLevel level, BlockPos pos) {
        PacketDistributor.sendToPlayersTrackingChunk(level, net.minecraft.world.level.ChunkPos.containing(pos), packet);
    }
}