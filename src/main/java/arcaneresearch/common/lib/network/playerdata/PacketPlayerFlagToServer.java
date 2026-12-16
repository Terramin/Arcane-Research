package arcaneresearch.common.lib.network.playerdata;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketPlayerFlagToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketPlayerFlagToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "player_flag_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketPlayerFlagToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketPlayerFlagToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    public static final byte FLAG_RESET_FALL_DISTANCE = 1;
    private final byte flag;

    public PacketPlayerFlagToServer(int flag) {
        this.flag = (byte) flag;
    }

    private PacketPlayerFlagToServer(byte flag) {
        this.flag = flag;
    }

    public static void encode(PacketPlayerFlagToServer packet, RegistryFriendlyByteBuf buf) {
        buf.writeByte(packet.flag);
    }

    public static PacketPlayerFlagToServer decode(RegistryFriendlyByteBuf buf) {
        return new PacketPlayerFlagToServer(buf.readByte());
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketPlayerFlagToServer packet = this;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            if (packet.flag == FLAG_RESET_FALL_DISTANCE) {
                player.fallDistance = 0.0f;
            }
        });
    }
}
