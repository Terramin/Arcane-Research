package arcaneresearch.discovered.scan;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.PacketHandler;

public class ScanNetwork {

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static class ModEvents {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            register(event);
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(MsgStudyComplete.TYPE, MsgStudyComplete.STREAM_CODEC, MsgStudyComplete::handle);
        registrar.playToClient(MsgStudyReward.TYPE, MsgStudyReward.STREAM_CODEC, MsgStudyReward::handle);
        registrar.playToClient(MsgWalletSync.TYPE, MsgWalletSync.STREAM_CODEC, MsgWalletSync::handle);
        registrar.playToServer(MsgWalletRequest.TYPE, MsgWalletRequest.STREAM_CODEC, MsgWalletRequest::handle);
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
