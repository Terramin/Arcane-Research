package arcaneresearch.common.lib.network.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.tiles.crafting.TileResearchTable;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class PacketStartTheoryToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketStartTheoryToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "start_theory_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketStartTheoryToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketStartTheoryToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final long pos;
    private final Set<String> aids;

    public PacketStartTheoryToServer(BlockPos pos, Set<String> aids) {
        this.pos = pos.asLong();
        this.aids = aids != null ? aids : new HashSet<>();
    }

    private PacketStartTheoryToServer(long pos, Set<String> aids) {
        this.pos = pos;
        this.aids = aids;
    }

    public static void encode(PacketStartTheoryToServer packet, RegistryFriendlyByteBuf buf) {
        buf.writeLong(packet.pos);
        buf.writeVarInt(packet.aids.size());
        for (String aid : packet.aids) {
            buf.writeUtf(aid);
        }
    }

    public static PacketStartTheoryToServer decode(RegistryFriendlyByteBuf buf) {
        long pos = buf.readLong();
        int size = buf.readVarInt();
        Set<String> aids = new HashSet<>();
        for (int i = 0; i < size; i++) {
            aids.add(buf.readUtf(32767));
        }
        return new PacketStartTheoryToServer(pos, aids);
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketStartTheoryToServer packet = this;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            Level level = player.level();
            BlockPos blockPos = BlockPos.of(packet.pos);
            BlockEntity be = level.getBlockEntity(blockPos);
            if (be instanceof TileResearchTable researchTable) {
                researchTable.startNewTheory(player, packet.aids);
            }
        });
    }
}
