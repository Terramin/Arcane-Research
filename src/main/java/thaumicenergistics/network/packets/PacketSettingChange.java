package thaumicenergistics.network.packets;

// EN: Syncs an AE2 Setting<T> by name (old: ByteBufUtils + GuiScreen).
// RU: Синхронизирует Setting<T> AE2 по имени (старое: ByteBufUtils + GuiScreen).

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import thaumicenergistics.container.part.ContainerEssentiaBus;

public final class PacketSettingChange {
    private final String setting;
    private final String value;

    public PacketSettingChange(String setting, String value) {
        this.setting = setting;
        this.value = value;
    }

    public static void encode(PacketSettingChange packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.setting);
        buf.writeUtf(packet.value);
    }

    public static PacketSettingChange decode(FriendlyByteBuf buf) {
        return new PacketSettingChange(buf.readUtf(), buf.readUtf());
    }

    public static void handle(PacketSettingChange packet, Supplier<NetworkEvent.Context> ctx) {
        lastSetting = packet.setting;
        lastValue = packet.value;
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            if (packet.setting.equals("Blacklist") && player.containerMenu instanceof ContainerEssentiaBus bus) {
                bus.setBlacklist(Boolean.parseBoolean(packet.value));
            }
        });
        context.setPacketHandled(true);
    }

    private static volatile String lastSetting = "";
    private static volatile String lastValue = "";

    public static String getLastSetting() {
        return lastSetting;
    }

    public static String getLastValue() {
        return lastValue;
    }
}
