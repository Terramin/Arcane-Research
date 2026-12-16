package arcaneresearch.message.api;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Objects;
import java.util.UUID;

public class PacketStoryMessage implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketStoryMessage> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "story_message"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketStoryMessage> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketStoryMessage::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }

    private final UUID id;
    private final StoryMessage message;

    public PacketStoryMessage(UUID id, StoryMessage message) {
        this.id = id;
        this.message = Objects.requireNonNull(message, "message");
    }

    public UUID id() { return id; }
    public StoryMessage message() { return message; }








    @FunctionalInterface
    public interface ClientHandler {
        void handle(PacketStoryMessage pkt);
    }

    private static ClientHandler clientHandler;

    public static void setClientHandler(ClientHandler handler) {
        clientHandler = handler;
    }

    public void handle(IPayloadContext ctx) {
        PacketStoryMessage pkt = this;
        ctx.enqueueWork(() -> {
            ClientHandler handler = clientHandler;
            if (handler != null) {
                handler.handle(pkt);
            }
        });
    }

    public static void encode(PacketStoryMessage pkt, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(pkt.id != null);
        if (pkt.id != null) buf.writeUUID(pkt.id);
        StoryMessage msg = pkt.message;
        net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.encode(buf, msg.title());
        net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.encode(buf, msg.text());
        buf.writeIdentifier(msg.icon());
        buf.writeInt(msg.titleColor());
        buf.writeInt(msg.textColor());
        buf.writeInt(msg.durationTicks());
        buf.writeInt(msg.maxWaitTicks());
        buf.writeBoolean(msg.shake());
        buf.writeBoolean(msg.typewriter());
    }

    public static PacketStoryMessage decode(RegistryFriendlyByteBuf buf) {
        UUID id = buf.readBoolean() ? buf.readUUID() : null;
        StoryMessage msg = new StoryMessage(
                net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.decode(buf), net.minecraft.network.chat.ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.decode(buf), buf.readIdentifier(),
                buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(),
                buf.readBoolean(), buf.readBoolean());
        return new PacketStoryMessage(id, msg);
    }
}