package arcaneresearch.common.lib.network.fx;

import arcaneresearch.common.entities.monster.cult.EntityCultistCleric;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Explicit server -> client notification that a cleric has become (or stopped
 * being) an altar ritualist. IEntityAdditionalSpawnData is not reliably
 * delivered for this entity in 1.20.1, so the client would otherwise never
 * learn the altar position and never draw the beam.
 */
public class PacketCultistRitual {
    private final int entityId;
    private final BlockPos altar;
    private final boolean active;

    public PacketCultistRitual(int entityId, BlockPos altar, boolean active) {
        this.entityId = entityId;
        this.altar = altar;
        this.active = active;
    }

    public static void encode(PacketCultistRitual packet, FriendlyByteBuf buffer) {
        buffer.writeInt(packet.entityId);
        buffer.writeBlockPos(packet.altar);
        buffer.writeBoolean(packet.active);
    }

    public static PacketCultistRitual decode(FriendlyByteBuf buffer) {
        return new PacketCultistRitual(buffer.readInt(), buffer.readBlockPos(), buffer.readBoolean());
    }

    public static void handle(PacketCultistRitual packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> handleClient(packet));
        ctx.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleClient(PacketCultistRitual packet) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (mc.level.getEntity(packet.entityId) instanceof EntityCultistCleric cleric) {
            cleric.setHomePos(packet.altar, 8);
            cleric.setRitualist(packet.active);
            if (packet.active) {
                float yaw = (float) (Math.atan2(
                        packet.altar.getZ() + 0.5D - cleric.getZ(),
                        packet.altar.getX() + 0.5D - cleric.getX()) * (180.0F / (float) Math.PI)) - 90.0F;
                cleric.setYRot(yaw);
                cleric.setYBodyRot(yaw);
                cleric.yHeadRot = yaw;
            }
        }
    }
}
