package thaumicenergistics.network.packets;

// EN: Vis HUD update (old TC6 player vis stat → ArcaneResearch AuraHelper.getVis).
// RU: Обновление HUD vis (старый стат TC6 → AuraHelper.getVis из ArcaneResearch).

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public final class PacketVisUpdate {
    private static volatile float lastVis;
    private static volatile float lastRequired;
    private static volatile float lastDiscount;

    private final float vis;
    private final float required;
    private final float discount;

    public PacketVisUpdate(float vis, float required, float discount) {
        this.vis = vis;
        this.required = required;
        this.discount = discount;
    }

    public static void encode(PacketVisUpdate packet, FriendlyByteBuf buf) {
        buf.writeFloat(packet.vis);
        buf.writeFloat(packet.required);
        buf.writeFloat(packet.discount);
    }

    public static PacketVisUpdate decode(FriendlyByteBuf buf) {
        return new PacketVisUpdate(buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(PacketVisUpdate packet, Supplier<NetworkEvent.Context> ctx) {
        lastVis = packet.vis;
        lastRequired = packet.required;
        lastDiscount = packet.discount;
        ctx.get().setPacketHandled(true);
    }

    public static float getLastVis() {
        return lastVis;
    }

    public static float getLastRequired() {
        return lastRequired;
    }

    public static float getLastDiscount() {
        return lastDiscount;
    }
}
