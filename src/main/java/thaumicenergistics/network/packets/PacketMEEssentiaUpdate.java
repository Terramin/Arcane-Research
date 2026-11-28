package thaumicenergistics.network.packets;

// EN: Server -> client update of the essentia stored in ME (old: IItemList + ByteBufUtils).
// RU: Обновление эссенции в ME от сервера клиенту (старое: IItemList + ByteBufUtils).
// EN: TODO(NET-05): feed the received KeyCounter into the terminal screen's view model.
// RU: TODO(NET-05): передавать полученный KeyCounter в модель отображения экрана терминала.
// EN: TODO(NET-05B): split large updates into chunks (old code already hit the 32 KB packet limit).
// RU: TODO(NET-05B): разбивать большие обновления на части (старый код уже упирался в лимит 32 КБ).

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
        // EN: TODO(NET-05D): replace the static holder with a proper menu-side packet handler.
        // RU: TODO(NET-05D): заменить статический holder на нормальную обработку в меню.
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
