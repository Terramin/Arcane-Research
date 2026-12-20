package arcaneresearch.common.lib.network.fx;

import arcaneresearch.common.entities.monster.cult.EntityCultistCleric;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;







public class PacketCultistRitual implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketCultistRitual> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "cultist_ritual"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketCultistRitual> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketCultistRitual::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int entityId;
    private final BlockPos altar;
    private final boolean active;

    public PacketCultistRitual(int entityId, BlockPos altar, boolean active) {
        this.entityId = entityId;
        this.altar = altar;
        this.active = active;
    }

    public static void encode(PacketCultistRitual packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.entityId);
        buffer.writeBlockPos(packet.altar);
        buffer.writeBoolean(packet.active);
    }

    public static PacketCultistRitual decode(RegistryFriendlyByteBuf buffer) {
        return new PacketCultistRitual(buffer.readInt(), buffer.readBlockPos(), buffer.readBoolean());
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketCultistRitual packet, IPayloadContext ctx) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.level == null) {
                return;
            }
            if (mc.level.getEntity(packet.entityId) instanceof EntityCultistCleric cleric) {
                // BlockPos.ZERO is the "no home" marker used by the spawn data;
                // never treat it as a real altar or the beam would point there.
                if (!packet.altar.equals(BlockPos.ZERO)) {
                    cleric.setHomePos(packet.altar, 8);
                }
                cleric.setRitualist(packet.active);
                if (packet.active && cleric.hasHome()) {
                    float yaw = (float) (Math.atan2(
                            packet.altar.getZ() + 0.5D - cleric.getZ(),
                            packet.altar.getX() + 0.5D - cleric.getX()) * (180.0F / (float) Math.PI)) - 90.0F;
                    cleric.setYRot(yaw);
                    cleric.setYBodyRot(yaw);
                    cleric.yHeadRot = yaw;
                }
            }
        }
    }
}
