package arcaneresearch.common.lib.network.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;

import java.util.function.Supplier;

public class PacketFXBoreDig implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXBoreDig> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_bore_dig"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXBoreDig> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXBoreDig::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int x;
    private final int y;
    private final int z;
    private final int boreId;
    private final int delay;

    public PacketFXBoreDig(BlockPos pos, Entity bore, int delay) {
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
        this.boreId = bore.getId();
        this.delay = delay;
    }

    private PacketFXBoreDig(int x, int y, int z, int boreId, int delay) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.boreId = boreId;
        this.delay = delay;
    }

    public static void encode(PacketFXBoreDig packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.x);
        buffer.writeInt(packet.y);
        buffer.writeInt(packet.z);
        buffer.writeInt(packet.boreId);
        buffer.writeInt(packet.delay);
    }

    public static PacketFXBoreDig decode(RegistryFriendlyByteBuf buffer) {
        int x = buffer.readInt();
        int y = buffer.readInt();
        int z = buffer.readInt();
        int boreId = buffer.readInt();
        int delay = buffer.readInt();
        return new PacketFXBoreDig(x, y, z, boreId, delay);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.NETWORK);

        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXBoreDig packet, IPayloadContext ctx) {
            try {
                Level level = net.minecraft.client.Minecraft.getInstance().level;
                if (level == null) return;
                BlockPos pos = new BlockPos(packet.x, packet.y, packet.z);
                Entity bore = level.getEntity(packet.boreId);
                if (bore == null) {
                    LOGGER.once("bore.fx.missing", LogLevel.DEBUG,
                            "Bore entity {} not found for dig FX at {}", packet.boreId, pos);
                    return;
                }
                BlockState state = level.getBlockState(pos);
                if (state.is(Blocks.AIR)) {
                    return;
                }
                LOGGER.once("bore.fx.apply", LogLevel.DEBUG,
                        "Applying bore dig FX at {} with delay {} (bore={})", pos, packet.delay, packet.boreId);
                arcaneresearch.client.fx.FXDispatcher.INSTANCE.boreDigFx(
                        pos.getX(), pos.getY(), pos.getZ(),
                        bore, state, 0, packet.delay
                );
            } catch (Exception e) {
                LOGGER.once("bore.fx.error", LogLevel.DEBUG, "Failed to apply bore dig FX", e);
            }
        }
    }
}
