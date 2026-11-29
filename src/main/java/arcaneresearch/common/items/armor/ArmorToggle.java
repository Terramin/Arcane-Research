package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.lib.events.KeyHandler;
import arcaneresearch.common.lib.network.PacketHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** U-key toggle for the global awakened-armor effect state. */
public final class ArmorToggle {
    private ArmorToggle() {
    }

    public record TogglePacket() {
    }

    @Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE,
            value = Dist.CLIENT)
    public static final class ClientTicks {
        private ClientTicks() {
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END && KeyHandler.keyToggleArmor.consumeClick()) {
                PacketHandler.ARMOR_TOGGLE.sendToServer(new TogglePacket());
            }
        }
    }
}
