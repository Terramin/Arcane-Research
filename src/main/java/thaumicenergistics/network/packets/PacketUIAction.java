package thaumicenergistics.network.packets;

// EN: Client -> server UI action (old PacketUIAction encoded the storage channel class name as a string).
// RU: Действие UI от клиента серверу (старый PacketUIAction кодировал имя класса канала строкой).
// EN: TODO(NET-09): use the explicit EssentiaKeyType id instead of fragile class-name lookup.
// RU: TODO(NET-09): использовать явный id EssentiaKeyType вместо хрупкого поиска по имени класса.

import java.util.function.Supplier;

import appeng.api.stacks.GenericStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import thaumicenergistics.container.ActionType;

public final class PacketUIAction {
    private final ActionType action;
    private final GenericStack stack;
    private final long amount;

    public PacketUIAction(ActionType action, GenericStack stack, long amount) {
        this.action = action;
        this.stack = stack;
        this.amount = amount;
    }

    public static void encode(PacketUIAction packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.action);
        GenericStack.writeBuffer(packet.stack, buf);
        buf.writeVarLong(packet.amount);
    }

    public static PacketUIAction decode(FriendlyByteBuf buf) {
        ActionType action = buf.readEnum(ActionType.class);
        GenericStack stack = GenericStack.readBuffer(buf);
        long amount = buf.readVarLong();
        return new PacketUIAction(action, stack, amount);
    }

    public static void handle(PacketUIAction packet, Supplier<NetworkEvent.Context> ctx) {
        // EN: TODO(NET-09B): dispatch to the open container's onAction method.
        // RU: TODO(NET-09B): направлять действие в onAction открытого контейнера.
        ctx.get().setPacketHandled(true);
    }

    public ActionType getAction() {
        return action;
    }

    public GenericStack getStack() {
        return stack;
    }

    public long getAmount() {
        return amount;
    }
}
