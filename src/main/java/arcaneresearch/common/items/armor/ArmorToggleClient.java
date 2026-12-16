package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.lib.events.KeyHandler;
import arcaneresearch.common.lib.network.PacketHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;









@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ArmorToggleClient {

    private ArmorToggleClient() {
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (KeyHandler.keyToggleArmor != null && KeyHandler.keyToggleArmor.consumeClick()) {
            PacketHandler.sendToServer(new ArmorToggle.TogglePacket());
        }
    }
}
