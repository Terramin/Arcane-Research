package arcaneresearch.common.lib.network.fx;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;





public class PacketFXVisDrain implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXVisDrain> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_vis_drain"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXVisDrain> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXVisDrain::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int sourceX, sourceY, sourceZ;
    private final int targetX, targetY, targetZ;
    private final int color;

    public PacketFXVisDrain(int sourceX, int sourceY, int sourceZ,
                            int targetX, int targetY, int targetZ, int color) {
        this.sourceX = sourceX;
        this.sourceY = sourceY;
        this.sourceZ = sourceZ;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.color = color;
    }

    public static void encode(PacketFXVisDrain packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.sourceX);
        buffer.writeInt(packet.sourceY);
        buffer.writeInt(packet.sourceZ);
        buffer.writeInt(packet.targetX);
        buffer.writeInt(packet.targetY);
        buffer.writeInt(packet.targetZ);
        buffer.writeInt(packet.color);
    }

    public static PacketFXVisDrain decode(RegistryFriendlyByteBuf buffer) {
        return new PacketFXVisDrain(
                buffer.readInt(), buffer.readInt(), buffer.readInt(),
                buffer.readInt(), buffer.readInt(), buffer.readInt(),
                buffer.readInt());
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXVisDrain packet, IPayloadContext ctx) {
            arcaneresearch.client.fx.FXDispatcher.INSTANCE.visDrainSparkle(
                    packet.targetX, packet.targetY, packet.targetZ,
                    packet.sourceX, packet.sourceY, packet.sourceZ,
                    packet.color);
        }
    }
}
