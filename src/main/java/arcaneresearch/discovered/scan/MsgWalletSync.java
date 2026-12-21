package arcaneresearch.discovered.scan;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgWalletSync implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgWalletSync> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "wallet_sync"));
    public static final StreamCodec<FriendlyByteBuf, MsgWalletSync> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgWalletSync::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static final int MAX_ENTRIES = 4096;
    private static final int MAX_KEY_LEN = 64;

    private final Map<String, Integer> wallet = new LinkedHashMap<>();
    private final Map<String, Integer> bonus = new LinkedHashMap<>();

    public MsgWalletSync() {
    }

    public MsgWalletSync(Map<String, Integer> wallet, Map<String, Integer> bonus) {
        if (wallet != null) {
            for (Map.Entry<String, Integer> e : wallet.entrySet()) {
                String k = e.getKey();
                Integer v = e.getValue();
                if (k != null && v != null && v > 0) {
                    this.wallet.put(k, v);
                }
            }
        }
        if (bonus != null) {
            for (Map.Entry<String, Integer> e : bonus.entrySet()) {
                String k = e.getKey();
                Integer v = e.getValue();
                if (k != null && v != null) {
                    this.bonus.put(k, v);
                }
            }
        }
    }

    public void encode(FriendlyByteBuf buf) {
        if (buf == null) {
            return;
        }
        buf.writeVarInt(encodableSize(wallet));
        for (Map.Entry<String, Integer> e : wallet.entrySet()) {
            String k = e.getKey();
            Integer v = e.getValue();
            if (k == null || v == null) {
                continue;
            }
            buf.writeUtf(k, MAX_KEY_LEN);
            buf.writeVarInt(v);
        }
        buf.writeVarInt(encodableSize(bonus));
        for (Map.Entry<String, Integer> e : bonus.entrySet()) {
            String k = e.getKey();
            Integer v = e.getValue();
            if (k == null || v == null) {
                continue;
            }
            buf.writeUtf(k, MAX_KEY_LEN);
            buf.writeVarInt(v);
        }
    }

    private static int encodableSize(Map<String, Integer> map) {
        int size = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (e.getKey() != null && e.getValue() != null) {
                size++;
            }
        }
        return size;
    }

    public MsgWalletSync(FriendlyByteBuf buf) {
        if (buf == null) {
            return;
        }
        int n = buf.readVarInt();
        if (n < 0 || n > MAX_ENTRIES) {
            n = 0;
        }
        for (int i = 0; i < n; i++) {
            String k = buf.readUtf(MAX_KEY_LEN);
            int v = buf.readVarInt();
            wallet.put(k, v);
        }
        int m = buf.readVarInt();
        if (m < 0 || m > MAX_ENTRIES) {
            m = 0;
        }
        for (int i = 0; i < m; i++) {
            String k = buf.readUtf(MAX_KEY_LEN);
            int v = buf.readVarInt();
            bonus.put(k, v);
        }
    }

    public static void handle(MsgWalletSync msg, IPayloadContext ctx) {
        if (msg == null || ctx.flow() != PacketFlow.CLIENTBOUND) {
            return;
        }
        ctx.enqueueWork(() -> applyClient(msg));
    }

    private static void applyClient(MsgWalletSync msg) {
        if (msg == null) {
            return;
        }
        ScanWallet.applyView(msg.wallet, msg.bonus);
    }
}