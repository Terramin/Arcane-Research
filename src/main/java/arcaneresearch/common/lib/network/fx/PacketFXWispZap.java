package arcaneresearch.common.lib.network.fx;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.entities.monster.EntityWisp;

import java.awt.*;
import java.util.function.Supplier;

public class PacketFXWispZap implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXWispZap> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_wisp_zap"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXWispZap> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXWispZap::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int sourceEntityId;
    private final int targetEntityId;

    public PacketFXWispZap(int sourceEntityId, int targetEntityId) {
        this.sourceEntityId = sourceEntityId;
        this.targetEntityId = targetEntityId;
    }

    public static void encode(PacketFXWispZap packet, RegistryFriendlyByteBuf buf) {
        buf.writeInt(packet.sourceEntityId);
        buf.writeInt(packet.targetEntityId);
    }

    public static PacketFXWispZap decode(RegistryFriendlyByteBuf buf) {
        return new PacketFXWispZap(buf.readInt(), buf.readInt());
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXWispZap packet, IPayloadContext ctx) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            Level level = mc.level;
            if (level == null) return;
            Entity source = getEntityById(packet.sourceEntityId, mc);
            Entity target = getEntityById(packet.targetEntityId, mc);
            if (source == null || target == null) return;
            float r = 1.0f;
            float g = 1.0f;
            float b = 1.0f;
            if (source instanceof EntityWisp wisp) {
                Aspect aspect = wisp.getAspect();
                if (aspect != null) {
                    Color c = new Color(aspect.getColor());
                    r = c.getRed() / 255.0f;
                    g = c.getGreen() / 255.0f;
                    b = c.getBlue() / 255.0f;
                }
            }
            arcaneresearch.client.fx.FXDispatcher.INSTANCE.arcBolt(
                    source.getX(), source.getY(), source.getZ(),
                    target.getX(), target.getY(), target.getZ(),
                    r, g, b, 0.6f);
        }

        private static Entity getEntityById(int entityId, net.minecraft.client.Minecraft mc) {
            if (mc.player != null && entityId == mc.player.getId()) {
                return mc.player;
            }
            return mc.level != null ? mc.level.getEntity(entityId) : null;
        }
    }
}
