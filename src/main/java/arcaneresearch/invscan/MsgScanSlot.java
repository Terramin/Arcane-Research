package arcaneresearch.invscan;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgScanSlot implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgScanSlot> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "invscan_scan_slot"));
    public static final StreamCodec<FriendlyByteBuf, MsgScanSlot> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgScanSlot::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private int containerId;
    private int slotIndex;

    public MsgScanSlot() {
    }

    public MsgScanSlot(int containerId, int slotIndex) {
        this.containerId = containerId;
        this.slotIndex = slotIndex;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeVarInt(slotIndex);
    }

    public MsgScanSlot(FriendlyByteBuf buf) {
        containerId = buf.readVarInt();
        slotIndex = buf.readVarInt();
    }

    public static void handle(MsgScanSlot msg, IPayloadContext ctx) {
        if (ctx.flow() != PacketFlow.SERVERBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sender) {
                InvScanServer.handleSlot(sender, msg.containerId, msg.slotIndex);
            }
        });
    }
}