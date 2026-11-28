package thaumicenergistics.network.packets;

// EN: Opens an addon menu from the server side (replaces the old PacketOpenGUI + GuiHandler).
// RU: Открывает меню аддона на сервере (заменяет старый PacketOpenGUI + GuiHandler).
// EN: TODO(NET-07): support opening all GUI ids, not only the essentia terminal.
// RU: TODO(NET-07): поддерживать открытие всех GUI, а не только терминала эссенции.

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import thaumicenergistics.container.part.EssentiaTerminalMenu;
import thaumicenergistics.init.ThEMenus;

public final class PacketOpenGUI {
    private final BlockPos pos;
    private final Direction side;

    public PacketOpenGUI(BlockPos pos, Direction side) {
        this.pos = pos;
        this.side = side;
    }

    public static void encode(PacketOpenGUI packet, FriendlyByteBuf buf) {
        buf.writeBlockPos(packet.pos);
        buf.writeEnum(packet.side);
    }

    public static PacketOpenGUI decode(FriendlyByteBuf buf) {
        return new PacketOpenGUI(buf.readBlockPos(), buf.readEnum(Direction.class));
    }

    public static void handle(PacketOpenGUI packet, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            NetworkHooks.openScreen(player, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("container.thaumicenergistics.essentia");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                    return new EssentiaTerminalMenu(ThEMenus.ESSENTIA_TERMINAL.get(), id, inventory, packet.pos, packet.side);
                }
            }, buf -> {
                buf.writeBlockPos(packet.pos);
                buf.writeEnum(packet.side);
            });
        });
        context.setPacketHandled(true);
    }
}
