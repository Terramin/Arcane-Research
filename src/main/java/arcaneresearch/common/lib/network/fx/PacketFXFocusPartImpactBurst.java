package arcaneresearch.common.lib.network.fx;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.casters.FocusEffect;
import arcaneresearch.api.casters.FocusEngine;
import arcaneresearch.api.casters.IFocusElement;

import java.util.function.Supplier;

public class PacketFXFocusPartImpactBurst implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXFocusPartImpactBurst> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_focus_part_impact_burst"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXFocusPartImpactBurst> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXFocusPartImpactBurst::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final float x, y, z;
    private final String parts;

    public PacketFXFocusPartImpactBurst(double x, double y, double z, String[] parts) {
        this.x = (float) x;
        this.y = (float) y;
        this.z = (float) z;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append("%");
            sb.append(parts[i]);
        }
        this.parts = sb.toString();
    }

    private PacketFXFocusPartImpactBurst(float x, float y, float z, String parts) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.parts = parts;
    }

    public static void encode(PacketFXFocusPartImpactBurst packet, RegistryFriendlyByteBuf buf) {
        buf.writeFloat(packet.x);
        buf.writeFloat(packet.y);
        buf.writeFloat(packet.z);
        buf.writeUtf(packet.parts);
    }

    public static PacketFXFocusPartImpactBurst decode(RegistryFriendlyByteBuf buf) {
        return new PacketFXFocusPartImpactBurst(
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

        private static void handle(PacketFXFocusPartImpactBurst packet, IPayloadContext ctx) {
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            String[] partKeys = packet.parts.split("%");
            int amount = Math.max(1, 20 / partKeys.length);
            RandomSource rand = level.getRandom();
            for (String key : partKeys) {
                IFocusElement element = FocusEngine.getElement(key);
                if (element instanceof FocusEffect effect) {
                    for (int i = 0; i < amount; i++) {
                        double mx = rand.nextGaussian() * 0.4;
                        double my = rand.nextGaussian() * 0.4;
                        double mz = rand.nextGaussian() * 0.4;
                        effect.renderParticleFX(level, packet.x, packet.y, packet.z, mx, my, mz);
                    }
                }
            }
        }
    }
}
