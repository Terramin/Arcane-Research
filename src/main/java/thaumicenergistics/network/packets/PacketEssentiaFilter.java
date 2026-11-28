package thaumicenergistics.network.packets;

// EN: Sends an essentia filter (AspectList NBT) to the server (old: ByteBufUtils).
// RU: Отправляет фильтр эссенции (NBT AspectList) серверу (старое: ByteBufUtils).
// EN: TODO(NET-02): apply the filter to the open bus container on the server.
// RU: TODO(NET-02): применять фильтр к открытому контейнеру шины на сервере.

import java.util.function.Supplier;

import arcaneresearch.api.aspects.AspectList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public final class PacketEssentiaFilter {
    private final AspectList filter;

    public PacketEssentiaFilter(AspectList filter) {
        this.filter = filter;
    }

    public static void encode(PacketEssentiaFilter packet, FriendlyByteBuf buf) {
        CompoundTag tag = new CompoundTag();
        packet.filter.writeToNBT(tag);
        buf.writeNbt(tag);
    }

    public static PacketEssentiaFilter decode(FriendlyByteBuf buf) {
        AspectList filter = new AspectList();
        filter.readFromNBT(buf.readNbt());
        return new PacketEssentiaFilter(filter);
    }

    public static void handle(PacketEssentiaFilter packet, Supplier<NetworkEvent.Context> ctx) {
        // EN: TODO(NET-02B): persist the filter in the part NBT and refresh the grid storage.
        // RU: TODO(NET-02B): сохранить фильтр в NBT части и обновить хранилище сетки.
        ctx.get().setPacketHandled(true);
    }

    public AspectList getFilter() {
        return filter;
    }
}
