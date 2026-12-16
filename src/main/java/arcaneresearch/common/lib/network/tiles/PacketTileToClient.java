package arcaneresearch.common.lib.network.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.tiles.TileArcaneresearch;

import java.util.function.Supplier;

public class PacketTileToClient implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketTileToClient> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "tile_to_client"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketTileToClient> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketTileToClient::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private long pos;
    private CompoundTag nbt;

    public PacketTileToClient() {
    }

    public PacketTileToClient(BlockPos pos, CompoundTag nbt) {
        this.pos = pos.asLong();
        this.nbt = nbt;
    }

    public static void encode(PacketTileToClient msg, RegistryFriendlyByteBuf buf) {
        buf.writeLong(msg.pos);
        buf.writeNbt(msg.nbt);
    }

    public static PacketTileToClient decode(RegistryFriendlyByteBuf buf) {
        PacketTileToClient msg = new PacketTileToClient();
        msg.pos = buf.readLong();
        msg.nbt = buf.readNbt();
        return msg;
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketTileToClient msg, IPayloadContext ctx) {
            Level world = net.minecraft.client.Minecraft.getInstance().level;
            if (world == null) return;
            BlockPos blockPos = BlockPos.of(msg.pos);
            BlockEntity te = world.getBlockEntity(blockPos);
            if (te instanceof TileArcaneresearch arcaneresearchTile) {
                arcaneresearchTile.messageFromServer(msg.nbt != null ? msg.nbt : new CompoundTag());
            }
        }
    }
}
