package arcaneresearch.common.lib.network.wand;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.wands.IFocusHostWand;
import arcaneresearch.common.items.wands.FocusManager;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;

import java.util.function.Supplier;

public class PacketWandFocusChangeToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketWandFocusChangeToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "wand_focus_change_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketWandFocusChangeToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketWandFocusChangeToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.NETWORK);
     
    private int playerId;
    private String focus;

    public PacketWandFocusChangeToServer() {
        this.focus = "";
    }

    public PacketWandFocusChangeToServer(String focus) {
        this.focus = focus == null ? "" : focus;
    }

    public PacketWandFocusChangeToServer(net.minecraft.world.entity.player.Player player, String focus) {
        this.playerId = player.getId();
        this.focus = focus == null ? "" : focus;
    }

    public static void encode(PacketWandFocusChangeToServer msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(0);
        buf.writeInt(msg.playerId);
        buf.writeUtf(msg.focus);
    }

    public static PacketWandFocusChangeToServer decode(RegistryFriendlyByteBuf buf) {
        buf.readInt();
        PacketWandFocusChangeToServer msg = new PacketWandFocusChangeToServer();
        msg.playerId = buf.readInt();
        msg.focus = buf.readUtf();
        return msg;
    }

     
    private static boolean acceptsFocus(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IFocusHost)) {
            return false;
        }
        return !(stack.getItem() instanceof IFocusHostWand wand && wand.isSceptre(stack));
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketWandFocusChangeToServer msg = this;
        ctx.enqueueWork(() -> {




            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null) {
                ItemStack held = player.getMainHandItem();
                if (!acceptsFocus(held)) {
                    held = player.getOffhandItem();
                    if (!acceptsFocus(held)) {
                        held = ItemStack.EMPTY;
                    }
                }
                if (!held.isEmpty()) {
                    LOGGER.debug("Focus change packet from {}: requested {}", player.getName().getString(), msg.focus);
                    FocusManager.changeFocus(held, player.level(), player, msg.focus);
                } else {
                    LOGGER.once("wand.focus.no.host", LogLevel.DEBUG,
                            "Focus change packet from {} ignored: no wand/caster in hand",
                            player.getName().getString());
                }
            }
        });
    }
}
