package arcaneresearch.common.lib.network.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketFXBlockBamf implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXBlockBamf> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_block_bamf"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXBlockBamf> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXBlockBamf::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final double x;
    private final double y;
    private final double z;
    private final int color;
    private final byte flags;
    private final byte face;

    public PacketFXBlockBamf(double x, double y, double z, int color, boolean sound, boolean flair, Direction side) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
        int f = 0;
        if (sound) f = setBit(f, 0);
        if (flair) f = setBit(f, 1);
        this.face = (side != null) ? (byte) side.ordinal() : -1;
        this.flags = (byte) f;
    }

    public PacketFXBlockBamf(BlockPos pos, int color, boolean sound, boolean flair, Direction side) {
        this(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, color, sound, flair, side);
    }

    private PacketFXBlockBamf(double x, double y, double z, int color, byte flags, byte face) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
        this.flags = flags;
        this.face = face;
    }

    public static void encode(PacketFXBlockBamf packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeDouble(packet.x);
        buffer.writeDouble(packet.y);
        buffer.writeDouble(packet.z);
        buffer.writeInt(packet.color);
        buffer.writeByte(packet.flags);
        buffer.writeByte(packet.face);
    }

    public static PacketFXBlockBamf decode(RegistryFriendlyByteBuf buffer) {
        return new PacketFXBlockBamf(
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readInt(),
                buffer.readByte(),
                buffer.readByte()
        );
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXBlockBamf packet, IPayloadContext ctx) {
            Direction side = null;
            if (packet.face >= 0 && packet.face < Direction.values().length) {
                side = Direction.values()[packet.face];
            }
            boolean sound = getBit(packet.flags, 0);
            boolean flair = getBit(packet.flags, 1);
            if (packet.color != -9999) {
                arcaneresearch.client.fx.FXDispatcher.INSTANCE.drawBamf(packet.x, packet.y, packet.z, packet.color, sound, flair, side);
            } else {
                arcaneresearch.client.fx.FXDispatcher.INSTANCE.drawBamf(packet.x, packet.y, packet.z, sound, flair, side);
            }
        }
    }

    private static int setBit(int value, int bit) {
        return value | (1 << bit);
    }

    private static boolean getBit(int value, int bit) {
        return (value & (1 << bit)) != 0;
    }
}
