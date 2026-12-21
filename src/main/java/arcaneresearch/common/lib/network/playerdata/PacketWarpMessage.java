package arcaneresearch.common.lib.network.playerdata;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.init.ModSounds;

import java.util.function.Supplier;

public class PacketWarpMessage implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketWarpMessage> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "warp_message"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketWarpMessage> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketWarpMessage::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private int change;
    private byte type;

    public PacketWarpMessage() {
        this.change = 0;
        this.type = 0;
    }

    public PacketWarpMessage(Player player, byte type, int change) {
        this.change = change;
        this.type = type;
    }

    public static void encode(PacketWarpMessage msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.change);
        buf.writeByte(msg.type);
    }

    public static PacketWarpMessage decode(RegistryFriendlyByteBuf buf) {
        PacketWarpMessage msg = new PacketWarpMessage();
        msg.change = buf.readInt();
        msg.type = buf.readByte();
        return msg;
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketWarpMessage msg, IPayloadContext ctx) {
            if (msg.change == 0) {
                return;
            }
            ctx.enqueueWork(() -> handleOnClient(msg));
        }

        private static void handleOnClient(PacketWarpMessage msg) {
            Player player = net.minecraft.client.Minecraft.getInstance().player;
            if (player == null) return;
            String textKey;
            switch (msg.type) {
                case 0 -> {
                    if (msg.change > 0) {
                        textKey = "arcaneresearch.addwarp";
                        if (net.minecraft.client.Minecraft.getInstance().level != null) {
                            net.minecraft.client.Minecraft.getInstance().level.playLocalSound(
                                    player.getX(), player.getY(), player.getZ(),
                                    ModSounds.WHISPERS.get(), SoundSource.PLAYERS,
                                    0.5f, 1.0f, false);
                        }
                    } else {
                        textKey = "arcaneresearch.removewarp";
                    }
                }
                case 1 -> {
                    if (msg.change > 0) {
                        textKey = "arcaneresearch.addwarpsticky";
                        if (net.minecraft.client.Minecraft.getInstance().level != null) {
                            net.minecraft.client.Minecraft.getInstance().level.playLocalSound(
                                    player.getX(), player.getY(), player.getZ(),
                                    ModSounds.WHISPERS.get(), SoundSource.PLAYERS,
                                    0.5f, 1.0f, false);
                        }
                    } else {
                        textKey = "arcaneresearch.removewarpsticky";
                    }
                }
                case 2 -> {
                    if (msg.change > 0) {
                        textKey = "arcaneresearch.addwarptemp";
                    } else {
                        textKey = "arcaneresearch.removewarptemp";
                    }
                }
                default -> {
                    return;
                }
            }
            arcaneresearch.client.lib.PlayerNotifications.addNotification(Component.translatable(textKey).getString());
        }
    }
}
