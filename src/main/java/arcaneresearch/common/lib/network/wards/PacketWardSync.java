package arcaneresearch.common.lib.network.wards;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.wards.WardEntry;

import java.util.function.Supplier;





public class PacketWardSync implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketWardSync> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "ward_sync"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketWardSync> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketWardSync::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final String dimension;
    private final boolean full;
    private final CompoundTag data;
    private final BlockPos pos;
    private final String ownerUuid;
    private final String ownerName;
    private final boolean added;

    public PacketWardSync(String dimension, CompoundTag data) {
        this(dimension, true, data == null ? new CompoundTag() : data, BlockPos.ZERO,
                "", "", false);
    }

    public PacketWardSync(String dimension, BlockPos pos, WardEntry entry, boolean added) {
        this(dimension, false, new CompoundTag(), pos == null ? BlockPos.ZERO : pos,
                entry == null ? "" : entry.getOwnerUuid(),
                entry == null ? "" : entry.getOwnerName(), added);
    }

    private PacketWardSync(String dimension, boolean full, CompoundTag data, BlockPos pos,
                           String ownerUuid, String ownerName, boolean added) {
        this.dimension = dimension == null ? "" : dimension;
        this.full = full;
        this.data = data == null ? new CompoundTag() : data;
        this.pos = pos == null ? BlockPos.ZERO : pos;
        this.ownerUuid = ownerUuid == null ? "" : ownerUuid;
        this.ownerName = ownerName == null ? "" : ownerName;
        this.added = added;
    }

    public static void encode(PacketWardSync packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(packet.dimension, 256);
        buffer.writeBoolean(packet.full);
        buffer.writeNbt(packet.data);
        buffer.writeBlockPos(packet.pos);
        buffer.writeUtf(packet.ownerUuid, 256);
        buffer.writeUtf(packet.ownerName, 256);
        buffer.writeBoolean(packet.added);
    }

    public static PacketWardSync decode(RegistryFriendlyByteBuf buffer) {
        String dimension = buffer.readUtf(256);
        boolean full = buffer.readBoolean();
        CompoundTag data = buffer.readNbt();
        BlockPos pos = buffer.readBlockPos();
        String ownerUuid = buffer.readUtf(256);
        String ownerName = buffer.readUtf(256);
        boolean added = buffer.readBoolean();
        return new PacketWardSync(dimension, full, data, pos, ownerUuid, ownerName, added);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketWardSync packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (packet.full) {
                    arcaneresearch.common.wards.WardClientRegistry.replace(packet.dimension, packet.data);
                } else if (packet.added && !packet.ownerUuid.isEmpty()) {
                    arcaneresearch.common.wards.WardClientRegistry.add(packet.dimension, packet.pos,
                            new WardEntry(packet.ownerUuid, packet.ownerName));
                } else {
                    arcaneresearch.common.wards.WardClientRegistry.remove(packet.dimension, packet.pos);
                }
            });
        }
    }
}
