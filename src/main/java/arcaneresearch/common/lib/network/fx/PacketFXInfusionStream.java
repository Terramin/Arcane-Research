package arcaneresearch.common.lib.network.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class PacketFXInfusionStream implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXInfusionStream> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_infusion_stream"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXInfusionStream> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXInfusionStream::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int streamId;
    private final BlockPos source;
    private final BlockPos target;
    private final int color;
    private final int duration;
    private final long startTick;
    private final long serverNow;
    private final List<Vec3> waypoints;

    public PacketFXInfusionStream(int streamId, BlockPos source, BlockPos target, int color,
                                  int duration, long startTick, long serverNow, List<Vec3> waypoints) {
        this.streamId = streamId;
        this.source = source;
        this.target = target;
        this.color = color;
        this.duration = duration;
        this.startTick = startTick;
        this.serverNow = serverNow;
        this.waypoints = new ArrayList<>(waypoints);
    }

    private PacketFXInfusionStream(int streamId, BlockPos source, BlockPos target, int color,
                                   int duration, long startTick, long serverNow) {
        this(streamId, source, target, color, duration, startTick, serverNow, new ArrayList<>());
    }

    public static void encode(PacketFXInfusionStream packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.streamId);
        buffer.writeBlockPos(packet.source);
        buffer.writeBlockPos(packet.target);
        buffer.writeInt(packet.color);
        buffer.writeInt(packet.duration);
        buffer.writeLong(packet.startTick);
        buffer.writeLong(packet.serverNow);
        buffer.writeVarInt(packet.waypoints.size());
        for (Vec3 p : packet.waypoints) {
            buffer.writeDouble(p.x);
            buffer.writeDouble(p.y);
            buffer.writeDouble(p.z);
        }
    }

    public static PacketFXInfusionStream decode(RegistryFriendlyByteBuf buffer) {
        int streamId = buffer.readVarInt();
        BlockPos source = buffer.readBlockPos();
        BlockPos target = buffer.readBlockPos();
        int color = buffer.readInt();
        int duration = buffer.readInt();
        long startTick = buffer.readLong();
        long serverNow = buffer.readLong();
        int count = buffer.readVarInt();
        if (count < 0 || count > 1024) {
            throw new io.netty.handler.codec.DecoderException(
                    "PacketFXInfusionStream waypoint count out of range: " + count);
        }
        PacketFXInfusionStream packet = new PacketFXInfusionStream(streamId, source, target, color, duration, startTick, serverNow);
        for (int i = 0; i < count; i++) {
            packet.waypoints.add(new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
        }
        return packet;
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXInfusionStream packet, IPayloadContext ctx) {
            arcaneresearch.client.fx.FXDispatcher.INSTANCE.infusionStreamFx(packet.streamId, packet.source, packet.target, packet.color,
                    packet.duration, packet.startTick, packet.serverNow, packet.waypoints);
        }
    }
}
