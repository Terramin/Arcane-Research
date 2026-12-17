package arcaneresearch.common.lib.network.misc;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.init.ModSounds;

import java.util.function.Supplier;

public class PacketKnowledgeGain implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketKnowledgeGain> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "knowledge_gain"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketKnowledgeGain> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketKnowledgeGain::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final byte type;
    private final String category;

    public PacketKnowledgeGain(IPlayerKnowledge.EnumKnowledgeType type, String category) {
        this.type = (byte) type.ordinal();
        this.category = (category == null) ? "" : category;
    }

    private PacketKnowledgeGain(byte type, String category) {
        this.type = type;
        this.category = category;
    }

    public static void encode(PacketKnowledgeGain packet, RegistryFriendlyByteBuf buf) {
        buf.writeByte(packet.type);
        buf.writeUtf(packet.category);
    }

    public static PacketKnowledgeGain decode(RegistryFriendlyByteBuf buf) {
        return new PacketKnowledgeGain(
                buf.readByte(),
                buf.readUtf(32767)
        );
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketKnowledgeGain packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> handleOnClient(packet));
        }

        private static void handleOnClient(PacketKnowledgeGain packet) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            Player player = mc.player;
            if (player == null || mc.level == null) return;
            IPlayerKnowledge.EnumKnowledgeType type = IPlayerKnowledge.EnumKnowledgeType.values()[packet.type];
            ResearchCategory cat = (!packet.category.isEmpty())
                    ? ResearchCategories.getResearchCategory(packet.category)
                    : null;
            arcaneresearch.client.lib.events.HudHandler.knowledgeGainTrackers.add(
                    new arcaneresearch.client.lib.events.HudHandler.KnowledgeGainTracker(
                            type, cat, 40 + player.getRandom().nextInt(20), player.getRandom().nextLong()));
            ModSounds.LEARN.get();
            mc.level.playLocalSound(
                    player.getX(), player.getY(), player.getZ(),
                    ModSounds.LEARN.get(), SoundSource.AMBIENT,
                    1.0f, 1.0f, false
            );
        }
    }
}
