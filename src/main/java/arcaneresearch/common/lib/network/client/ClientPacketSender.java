package arcaneresearch.common.lib.network.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.PacketHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;









@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ClientPacketSender {
    private ClientPacketSender() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        PacketHandler.setServerPacketSender(payload ->
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(payload));
    }
}
