package arcaneresearch.discovered.table;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.PacketHandler;

public class HexTableNetwork {

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static class ModEvents {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            register(event);
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(MsgPlaceAspect.TYPE, MsgPlaceAspect.STREAM_CODEC, MsgPlaceAspect::handle);
        registrar.playToServer(MsgCombine.TYPE, MsgCombine.STREAM_CODEC, MsgCombine::handle);
        registrar.playToClient(MsgSyncNote.TYPE, MsgSyncNote.STREAM_CODEC, MsgSyncNote::handle);
        registrar.playToServer(MsgDupe.TYPE, MsgDupe.STREAM_CODEC, MsgDupe::handle);
        registrar.playToServer(MsgEnsureHex.TYPE, MsgEnsureHex.STREAM_CODEC, MsgEnsureHex::handle);
        registrar.playToServer(MsgStudyTable.TYPE, MsgStudyTable.STREAM_CODEC, MsgStudyTable::handle);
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
