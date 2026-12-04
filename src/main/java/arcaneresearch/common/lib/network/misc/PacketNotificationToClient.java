package arcaneresearch.common.lib.network.misc;

import arcaneresearch.client.lib.PlayerNotifications;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketNotificationToClient {
    private final String key;

    public PacketNotificationToClient(String key) {
        this.key = key == null ? "" : key;
    }

    public static void encode(PacketNotificationToClient msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.key);
    }

    public static PacketNotificationToClient decode(FriendlyByteBuf buf) {
        return new PacketNotificationToClient(buf.readUtf(32767));
    }

    public static void handle(PacketNotificationToClient msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> handleClient(msg));
        ctx.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleClient(PacketNotificationToClient msg) {
        if (Minecraft.getInstance().player == null) return;
        PlayerNotifications.addNotification(Component.translatable(msg.key).getString());
    }
}
