package arcaneresearch.discovered.scan;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.lib.scan.ScanService;
import arcaneresearch.common.lib.scan.ScanTarget;

/**
 * Client -> server request to finish studying a world target.
 *
 * <p>Wire format: {@code kind} byte (1 = block, 2 = entity, 3 = node), then
 * the position or the entity id + type description id. The server never
 * trusts these values: {@link ScanService#completeStudy} re-resolves the
 * target before granting anything.</p>
 */
public class MsgStudyComplete implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgStudyComplete> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "study_complete"));
    public static final StreamCodec<FriendlyByteBuf, MsgStudyComplete> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgStudyComplete::new);

    private static final byte KIND_NONE = 0;
    private static final byte KIND_BLOCK = 1;
    private static final byte KIND_ENTITY = 2;
    private static final byte KIND_NODE = 3;

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private byte kind;
    private BlockPos pos;
    private int entityId;
    private String entityType;

    public MsgStudyComplete() {
    }

    public MsgStudyComplete(ScanTarget target) {
        if (target == null || target.kind() == null) {
            this.kind = KIND_NONE;
            return;
        }
        switch (target.kind()) {
            case BLOCK -> {
                if (target.pos() != null) {
                    this.kind = KIND_BLOCK;
                    this.pos = target.pos();
                }
            }
            case NODE -> {
                if (target.pos() != null) {
                    this.kind = KIND_NODE;
                    this.pos = target.pos();
                }
            }
            case ENTITY -> {
                if (target.entity() != null) {
                    this.kind = KIND_ENTITY;
                    this.entityId = target.entity().getId();
                    this.entityType = target.entity().getType().getDescriptionId();
                }
            }
            default -> this.kind = KIND_NONE;
        }
    }

    public void encode(FriendlyByteBuf buf) {
        if (buf == null) {
            return;
        }
        if ((kind == KIND_BLOCK || kind == KIND_NODE) && pos == null) {
            kind = KIND_NONE;
        }
        if (kind == KIND_ENTITY && entityType == null) {
            entityType = "";
        }
        buf.writeByte(kind);
        if (kind == KIND_BLOCK || kind == KIND_NODE) {
            buf.writeBlockPos(pos);
        } else if (kind == KIND_ENTITY) {
            buf.writeInt(entityId);
            buf.writeUtf(entityType, 128);
        }
    }

    public MsgStudyComplete(FriendlyByteBuf buf) {
        if (buf == null) {
            kind = KIND_NONE;
            return;
        }
        kind = buf.readByte();
        if (kind == KIND_BLOCK || kind == KIND_NODE) {
            pos = buf.readBlockPos();
        } else if (kind == KIND_ENTITY) {
            entityId = buf.readInt();
            entityType = buf.readUtf(128);
        } else {
            kind = KIND_NONE;
        }
    }

    public static void handle(MsgStudyComplete msg, IPayloadContext ctx) {
        if (msg == null || ctx.flow() != PacketFlow.SERVERBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            ScanTarget target = decode(player, msg);
            if (target == null) {
                return;
            }
            ScanService.completeStudy(player, target);
        });
    }

    /** Rebuilds the claimed target from the message, without trusting it. */
    private static ScanTarget decode(ServerPlayer player, MsgStudyComplete msg) {
        if (player == null || msg == null) {
            return null;
        }
        try {
            if ((msg.kind == KIND_BLOCK || msg.kind == KIND_NODE) && msg.pos != null) {
                return msg.kind == KIND_NODE ? ScanTarget.node(msg.pos) : ScanTarget.block(msg.pos);
            }
            if (msg.kind == KIND_ENTITY) {
                Entity entity = player.level().getEntity(msg.entityId);
                if (entity == null || !entity.isAlive()) {
                    return null;
                }
                if (msg.entityType == null
                        || !msg.entityType.equals(entity.getType().getDescriptionId())) {
                    return null;
                }
                return ScanTarget.entity(entity);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
