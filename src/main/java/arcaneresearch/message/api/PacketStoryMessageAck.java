package arcaneresearch.message.api;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Objects;
import java.util.UUID;

public class PacketStoryMessageAck implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketStoryMessageAck> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "story_message_ack"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketStoryMessageAck> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketStoryMessageAck::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }

    private final UUID id;
    private final DeliveryStatus status;

    public PacketStoryMessageAck(UUID id, DeliveryStatus status) {
        this.id = Objects.requireNonNull(id, "id");
        this.status = Objects.requireNonNull(status, "status");
    }

    public UUID id() { return id; }
    public DeliveryStatus status() { return status; }

    public void handle(IPayloadContext ctx) {
        PacketStoryMessageAck pkt = this;
        ctx.enqueueWork(() -> StoryTellingAPI.onAck(pkt.id, pkt.status));
    }

    public static void encode(PacketStoryMessageAck pkt, RegistryFriendlyByteBuf buf) {
        buf.writeUUID(pkt.id);
        buf.writeEnum(pkt.status);
    }

    public static PacketStoryMessageAck decode(RegistryFriendlyByteBuf buf) {
        return new PacketStoryMessageAck(buf.readUUID(), buf.readEnum(DeliveryStatus.class));
    }
}
