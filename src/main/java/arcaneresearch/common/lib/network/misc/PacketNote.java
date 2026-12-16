package arcaneresearch.common.lib.network.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.tiles.devices.TileArcaneEar;

import java.util.function.Supplier;

public class PacketNote implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketNote> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "note"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketNote> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketNote::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private int x;
    private int y;
    private int z;
    private String dim;
    private byte note;

    public PacketNote() {
    }

    public PacketNote(int x, int y, int z, String dim) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.dim = dim;
        note = -1;
    }

    public PacketNote(int x, int y, int z, String dim, byte note) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.dim = dim;
        this.note = note;
    }

    public PacketNote(int x, int y, int z, int dimId) {
        this(x, y, z, String.valueOf(dimId));
    }

    public PacketNote(int x, int y, int z, int dimId, byte note) {
        this(x, y, z, String.valueOf(dimId), note);
    }

    public static void encode(PacketNote msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.x);
        buf.writeInt(msg.y);
        buf.writeInt(msg.z);
        buf.writeUtf(msg.dim == null ? "" : msg.dim);
        buf.writeByte(msg.note);
    }

    public static PacketNote decode(RegistryFriendlyByteBuf buf) {
        PacketNote msg = new PacketNote();
        msg.x = buf.readInt();
        msg.y = buf.readInt();
        msg.z = buf.readInt();
        msg.dim = buf.readUtf();
        msg.note = buf.readByte();
        return msg;
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        IPayloadContext context = ctx;
        if (context.flow().getReceptionSide().isServer()) {
            context.enqueueWork(() -> handleOnServer(this, context));
        }
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketNote message, IPayloadContext ctx) {
            if (message.note < 0) {
                return;
            }
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            BlockEntity tile = level.getBlockEntity(new BlockPos(message.x, message.y, message.z));
            if (tile instanceof TileArcaneEar ear) {
                ear.note = message.note;
            }
        }
    }

    private static void handleOnServer(PacketNote message, IPayloadContext ctx) {
        if (message.note != -1 || !(ctx.player() instanceof ServerPlayer sender)) {
            return;
        }
        ServerLevel world = sender.level();
        if (world == null) {
            return;
        }
        BlockEntity tile = world.getBlockEntity(new BlockPos(message.x, message.y, message.z));
        byte note = -1;
        if (tile instanceof TileArcaneEar ear) {
            note = ear.note;
        } else if (tile != null) {
            try {
                if (tile.getBlockState().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTE)) {
                    note = (byte) (int) tile.getBlockState().getValue(
                            net.minecraft.world.level.block.state.properties.BlockStateProperties.NOTE);
                } else if (tile.getBlockState().getBlock() == net.minecraft.world.level.block.Blocks.NOTE_BLOCK) {
                    note = 0;
                }
            } catch (Exception ignored) {
            }
        }
        if (note >= 0) {
            BlockPos pos = new BlockPos(message.x, message.y, message.z);
            PacketHandler.sendToNear(
                    new PacketNote(message.x, message.y, message.z, message.dim, note),
                    new arcaneresearch.common.lib.network.PacketHandler.TargetPoint(
                            pos.getX(), pos.getY(), pos.getZ(), 8.0, world.dimension()));
        }
    }

    @SuppressWarnings("unused")
    private static int instrumentId(NoteBlockInstrument instrument) {
        return instrument.ordinal();
    }
}
