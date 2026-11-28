package thaumicenergistics.network.packets;

// EN: Server -> client update of the essentia stored in ME (old: IItemList + ByteBufUtils).
// RU: Обновление эссенции в ME от сервера клиенту (старое: IItemList + ByteBufUtils).

import java.util.function.Supplier;

import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public final class PacketMEEssentiaUpdate {
    private static volatile KeyCounter lastReceived = new KeyCounter();

    private final KeyCounter stacks;

    public PacketMEEssentiaUpdate(KeyCounter stacks) {
        this.stacks = stacks;
    }

    public static void encode(PacketMEEssentiaUpdate packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.stacks.size());
        for (Object2LongMap.Entry<appeng.api.stacks.AEKey> entry : packet.stacks) {
            GenericStack.writeBuffer(new GenericStack(entry.getKey(), entry.getLongValue()), buf);
        }
    }

    public static PacketMEEssentiaUpdate decode(FriendlyByteBuf buf) {
        KeyCounter counter = new KeyCounter();
        int count = buf.readVarInt();
        for (int i = 0; i < count; i++) {
            GenericStack stack = GenericStack.readBuffer(buf);
            if (stack != null) {
                counter.add(stack.what(), stack.amount());
            }
        }
        return new PacketMEEssentiaUpdate(counter);
    }

    public static void handle(PacketMEEssentiaUpdate packet, Supplier<NetworkEvent.Context> ctx) {
        // EN: The client screen polls this counter; avoids referencing client classes from common code.
        // RU: Клиентский экран читает этот счётчик; так не нужно ссылаться на клиентские классы из common-кода.
        lastReceived = packet.stacks;
        ctx.get().setPacketHandled(true);
    }

    public static KeyCounter getLastReceived() {
        return lastReceived;
    }

    public KeyCounter getStacks() {
        return stacks;
    }
}
