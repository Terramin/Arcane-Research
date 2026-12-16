package arcaneresearch.common.lib.network.misc;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketItemToClientContainer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketItemToClientContainer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "item_to_client_container"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketItemToClientContainer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketItemToClientContainer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private int windowId;
    private int slot;
    private ItemStack item;

    public PacketItemToClientContainer() {
    }

    public PacketItemToClientContainer(int windowIdIn, int slotIn, ItemStack itemIn) {
        windowId = windowIdIn;
        slot = slotIn;
        item = itemIn == null ? ItemStack.EMPTY : itemIn.copy();
    }

    public static void encode(PacketItemToClientContainer msg, RegistryFriendlyByteBuf buf) {
        buf.writeInt(msg.windowId);
        buf.writeInt(msg.slot);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.item == null ? ItemStack.EMPTY : msg.item);
    }

    public static PacketItemToClientContainer decode(RegistryFriendlyByteBuf buf) {
        PacketItemToClientContainer msg = new PacketItemToClientContainer();
        msg.windowId = buf.readInt();
        msg.slot = buf.readInt();
        msg.item = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
        return msg;
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.NETWORK);

        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketItemToClientContainer message, IPayloadContext ctx) {
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.player != null && mc.player.containerMenu.containerId == message.windowId) {
                    mc.player.containerMenu.setItem(message.slot, 0, message.item);
                }
            } catch (Exception e) {
                LOGGER.error("Failed to apply container slot update for window {}", message.windowId, e);
            }
        }
    }
}
