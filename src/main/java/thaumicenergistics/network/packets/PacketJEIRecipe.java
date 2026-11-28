package thaumicenergistics.network.packets;

// EN: TODO(NET-04): STUB. Depends on the JEI integration (phase 7), which is not ported yet.
// RU: TODO(NET-04): ЗАГЛУШКА. Зависит от интеграции JEI (фаза 7), которая ещё не перенесена.

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public final class PacketJEIRecipe {
    public static void encode(PacketJEIRecipe packet, FriendlyByteBuf buf) {
    }

    public static PacketJEIRecipe decode(FriendlyByteBuf buf) {
        return new PacketJEIRecipe();
    }

    public static void handle(PacketJEIRecipe packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().setPacketHandled(true);
    }
}
