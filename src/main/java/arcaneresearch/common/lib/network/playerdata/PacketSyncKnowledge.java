package arcaneresearch.common.lib.network.playerdata;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchEntry;

import java.util.function.Supplier;

public class PacketSyncKnowledge implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketSyncKnowledge> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "sync_knowledge"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketSyncKnowledge> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketSyncKnowledge::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private CompoundTag data;

    public PacketSyncKnowledge() {
        this.data = new CompoundTag();
    }

    public PacketSyncKnowledge(Player player) {
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null) {
            this.data = knowledge.serializeNBT();
            for (String key : knowledge.getResearchList()) {
                knowledge.clearResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.POPUP);
                knowledge.clearResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.DISCOVERY);
            }
        } else {
            this.data = new CompoundTag();
        }
    }

    public static void encode(PacketSyncKnowledge msg, RegistryFriendlyByteBuf buf) {
        buf.writeNbt(msg.data);
    }

    public static PacketSyncKnowledge decode(RegistryFriendlyByteBuf buf) {
        PacketSyncKnowledge msg = new PacketSyncKnowledge();
        msg.data = buf.readNbt();
        return msg;
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketSyncKnowledge msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> handleOnClient(msg));
        }

        private static void handleOnClient(PacketSyncKnowledge msg) {
            Player player = net.minecraft.client.Minecraft.getInstance().player;
            if (player == null) return;
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null && msg.data != null) {
                knowledge.deserializeNBT(msg.data);
                for (String key : knowledge.getResearchList()) {
                    if (knowledge.hasResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.POPUP)) {
                        ResearchEntry entry = ResearchCategories.getResearch(key);
                        if (entry != null) {
                            net.minecraft.client.Minecraft.getInstance().gui.toastManager().addToast(new arcaneresearch.client.gui.ResearchToast(entry));
                        }
                        knowledge.clearResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.POPUP);
                    }
                    if (knowledge.hasResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.DISCOVERY)) {
                        ResearchEntry entry = ResearchCategories.getResearch(key);
                        if (entry != null) {
                            net.minecraft.client.Minecraft.getInstance().gui.toastManager().addToast(arcaneresearch.client.gui.ResearchToast.discovered(entry));
                        }
                        knowledge.clearResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.DISCOVERY);
                    }
                }
            }
        }
    }
}
