package thaumicenergistics.network.packets;

// EN: TODO(NET-01): STUB. Old packet created an AE2 ICraftingJob; modern crafting API is completely different.
// RU: TODO(NET-01): ЗАГЛУШКА. Старый пакет создавал ICraftingJob; современный API крафта полностью другой.

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public final class PacketCraftRequest {
    public static void encode(PacketCraftRequest packet, FriendlyByteBuf buf) {
    }

    public static PacketCraftRequest decode(FriendlyByteBuf buf) {
        return new PacketCraftRequest();
    }

    public static void handle(PacketCraftRequest packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().setPacketHandled(true);
    }
}
