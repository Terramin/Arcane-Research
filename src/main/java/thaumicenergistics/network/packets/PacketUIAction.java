package thaumicenergistics.network.packets;

// EN: Client -> server UI action (old PacketUIAction encoded the storage channel class name as a string).
// RU: Действие UI от клиента серверу (старый PacketUIAction кодировал имя класса канала строкой).

import java.util.function.Supplier;

import appeng.api.stacks.GenericStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import thaumicenergistics.container.ActionType;
import thaumicenergistics.container.part.EssentiaTerminalMenu;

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
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.containerMenu instanceof EssentiaTerminalMenu menu) {
                menu.onAction(packet.action, packet.stack, packet.amount);
            }
        });
        context.setPacketHandled(true);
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
