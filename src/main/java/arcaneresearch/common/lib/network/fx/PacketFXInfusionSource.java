package arcaneresearch.common.lib.network.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.tiles.crafting.TileInfusionMatrix;
import arcaneresearch.common.tiles.crafting.TilePedestal;

import java.util.function.Supplier;

public class PacketFXInfusionSource implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXInfusionSource> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_infusion_source"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXInfusionSource> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXInfusionSource::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final long p1;
    private final long p2;
    private final int color;

    public PacketFXInfusionSource(BlockPos matrixPos, BlockPos sourcePos, int color) {
        this.p1 = matrixPos.asLong();
        this.p2 = sourcePos.asLong();
        this.color = color;
    }

    private PacketFXInfusionSource(long p1, long p2, int color) {
        this.p1 = p1;
        this.p2 = p2;
        this.color = color;
    }

    public static void encode(PacketFXInfusionSource packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeLong(packet.p1);
        buffer.writeLong(packet.p2);
        buffer.writeInt(packet.color);
    }

    public static PacketFXInfusionSource decode(RegistryFriendlyByteBuf buffer) {
        long p1 = buffer.readLong();
        long p2 = buffer.readLong();
        int color = buffer.readInt();
        return new PacketFXInfusionSource(p1, p2, color);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXInfusionSource packet, IPayloadContext ctx) {
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            BlockPos matrixPos = BlockPos.of(packet.p1);
            BlockPos sourcePos = BlockPos.of(packet.p2);
            String key = sourcePos.getX() + ":" + sourcePos.getY() + ":" + sourcePos.getZ() + ":" + packet.color;
            BlockEntity tile = level.getBlockEntity(matrixPos);
            if (tile instanceof TileInfusionMatrix matrix) {
                int count = 15;
                BlockEntity sourceTile = level.getBlockEntity(sourcePos);
                if (sourceTile instanceof TilePedestal) {
                    count = 120;
                }
                if (matrix.sourceFX.containsKey(key)) {
                    TileInfusionMatrix.SourceFX sf = matrix.sourceFX.get(key);
                    sf.ticks = count;
                    matrix.sourceFX.put(key, sf);
                } else {
                    matrix.sourceFX.put(key, new TileInfusionMatrix.SourceFX(sourcePos, count, packet.color));
                }
            }
        }
    }
}
