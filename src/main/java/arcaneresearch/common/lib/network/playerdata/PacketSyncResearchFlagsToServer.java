package arcaneresearch.common.lib.network.playerdata;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;

import java.util.function.Supplier;

public class PacketSyncResearchFlagsToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketSyncResearchFlagsToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "sync_research_flags_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketSyncResearchFlagsToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketSyncResearchFlagsToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private String key;
    private byte flags;

    public PacketSyncResearchFlagsToServer() {
    }

    public PacketSyncResearchFlagsToServer(ServerPlayer player, String key) {
        this.key = key;
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null) {
            boolean hasPage = knowledge.hasResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.PAGE);
            boolean hasPopup = knowledge.hasResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.POPUP);
            boolean hasResearch = knowledge.hasResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.RESEARCH);
            this.flags = pack(hasPage, hasPopup, hasResearch);
        }
    }

    public PacketSyncResearchFlagsToServer(String key, boolean hasPage, boolean hasPopup, boolean hasResearch) {
        this.key = key;
        this.flags = pack(hasPage, hasPopup, hasResearch);
    }

    public static void encode(PacketSyncResearchFlagsToServer msg, RegistryFriendlyByteBuf buf) {
        buf.writeUtf(msg.key);
        buf.writeByte(msg.flags);
    }

    public static PacketSyncResearchFlagsToServer decode(RegistryFriendlyByteBuf buf) {
        PacketSyncResearchFlagsToServer msg = new PacketSyncResearchFlagsToServer();
        msg.key = buf.readUtf(256);
        msg.flags = buf.readByte();
        return msg;
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctxSupplier) {
        PacketSyncResearchFlagsToServer msg = this;
        IPayloadContext ctx = ctxSupplier;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            boolean[] unpacked = unpack(msg.flags);
            boolean hasPage = unpacked[0];
            boolean hasPopup = unpacked[1];
            boolean hasResearch = unpacked[2];
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null) {
                if (hasPage) {
                    knowledge.setResearchFlag(msg.key, IPlayerKnowledge.EnumResearchFlag.PAGE);
                } else {
                    knowledge.clearResearchFlag(msg.key, IPlayerKnowledge.EnumResearchFlag.PAGE);
                }
                if (hasPopup) {
                    knowledge.setResearchFlag(msg.key, IPlayerKnowledge.EnumResearchFlag.POPUP);
                } else {
                    knowledge.clearResearchFlag(msg.key, IPlayerKnowledge.EnumResearchFlag.POPUP);
                }
                if (hasResearch) {
                    knowledge.setResearchFlag(msg.key, IPlayerKnowledge.EnumResearchFlag.RESEARCH);
                } else {
                    knowledge.clearResearchFlag(msg.key, IPlayerKnowledge.EnumResearchFlag.RESEARCH);
                }
            }
        });
    }

    private static byte pack(boolean b0, boolean b1, boolean b2) {
        byte result = 0;
        if (b0) result |= 1;
        if (b1) result |= 2;
        if (b2) result |= 4;
        return result;
    }

    private static boolean[] unpack(byte packed) {
        return new boolean[]{
                (packed & 1) != 0,
                (packed & 2) != 0,
                (packed & 4) != 0
        };
    }
}
