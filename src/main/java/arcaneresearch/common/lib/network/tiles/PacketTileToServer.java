package arcaneresearch.common.lib.network.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.tiles.TileArcaneresearch;

import java.util.function.Supplier;

public class PacketTileToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketTileToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "tile_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketTileToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketTileToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private long pos;
    private CompoundTag nbt;

    public PacketTileToServer() {
    }

    public PacketTileToServer(BlockPos pos, CompoundTag nbt) {
        this.pos = pos.asLong();
        this.nbt = nbt;
    }

    public static void encode(PacketTileToServer msg, RegistryFriendlyByteBuf buf) {
        buf.writeLong(msg.pos);
        buf.writeNbt(msg.nbt);
    }

    public static PacketTileToServer decode(RegistryFriendlyByteBuf buf) {
        PacketTileToServer msg = new PacketTileToServer();
        msg.pos = buf.readLong();
        msg.nbt = buf.readNbt();
        return msg;
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctxSupplier) {
        PacketTileToServer msg = this;
        IPayloadContext ctx = ctxSupplier;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            Level world = player.level();
            BlockPos blockPos = BlockPos.of(msg.pos);
            if (blockPos.distSqr(player.blockPosition()) > 64) {
                return;
            }
            BlockEntity te = world.getBlockEntity(blockPos);
            if (te instanceof TileArcaneresearch arcaneresearchTile) {
                arcaneresearchTile.messageFromClient(msg.nbt != null ? msg.nbt : new CompoundTag(), player);
            }
        });
    }
}
