package arcaneresearch.discovered.table;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.init.ModSounds;

public class MsgPlaceAspect implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgPlaceAspect> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "hex_place_aspect"));
    public static final StreamCodec<FriendlyByteBuf, MsgPlaceAspect> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgPlaceAspect::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private final int q;
    private final int r;
    private final String aspectTag;

    public MsgPlaceAspect(int q, int r, String aspectTag) {
        this.q = q;
        this.r = r;
        this.aspectTag = aspectTag != null ? aspectTag : "";
    }

    public MsgPlaceAspect(FriendlyByteBuf buf) {
        this.q = buf.readInt();
        this.r = buf.readInt();
        this.aspectTag = buf.readUtf();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(q);
        buf.writeInt(r);
        buf.writeUtf(aspectTag);
    }

    public static void handle(MsgPlaceAspect msg, IPayloadContext ctx) {
        if (ctx.flow() != PacketFlow.SERVERBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            HexResearchTableMenu menu =
                    player.containerMenu instanceof HexResearchTableMenu m ? m : null;
            if (menu == null) {
                return;
            }
            ItemStack source = menu.getSlot(1).getItem();
            if (!HexResearchTableMenu.isNoteStack(source)) {
                return;
            }
            HexResearchNoteData note = HexResearchNoteData.getData(source);
            if (note == null) {
                return;
            }
            if (!stageOneComplete(source)) {
                int pct = stageOnePercent(source);
                player.sendOverlayMessage(Component.literal(
                        "Finish Knowledge first (now " + pct + "%)"));
                return;
            }
            ItemStack tools = menu.getSlot(0).getItem();
            if (!HexResearchTableMenu.isInkStack(tools)
                    || tools.getDamageValue() >= tools.getMaxDamage()) {
                return;
            }
            if (msg.aspectTag.isEmpty()) {
                Aspect removed = HexResearchGame.eraseAspect(note, msg.q, msg.r);
                if (removed != null) {
                    damageInk(player, menu);
                }
            } else {
                Aspect aspect;
                try {
                    aspect = Aspect.getAspect(msg.aspectTag);
                } catch (Exception e) {
                    return;
                }
                try {
                    String cellKey = new HexUtils.Hex(msg.q, msg.r).toString();
                    HexResearchNoteData.HexEntry peek = note.hexEntries.get(cellKey);
                    if (peek == null || peek.type != 0 || !note.hexes.containsKey(cellKey)) {
                        return;
                    }
                } catch (Exception e) {
                    return;
                }
                if (!HexEconomy.takeAspect(player, menu, aspect)) {
                    player.sendOverlayMessage(
                            Component.literal("No research points: " + aspect.getName()));
                    return;
                }
                if (HexResearchGame.placeAspect(note, msg.q, msg.r, aspect)
                        != HexResearchGame.PlaceResult.OK) {
                    return;
                }
                damageInk(player, menu);
                if (HexResearchGame.checkCompletion(note, a -> HexResearchGame.isKnown(player, a))) {
                    try {
                        arcaneresearch.api.research.notes.NoteData discovered =
                                arcaneresearch.api.research.notes.NoteData.read(source);
                        if (discovered.key() != null && discovered.key().equals(note.key)) {
                            arcaneresearch.api.research.notes.NoteData.write(source,
                                    arcaneresearch.discovered.note.NotePipeline.markHexSolved(discovered));
                        }
                    } catch (Exception ignored) {
                    }
                    player.level().playSound(null, player.blockPosition(),
                            ModSounds.LEARN.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                }
            }
            HexResearchNoteData.updateData(source, note);
            menu.broadcastChanges();
            HexTableNetwork.sendToPlayer(new MsgSyncNote(note), player);
            HexEconomy.push(player);
        });
    }

    static boolean stageOneComplete(ItemStack stack) {
        try {
            arcaneresearch.api.research.notes.NoteData data =
                    arcaneresearch.api.research.notes.NoteData.read(stack);
            if (data.key() == null || data.key().isEmpty()) {
                return true;
            }
            return data.isInsightComplete();
        } catch (Exception e) {
            return false;
        }
    }

    private static int stageOnePercent(ItemStack stack) {
        try {
            return (int) (arcaneresearch.api.research.notes.NoteData.read(stack)
                    .progress() * 100.0F);
        } catch (Exception e) {
            return 0;
        }
    }

    private static void damageInk(ServerPlayer player, HexResearchTableMenu menu) {
        if (menu == null) {
            return;
        }
        try {
            ItemStack tools = menu.getSlot(0).getItem();
            if (HexResearchTableMenu.isInkStack(tools)) {
                tools.hurtAndBreak(1, player.level(), player, p -> { });
                if (!tools.isEmpty() && tools.getDamageValue() >= tools.getMaxDamage()) {
                    tools.shrink(1);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
