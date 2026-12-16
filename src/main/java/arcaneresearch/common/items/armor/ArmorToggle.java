package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.events.AwakenedArmorEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

 
public final class ArmorToggle {
    private ArmorToggle() {
    }

    public record TogglePacket() implements CustomPacketPayload {
        public static final Type<TogglePacket> TYPE = new Type<>(
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "armor_toggle"));
        public static final StreamCodec<FriendlyByteBuf, TogglePacket> STREAM_CODEC =
                StreamCodec.unit(new TogglePacket());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(TogglePacket packet, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                    AwakenedArmorEvents.setEnabled(player, !AwakenedArmorEvents.isEnabled(player));
                }
            });
        }
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static final class Network {
        private Network() {
        }

        @SubscribeEvent
        public static void register(RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToServer(TogglePacket.TYPE, TogglePacket.STREAM_CODEC, TogglePacket::handle);
        }
    }

}
