package arcaneresearch.discovered.table;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgSyncNote implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgSyncNote> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "hex_sync_note"));
    public static final StreamCodec<FriendlyByteBuf, MsgSyncNote> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgSyncNote::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private final CompoundTag tag;

    public MsgSyncNote(HexResearchNoteData note) {
        CompoundTag nbt = new CompoundTag();
        if (note != null) {
            note.writeToNBT(nbt);
        }
        this.tag = nbt;
    }

    public MsgSyncNote(FriendlyByteBuf buf) {
        this.tag = buf.readNbt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(tag);
    }

     





    @FunctionalInterface
    public interface ClientHandler {
        void handle(CompoundTag tag);
    }

    private static ClientHandler clientHandler;

    public static void setClientHandler(ClientHandler handler) {
        clientHandler = handler;
    }

    public static void handle(MsgSyncNote msg, IPayloadContext ctx) {
        if (ctx.flow() != PacketFlow.CLIENTBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            ClientHandler handler = clientHandler;
            if (handler != null) {
                handler.handle(msg.tag);
            }
        });
    }
}
