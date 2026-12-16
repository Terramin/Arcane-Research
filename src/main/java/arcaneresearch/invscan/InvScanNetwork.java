package arcaneresearch.invscan;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.PacketHandler;

public class InvScanNetwork {

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onPlayerLoggedIn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                InvScanServer.sendScannedSync(serverPlayer);
            }
        }

        @SubscribeEvent
        public static void onPlayerRespawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                InvScanServer.sendScannedSync(serverPlayer);
            }
        }
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static class ModEvents {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            register(event);
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(MsgScanSlot.TYPE, MsgScanSlot.STREAM_CODEC, MsgScanSlot::handle);
        registrar.playToServer(MsgScanSelf.TYPE, MsgScanSelf.STREAM_CODEC, MsgScanSelf::handle);
        registrar.playToClient(MsgScannedSync.TYPE, MsgScannedSync.STREAM_CODEC, MsgScannedSync::handle);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        
        
        
        
        PacketHandler.sendToServer(payload);
    }

    public static void sendToPlayer(CustomPacketPayload payload, ServerPlayer player) {
        if (player != null) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
