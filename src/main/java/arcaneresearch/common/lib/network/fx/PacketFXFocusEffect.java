package arcaneresearch.common.lib.network.fx;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.casters.FocusEffect;
import arcaneresearch.api.casters.FocusEngine;
import arcaneresearch.api.casters.IFocusElement;

import java.util.function.Supplier;

public class PacketFXFocusEffect implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXFocusEffect> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_focus_effect"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXFocusEffect> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXFocusEffect::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final float x, y, z;
    private final float motionX, motionY, motionZ;
    private final String parts;

    public PacketFXFocusEffect(float x, float y, float z, float motionX, float motionY, float motionZ, String[] parts) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append("%");
            sb.append(parts[i]);
        }
        this.parts = sb.toString();
    }

    private PacketFXFocusEffect(float x, float y, float z, float motionX, float motionY, float motionZ, String parts) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
        this.parts = parts;
    }

    public static void encode(PacketFXFocusEffect packet, RegistryFriendlyByteBuf buf) {
        buf.writeFloat(packet.x);
        buf.writeFloat(packet.y);
        buf.writeFloat(packet.z);
        buf.writeFloat(packet.motionX);
        buf.writeFloat(packet.motionY);
        buf.writeFloat(packet.motionZ);
        buf.writeUtf(packet.parts);
    }

    public static PacketFXFocusEffect decode(RegistryFriendlyByteBuf buf) {
        return new PacketFXFocusEffect(
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readUtf(32767)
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

        private static void handle(PacketFXFocusEffect packet, IPayloadContext ctx) {
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            String[] partKeys = packet.parts.split("%");
            int amount = Math.max(1, 10 / partKeys.length);
            for (String key : partKeys) {
                IFocusElement element = FocusEngine.getElement(key);
                if (element instanceof FocusEffect effect) {
                    for (int i = 0; i < amount; i++) {
                        double mx = packet.motionX + level.getRandom().nextGaussian() / 20.0;
                        double my = packet.motionY + level.getRandom().nextGaussian() / 20.0;
                        double mz = packet.motionZ + level.getRandom().nextGaussian() / 20.0;
                        effect.renderParticleFX(level, packet.x, packet.y, packet.z, mx, my, mz);
                    }
                }
            }
        }
    }
}
