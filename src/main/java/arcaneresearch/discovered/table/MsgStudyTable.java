package arcaneresearch.discovered.table;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.discovered.scan.ScanTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgStudyTable implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgStudyTable> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "hex_study_table"));
    public static final StreamCodec<FriendlyByteBuf, MsgStudyTable> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgStudyTable::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private final BlockPos pos;

    public MsgStudyTable() {
        this.pos = null;
    }

    public MsgStudyTable(BlockPos pos) {
        this.pos = pos;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    public MsgStudyTable(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
    }

    public static void handle(MsgStudyTable msg, IPayloadContext ctx) {
        if (ctx.flow() != PacketFlow.SERVERBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player) || msg.pos == null) {
                return;
            }
            try {
                if (!ScanTargets.holdingThaumometer(player)) {
                    return;
                }
                if (player.getEyePosition().distanceTo(Vec3.atCenterOf(msg.pos))
                        > ScanTargets.RANGE + 1.0D) {
                    return;
                }
                Direction side = HexTableFormer.findPairSide(player.level(), msg.pos);
                if (side == null) {
                    return;
                }
                HexTableFormer.form(player.level(), msg.pos, side);
            } catch (Exception e) {
                Arcaneresearch.LOGGER.warn("MsgStudyTable: failed to form table at {}", msg.pos, e);
            }
        });
    }
}