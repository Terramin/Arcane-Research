package arcaneresearch.common.lib.network.playerdata;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketRunicCharge implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketRunicCharge> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "runic_charge"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketRunicCharge> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketRunicCharge::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int playerId;
    private final int charge;
    private final int max;

    public PacketRunicCharge() {
        this.playerId = 0;
        this.charge = 0;
        this.max = 0;
    }

    public PacketRunicCharge(int playerId, int charge, int max) {
        this.playerId = playerId;
        this.charge = charge;
        this.max = max;
    }

    public static void encode(PacketRunicCharge msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.playerId);
        buf.writeInt(msg.charge);
        buf.writeInt(msg.max);
    }

    public static PacketRunicCharge decode(RegistryFriendlyByteBuf buf) {
        return new PacketRunicCharge(buf.readInt(), buf.readInt(), buf.readInt());
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketRunicCharge msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> arcaneresearch.client.lib.events.RunicShieldHud.applySync(
                    msg.playerId, msg.charge, msg.max));
        }
    }
}
