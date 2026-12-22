package arcaneresearch.common.lib.network.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Supplier;

public class PacketBiomeChange implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketBiomeChange> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "biome_change"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketBiomeChange> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketBiomeChange::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final int x;
    private final int y;
    private final int z;
    private final String biomeId;

    public PacketBiomeChange(BlockPos pos, ResourceKey<Biome> biome) {
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
        this.biomeId = biome.identifier().toString();
    }

    /** Section-local index of a block coordinate inside a 16x16x16 biome container. */
    static int biomeLocalIndex(int blockCoord) {
        return blockCoord & 15;
    }

    public PacketBiomeChange(int x, int y, int z, String biomeId) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.biomeId = biomeId;
    }

    public static void encode(PacketBiomeChange packet, RegistryFriendlyByteBuf buf) {
        buf.writeInt(packet.x);
        buf.writeInt(packet.y);
        buf.writeInt(packet.z);
        buf.writeUtf(packet.biomeId);
    }

    public static PacketBiomeChange decode(RegistryFriendlyByteBuf buf) {
        return new PacketBiomeChange(
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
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

        private static void handle(PacketBiomeChange packet, IPayloadContext ctx) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            Level level = mc.level;
            if (level == null) return;
            BlockPos pos = new BlockPos(packet.x, packet.y, packet.z);
            Identifier biomeRL = Identifier.tryParse(packet.biomeId);
            var biomeRegistry = level.registryAccess().lookupOrThrow(Registries.BIOME);
            Holder<Biome> biomeHolder = biomeRegistry.get(ResourceKey.create(Registries.BIOME, biomeRL)).orElse(null);
            if (biomeHolder == null) return;
            LevelChunk chunk = level.getChunkAt(pos);
            int sectionIndex = level.getSectionIndex(pos.getY());
            if (sectionIndex >= 0 && sectionIndex < chunk.getSections().length) {
                LevelChunkSection section = chunk.getSection(sectionIndex);
                // 26.4 biome containers are 16x16x16 block-indexed; quart indexing would address the wrong cell.
                int bx = biomeLocalIndex(pos.getX());
                int by = biomeLocalIndex(pos.getY());
                int bz = biomeLocalIndex(pos.getZ());
                if (section.getBiomes() instanceof PalettedContainer<Holder<Biome>> biomes) {
                    biomes.set(bx, by, bz, biomeHolder);
                }
                mc.levelExtractor.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }
}
