package arcaneresearch.common.lib.network.wards;

import arcaneresearch.common.wards.WardControlState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

 
public class PacketWardControlToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketWardControlToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "ward_control_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketWardControlToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketWardControlToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final boolean controlDown;

    public PacketWardControlToServer(boolean controlDown) {
        this.controlDown = controlDown;
    }

    private PacketWardControlToServer(RegistryFriendlyByteBuf buf) {
        this.controlDown = buf.readBoolean();
    }

    public static void encode(PacketWardControlToServer packet, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(packet.controlDown);
    }

    public static PacketWardControlToServer decode(RegistryFriendlyByteBuf buf) {
        return new PacketWardControlToServer(buf);
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketWardControlToServer packet = this;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null) {
                WardControlState.set(player, packet.controlDown);
            }
        });
    }
}
