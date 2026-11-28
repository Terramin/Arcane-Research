package thaumicenergistics.network.packets;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import thaumicenergistics.container.crafting.ContainerArcaneTerminal;

/** EN: Legacy JEI recipe transfer packet: carries a matrix of ingredients. RU: Пакет переноса рецепта JEI с матрицей. */
public final class PacketJEIRecipe {
    private final List<ItemStack> matrix;

    public PacketJEIRecipe(List<ItemStack> matrix) {
        this.matrix = List.copyOf(matrix);
    }

    public static void encode(PacketJEIRecipe packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.matrix.size());
        for (ItemStack stack : packet.matrix) {
            buf.writeItem(stack);
        }
    }

    public static PacketJEIRecipe decode(FriendlyByteBuf buf) {
        List<ItemStack> matrix = new ArrayList<>();
        int count = buf.readVarInt();
        for (int i = 0; i < count; i++) {
            matrix.add(buf.readItem());
        }
        return new PacketJEIRecipe(matrix);
    }

    public static void handle(PacketJEIRecipe packet, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.containerMenu instanceof ContainerArcaneTerminal menu) {
                for (int i = 0; i < 9 && i < packet.matrix.size(); i++) {
                    menu.getMatrix().setItem(i, packet.matrix.get(i).copy());
                }
                menu.slotsChanged(menu.getMatrix());
            }
        });
        context.setPacketHandled(true);
    }

    public List<ItemStack> getMatrix() {
        return matrix;
    }
}
