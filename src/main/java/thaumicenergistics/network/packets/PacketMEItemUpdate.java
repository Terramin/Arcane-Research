package thaumicenergistics.network.packets;

// EN: Server -> client ME item list (old: IItemStorageChannel.readFromPacket).
// RU: Список предметов ME от сервера клиенту (старое: IItemStorageChannel.readFromPacket).
// EN: TODO(NET-06B): feed this into the arcane terminal's item grid.
// RU: TODO(NET-06B): передавать это в сетку предметов арканого терминала.

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import appeng.api.stacks.GenericStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public final class PacketMEItemUpdate {
    private static volatile List<GenericStack> lastReceived = List.of();

    private final List<GenericStack> stacks;

    public PacketMEItemUpdate(List<GenericStack> stacks) {
        this.stacks = List.copyOf(stacks);
    }

    public static void encode(PacketMEItemUpdate packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.stacks.size());
        for (GenericStack stack : packet.stacks) {
            GenericStack.writeBuffer(stack, buf);
        }
    }

    public static PacketMEItemUpdate decode(FriendlyByteBuf buf) {
        List<GenericStack> stacks = new ArrayList<>();
        int count = buf.readVarInt();
        for (int i = 0; i < count; i++) {
            GenericStack stack = GenericStack.readBuffer(buf);
            if (stack != null) {
                stacks.add(stack);
            }
        }
        return new PacketMEItemUpdate(stacks);
    }

    public static void handle(PacketMEItemUpdate packet, Supplier<NetworkEvent.Context> ctx) {
        lastReceived = packet.stacks;
        ctx.get().setPacketHandled(true);
    }

    public static List<GenericStack> getLastReceived() {
        return lastReceived;
    }

    public List<GenericStack> getStacks() {
        return stacks;
    }
}
