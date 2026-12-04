package arcaneresearch.common.lib.network.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.init.ModSounds;

import java.util.function.Supplier;

/**
 * TC 1.7.10 PacketFXBlockZap: node bolt between two points + zap sound.
 */
public class PacketFXBlockZap {
    private final float x;
    private final float y;
    private final float z;
    private final float dx;
    private final float dy;
    private final float dz;

    public PacketFXBlockZap(float x, float y, float z, float dx, float dy, float dz) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    public static void encode(PacketFXBlockZap packet, FriendlyByteBuf buffer) {
        buffer.writeFloat(packet.x);
        buffer.writeFloat(packet.y);
        buffer.writeFloat(packet.z);
        buffer.writeFloat(packet.dx);
        buffer.writeFloat(packet.dy);
        buffer.writeFloat(packet.dz);
    }

    public static PacketFXBlockZap decode(FriendlyByteBuf buffer) {
        return new PacketFXBlockZap(
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    }

    public static void handle(PacketFXBlockZap packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> handleClient(packet));
        ctx.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleClient(PacketFXBlockZap packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        FXDispatcher.INSTANCE.nodeBolt(packet.x, packet.y, packet.z, packet.dx, packet.dy, packet.dz, level.random.nextLong());
        level.playLocalSound(packet.x, packet.y, packet.z,
                ModSounds.ZAP.get(), SoundSource.BLOCKS,
                0.1F, 1.0F + level.random.nextFloat() * 0.2F, false);
    }
}
