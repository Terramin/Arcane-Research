package arcaneresearch.common.lib.network.fx;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketFXShield implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXShield> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_shield"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXShield> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXShield::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int sourceEntityId;
    private final int targetEntityId;

    public PacketFXShield(int sourceEntityId, int targetEntityId) {
        this.sourceEntityId = sourceEntityId;
        this.targetEntityId = targetEntityId;
    }

    public static void encode(PacketFXShield packet, RegistryFriendlyByteBuf buf) {
        buf.writeInt(packet.sourceEntityId);
        buf.writeInt(packet.targetEntityId);
    }

    public static PacketFXShield decode(RegistryFriendlyByteBuf buf) {
        return new PacketFXShield(buf.readInt(), buf.readInt());
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXShield packet, IPayloadContext ctx) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            Level level = mc.level;
            if (level == null) return;
            Entity source = level.getEntity(packet.sourceEntityId);
            if (source == null) return;
            float pitch = 0.0f;
            float yaw = 0.0f;
            if (packet.targetEntityId >= 0) {
                Entity target = level.getEntity(packet.targetEntityId);
                if (target != null) {
                    double dx = source.getX() - target.getX();
                    AABB sourceBB = source.getBoundingBox();
                    AABB targetBB = target.getBoundingBox();
                    double dy = (sourceBB.minY + sourceBB.maxY) / 2.0 - (targetBB.minY + targetBB.maxY) / 2.0;
                    double dz = source.getZ() - target.getZ();
                    double horizontal = Math.sqrt(dx * dx + dz * dz);
                    yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
                    pitch = (float) (-(Math.atan2(dy, horizontal) * 180.0 / Math.PI));
                } else {
                    pitch = 90.0f;
                    yaw = 0.0f;
                }
                spawnShieldRunes(level, source, yaw, pitch);
            } else if (packet.targetEntityId == -1) {
                spawnShieldRunes(level, source, 0.0f, 90.0f);
                spawnShieldRunes(level, source, 0.0f, 270.0f);
            } else if (packet.targetEntityId == -2) {
                spawnShieldRunes(level, source, 0.0f, 270.0f);
            } else if (packet.targetEntityId == -3) {
                spawnShieldRunes(level, source, 0.0f, 90.0f);
            }
        }

        private static void spawnShieldRunes(Level level, Entity entity, float yaw, float pitch) {
            if (!(level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel)) {
                return;
            }
            arcaneresearch.client.fx.other.FXShieldRunes fb =
                    new arcaneresearch.client.fx.other.FXShieldRunes(
                            clientLevel, entity.getX(), entity.getY(), entity.getZ(), entity, 8, yaw, pitch);
            net.minecraft.client.Minecraft.getInstance().particleEngine.add(fb);
        }
    }
}
