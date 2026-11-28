package thaumicenergistics.network.packets;

// EN: Sends an essentia filter (AspectList NBT) to the server (old: ByteBufUtils).
// RU: Отправляет фильтр эссенции (NBT AspectList) серверу (старое: ByteBufUtils).

import java.util.function.Supplier;

import arcaneresearch.api.aspects.AspectList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import thaumicenergistics.container.part.ContainerEssentiaBus;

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
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.containerMenu instanceof ContainerEssentiaBus bus) {
                bus.setFilter(packet.filter);
            }
        });
        context.setPacketHandled(true);
    }

    public AspectList getFilter() {
        return filter;
    }
}
