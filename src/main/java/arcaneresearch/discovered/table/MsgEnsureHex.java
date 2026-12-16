package arcaneresearch.discovered.table;

import arcaneresearch.api.research.notes.NoteData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgEnsureHex implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgEnsureHex> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "hex_ensure"));
    public static final StreamCodec<FriendlyByteBuf, MsgEnsureHex> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgEnsureHex::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public MsgEnsureHex() {
    }

    public MsgEnsureHex(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(MsgEnsureHex msg, IPayloadContext ctx) {
        if (ctx.flow() != PacketFlow.SERVERBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof HexResearchTableMenu menu)) {
                return;
            }
            ItemStack stack = menu.getSlot(1).getItem();
            if (stack.isEmpty() || !HexResearchTableMenu.isNoteStack(stack)
                    || HexResearchNoteData.getData(stack) != null) {
                return;
            }
            NoteData data;
            try {
                data = NoteData.read(stack);
            } catch (Exception e) {
                return;
            }
            String key = data.key;
            if (key == null || key.isEmpty()) {
                return;
            }
            if (!MsgPlaceAspect.stageOneComplete(stack)) {
                int pct;
                try {
                    pct = (int) (data.getTotalProgress() * 100.0F);
                } catch (Exception e) {
                    pct = 0;
                }
                player.sendOverlayMessage(Component.literal(
                        "Finish Knowledge first (now " + pct + "%)"));
                return;
            }
            HexResearchNoteData note;
            try {
                note = HexResearchGame.createNote(
                        key, HexStages.targetsFor(key), HexStages.colorFor(key),
                        new java.util.Random(player.getRandom().nextLong()));
            } catch (Exception e) {
                return;
            }
            HexResearchNoteData.updateData(stack, note);
            menu.broadcastChanges();
            HexTableNetwork.sendToPlayer(new MsgSyncNote(note), player);
        });
    }
}