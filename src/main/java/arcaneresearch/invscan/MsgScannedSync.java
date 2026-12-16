package arcaneresearch.invscan;

import java.util.ArrayList;
import java.util.List;

import arcaneresearch.Arcaneresearch;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgScannedSync implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgScannedSync> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "invscan_scanned_sync"));
    public static final StreamCodec<FriendlyByteBuf, MsgScannedSync> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgScannedSync::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static final int MAX_KEYS = 8192;
    private static final int MAX_KEY_LEN = 128;

    private final List<String> keys = new ArrayList<>();
    private boolean replace;

    public MsgScannedSync() {
    }

    public MsgScannedSync(List<String> keys, boolean replace) {
        this.replace = replace;
        if (keys != null) {
            for (String k : keys) {
                if (k != null && !k.isEmpty()) {
                    this.keys.add(k);
                }
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(replace);
        buf.writeVarInt(keys.size());
        for (String k : keys) {
            String safe = k == null ? "" : k;
            if (safe.length() > MAX_KEY_LEN) {
                safe = safe.substring(0, MAX_KEY_LEN);
            }
            buf.writeUtf(safe, MAX_KEY_LEN);
        }
    }

    public MsgScannedSync(FriendlyByteBuf buf) {
        replace = buf.readBoolean();
        int n = buf.readVarInt();
        if (n < 0 || n > MAX_KEYS) {
            n = 0;
        }
        for (int i = 0; i < n; i++) {
            keys.add(buf.readUtf(MAX_KEY_LEN));
        }
    }

     





    @FunctionalInterface
    public interface ClientHandler {
        void apply(java.util.List<String> keys, boolean replace);
    }

    private static ClientHandler clientHandler;

    public static void setClientHandler(ClientHandler handler) {
        clientHandler = handler;
    }

    public static void handle(MsgScannedSync msg, IPayloadContext ctx) {
        if (msg == null || ctx.flow() != PacketFlow.CLIENTBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            ClientHandler handler = clientHandler;
            if (handler == null) {
                return;
            }
            try {
                handler.apply(msg.keys, msg.replace);
            } catch (Exception e) {
                Arcaneresearch.LOGGER.warn("InvScan: failed to apply scanned sync", e);
            }
        });
    }
}