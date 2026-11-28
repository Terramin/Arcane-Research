package thaumicenergistics.network.packets;

// EN: Syncs the cursor ItemStack (old: ByteBufUtils).
// RU: Синхронизирует ItemStack на курсоре (старое: ByteBufUtils).
// EN: TODO(NET-03B): send only when the held stack actually changes to avoid packet spam.
// RU: TODO(NET-03B): отправлять только при реальном изменении стека, чтобы не засорять сеть.

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public final class PacketInvHeldUpdate {
    private final ItemStack stack;

    public PacketInvHeldUpdate(ItemStack stack) {
        this.stack = stack;
    }

    public static void encode(PacketInvHeldUpdate packet, FriendlyByteBuf buf) {
        buf.writeItem(packet.stack);
    }

    public static PacketInvHeldUpdate decode(FriendlyByteBuf buf) {
        return new PacketInvHeldUpdate(buf.readItem());
    }

    public static void handle(PacketInvHeldUpdate packet, Supplier<NetworkEvent.Context> ctx) {
        // EN: TODO(NET-03C): apply to the player's inventory via a client-side handler.
        // RU: TODO(NET-03C): применять к инвентарю игрока через клиентский обработчик.
        heldStack = packet.stack;
        ctx.get().setPacketHandled(true);
    }

    private static volatile ItemStack heldStack = ItemStack.EMPTY;

    public static ItemStack getHeldStack() {
        return heldStack;
    }
}
