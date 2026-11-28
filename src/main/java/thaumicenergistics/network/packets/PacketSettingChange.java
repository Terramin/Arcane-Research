package thaumicenergistics.network.packets;

// EN: Syncs an AE2 Setting<T> by name (old: ByteBufUtils + GuiScreen).
// RU: Синхронизирует Setting<T> AE2 по имени (старое: ByteBufUtils + GuiScreen).
// EN: TODO(NET-08B): resolve the Setting and call IConfigManager.putSetting on the open host.
// RU: TODO(NET-08B): найти Setting и вызвать IConfigManager.putSetting у открытого хоста.

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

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
        // EN: TODO(NET-08C): store into the part's ConfigManager once settings are registered.
        // RU: TODO(NET-08C): сохранить в ConfigManager части после регистрации настроек.
        lastSetting = packet.setting;
        lastValue = packet.value;
        ctx.get().setPacketHandled(true);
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
