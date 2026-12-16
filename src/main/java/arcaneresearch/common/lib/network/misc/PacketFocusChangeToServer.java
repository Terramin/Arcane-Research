package arcaneresearch.common.lib.network.misc;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.common.items.wands.FocusManager;

import java.util.function.Supplier;

public class PacketFocusChangeToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFocusChangeToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "focus_change_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFocusChangeToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFocusChangeToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final String focus;

    public PacketFocusChangeToServer(String focus) {
        this.focus = focus;
    }

    public static void encode(PacketFocusChangeToServer packet, RegistryFriendlyByteBuf buf) {
        buf.writeUtf(packet.focus);
    }

    public static PacketFocusChangeToServer decode(RegistryFriendlyByteBuf buf) {
        return new PacketFocusChangeToServer(buf.readUtf(32767));
    }

    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketFocusChangeToServer packet = this;
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                return;
            }
            ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!mainHand.isEmpty() && mainHand.getItem() instanceof IFocusHost) {
                changeFocus(mainHand, player, packet.focus);
                return;
            }
            ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
            if (!offHand.isEmpty() && offHand.getItem() instanceof IFocusHost) {
                changeFocus(offHand, player, packet.focus);
            }
        });
    }

    private static void changeFocus(ItemStack casterStack, ServerPlayer player, String focusKey) {
        if ("REMOVE".equals(focusKey)) {
            FocusManager.removeFocus(casterStack, player);
        } else {
            FocusManager.changeFocus(casterStack, player.level(), player, focusKey);
        }
    }
}
