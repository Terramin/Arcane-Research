package arcaneresearch.common.lib.network.misc;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.init.ModSounds;

import java.util.function.Supplier;

public class PacketMiscEvent implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketMiscEvent> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "misc_event"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketMiscEvent> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketMiscEvent::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    public static final byte WARP_EVENT = 0;
    public static final byte MIST_EVENT = 1;
    public static final byte MIST_EVENT_SHORT = 2;
    private final byte type;
    private final int value;

    public PacketMiscEvent(byte type) {
        this.type = type;
        this.value = 0;
    }

    public PacketMiscEvent(byte type, int value) {
        this.type = type;
        this.value = value;
    }

    public static void encode(PacketMiscEvent packet, RegistryFriendlyByteBuf buf) {
        buf.writeByte(packet.type);
        if (packet.value != 0) {
            buf.writeInt(packet.value);
        }
    }

    public static PacketMiscEvent decode(RegistryFriendlyByteBuf buf) {
        byte type = buf.readByte();
        int value = 0;
        if (buf.isReadable()) {
            value = buf.readInt();
        }
        return new PacketMiscEvent(type, value);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketMiscEvent packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> handleOnClient(packet));
        }

        private static void handleOnClient(PacketMiscEvent packet) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            Player player = mc.player;
            if (player == null || mc.level == null) return;
            switch (packet.type) {
                case WARP_EVENT -> {
                    if (!ModConfig.CONFIG_GRAPHICS.nostress) {
                        ModSounds.HEARTBEAT.get();
                        mc.level.playLocalSound(
                                player.getX(), player.getY(), player.getZ(),
                                ModSounds.HEARTBEAT.get(), SoundSource.AMBIENT,
                                1.0f, 1.0f, false
                        );
                    }
                }
                case MIST_EVENT -> {
                    arcaneresearch.client.lib.events.FogHandler.triggerLongFog();
                }
                case MIST_EVENT_SHORT -> {
                    arcaneresearch.client.lib.events.FogHandler.triggerShortFog();
                }
            }
        }
    }
}
