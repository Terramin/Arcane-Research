package arcaneresearch.common.lib.network.misc;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketNotificationToClient implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketNotificationToClient> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "notification_to_client"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketNotificationToClient> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketNotificationToClient::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final String key;

    public PacketNotificationToClient(String key) {
        this.key = key == null ? "" : key;
    }

    public static void encode(PacketNotificationToClient msg, RegistryFriendlyByteBuf buf) {
        buf.writeUtf(msg.key);
    }

    public static PacketNotificationToClient decode(RegistryFriendlyByteBuf buf) {
        return new PacketNotificationToClient(buf.readUtf(32767));
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketNotificationToClient msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (net.minecraft.client.Minecraft.getInstance().player == null) return;
                arcaneresearch.client.lib.PlayerNotifications.addNotification(Component.translatable(msg.key).getString());
            });
        }
    }
}
