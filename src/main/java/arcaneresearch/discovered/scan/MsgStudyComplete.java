package arcaneresearch.discovered.scan;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.aspects.AspectList;

public class MsgStudyComplete implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgStudyComplete> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "study_complete"));
    public static final StreamCodec<FriendlyByteBuf, MsgStudyComplete> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgStudyComplete::new);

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

    public MsgStudyComplete(ScanTargets.Target target) {
        if (target == null || target.kind == null) {
            this.kind = 0;
            return;
        }
        if (target.kind == ScanTargets.Kind.BLOCK && target.pos != null) {
            this.kind = 1;
            this.pos = target.pos;
        } else if (target.kind == ScanTargets.Kind.NODE && target.pos != null) {
            this.kind = 3;
            this.pos = target.pos;
        } else if (target.kind == ScanTargets.Kind.ENTITY && target.entity != null) {
            this.kind = 2;
            this.entityId = target.entity.getId();
            this.entityType = target.entity.getType().getDescriptionId();
        } else {
            this.kind = 0;
        }
    }

    public void encode(FriendlyByteBuf buf) {
        if (buf == null) {
            return;
        }
        if ((kind == 1 || kind == 3) && pos == null) {
            kind = 0;
        }
        if (kind == 2 && entityType == null) {
            entityType = "";
        }
        buf.writeByte(kind);
        if (kind == 1 || kind == 3) {
            buf.writeBlockPos(pos);
        } else if (kind == 2) {
            buf.writeInt(entityId);
            buf.writeUtf(entityType, 128);
        }
    }

    public MsgStudyComplete(FriendlyByteBuf buf) {
        if (buf == null) {
            kind = 0;
            return;
        }
        kind = buf.readByte();
        if (kind == 1 || kind == 3) {
            pos = buf.readBlockPos();
        } else if (kind == 2) {
            entityId = buf.readInt();
            entityType = buf.readUtf(128);
        } else {
            kind = 0;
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
            ScanTargets.Target target = validate(player, msg);
            if (target == null) {
                return;
            }
            Level level = player.level();
            String key = ScanTargets.scannedKey(level, target, player);
            if (key.isEmpty()) {
                player.sendOverlayMessage(Component.literal("Unknown object"));
                return;
            }
            if (ScanWallet.hasScanned(player, key)) {
                return;
            }
            AspectList aspects = ScanTargets.aspectsFor(level, target, player);
            ScanRewards.grant(player, key, aspects, false);
        });
    }

    private static ScanTargets.Target validate(ServerPlayer player, MsgStudyComplete msg) {
        if (player == null || msg == null) {
            return null;
        }
        try {
            Level level = player.level();
            if (msg.kind == 1 && msg.pos != null) {
                if (player.getEyePosition().distanceTo(
                        net.minecraft.world.phys.Vec3.atCenterOf(msg.pos)) > ScanTargets.RANGE + 1.0D) {
                    return null;
                }
                BlockHitResult hit = ScanTargets.blockRay(level, player, ScanTargets.RANGE);
                if (hit.getType() == HitResult.Type.BLOCK && msg.pos.equals(hit.getBlockPos())) {
                    return new ScanTargets.Target(
                            ScanTargets.Kind.BLOCK, msg.pos, null, "");
                }
                return null;
            }
            if (msg.kind == 3 && msg.pos != null) {
                if (player.getEyePosition().distanceTo(
                        net.minecraft.world.phys.Vec3.atCenterOf(msg.pos)) > ScanTargets.RANGE + 1.0D) {
                    return null;
                }
                BlockHitResult hit = ScanTargets.blockRay(level, player, ScanTargets.RANGE);
                if (hit.getType() == HitResult.Type.BLOCK && msg.pos.equals(hit.getBlockPos())) {
                    try {
                        if (level.getBlockEntity(msg.pos)
                                instanceof arcaneresearch.common.lib.aura.INode) {
                            return new ScanTargets.Target(
                                    ScanTargets.Kind.NODE, msg.pos, null, "");
                        }
                    } catch (Exception ignored) {
                    }
                }
                return null;
            }
            if (msg.kind == 2) {
                Entity entity = level.getEntity(msg.entityId);
                if (entity == null || !entity.isAlive()) {
                    return null;
                }
                if (msg.entityType == null
                        || !msg.entityType.equals(entity.getType().getDescriptionId())) {
                    return null;
                }
                if (player.getEyePosition().distanceTo(entity.position())
                        > ScanTargets.RANGE + entity.getBbHeight() + 1.0D) {
                    return null;
                }
                return new ScanTargets.Target(
                        ScanTargets.Kind.ENTITY, null, entity, "");
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}