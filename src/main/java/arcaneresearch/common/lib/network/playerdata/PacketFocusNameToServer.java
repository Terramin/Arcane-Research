package arcaneresearch.common.lib.network.playerdata;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.tiles.crafting.TileFocalManipulator;

import java.util.function.Supplier;

public class PacketFocusNameToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFocusNameToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "focus_name_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFocusNameToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFocusNameToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final long pos;
    private final String name;

    public PacketFocusNameToServer(BlockPos pos, String name) {
        this.pos = pos.asLong();
        this.name = name;
    }

    private PacketFocusNameToServer(long pos, String name) {
        this.pos = pos;
        this.name = name;
    }

    public static void encode(PacketFocusNameToServer packet, RegistryFriendlyByteBuf buf) {
        buf.writeLong(packet.pos);
        buf.writeUtf(packet.name);
    }

    public static PacketFocusNameToServer decode(RegistryFriendlyByteBuf buf) {
        return new PacketFocusNameToServer(
                buf.readLong(),
                buf.readUtf(32767)
        );
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketFocusNameToServer packet = this;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            Level level = player.level();
            BlockPos blockPos = BlockPos.of(packet.pos);
            BlockEntity be = level.getBlockEntity(blockPos);
            if (be instanceof TileFocalManipulator focalManipulator) {
                focalManipulator.focusName = packet.name;
                focalManipulator.setChanged();
            }
        });
    }
}
