package arcaneresearch.common.lib.network.fx;
import net.minecraft.tags.BlockItemTags;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.common.lib.utils.Utils;

import java.awt.*;
import java.util.ArrayList;
import java.util.function.Supplier;

public class PacketFXScanSource implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketFXScanSource> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "fx_scan_source"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketFXScanSource> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketFXScanSource::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private static final int C_QUARTZ = 0xE5DED5;
    private static final int C_IRON = 0xD8AF93;
    private static final int C_LAPIS = 0x1445BC;
    private static final int C_GOLD = 0xFCEE4B;
    private static final int C_DIAMOND = 0x5DECF5;
    private static final int C_EMERALD = 0x17DD62;
    private static final int C_REDSTONE = 0xFF0000;
    private static final int C_COAL = 0x101010;
    private static final int C_SILVER = 0xDAD9FD;
    private static final int C_TIN = 0xEFEFFB;
    private static final int C_COPPER = 0xFD9C55;
    private static final int C_AMBER = 0xFDB325;
    private static final int C_CINNABAR = 0x9B0508;
    private static final int C_VISNERITE = 0x8A2BE2;
    private static final int C_DEFAULT = 0xC0C0C0;
    private final long loc;
    private final int size;

    public PacketFXScanSource(BlockPos pos, int size) {
        this.loc = pos.asLong();
        this.size = size;
    }

    private PacketFXScanSource(long loc, int size) {
        this.loc = loc;
        this.size = size;
    }

    public static void encode(PacketFXScanSource packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeLong(packet.loc);
        buffer.writeByte(packet.size);
    }

    public static PacketFXScanSource decode(RegistryFriendlyByteBuf buffer) {
        long loc = buffer.readLong();
        int size = buffer.readByte();
        return new PacketFXScanSource(loc, size);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = "arcaneresearch", value = net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class ClientHandler {
        private ClientHandler() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void register(net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, ClientHandler::handle);
        }

        private static void handle(PacketFXScanSource packet, IPayloadContext ctx) {
            Level level = net.minecraft.client.Minecraft.getInstance().level;
            if (level == null) return;
            BlockPos center = BlockPos.of(packet.loc);
            startScan(level, center, packet.size);
        }

        private static void startScan(Level level, BlockPos pos, int r) {
            int range = 4 + r * 4;
            ArrayList<BlockPos> positions = new ArrayList<>();
            for (int xx = -range; xx <= range; xx++) {
                for (int yy = -range; yy <= range; yy++) {
                    for (int zz = -range; zz <= range; zz++) {
                        BlockPos p = pos.offset(xx, yy, zz);
                        if (Utils.isOreBlock(level, p)) {
                            positions.add(p);
                        }
                    }
                }
            }
            while (!positions.isEmpty()) {
                BlockPos start = positions.get(0);
                ArrayList<BlockPos> group = new ArrayList<>();
                group.add(start);
                positions.remove(0);
                calcGroup(level, start, group, positions);
                if (!group.isEmpty()) {
                    int color = getOreColor(level, start);
                    double x = 0.0;
                    double y = 0.0;
                    double z = 0.0;
                    for (BlockPos p : group) {
                        x += p.getX() + 0.5;
                        y += p.getY() + 0.5;
                        z += p.getZ() + 0.5;
                    }
                    x /= group.size();
                    y /= group.size();
                    z /= group.size();
                    double dis = Math.sqrt(pos.distToCenterSqr(x, y, z));
                    Color c = new Color(color);
                    float rf = c.getRed() / 255f;
                    float gf = c.getGreen() / 255f;
                    float bf = c.getBlue() / 255f;
                    float q = (rf + gf + bf) / 3f;
                    if (level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel) {
                        arcaneresearch.client.fx.particles.FXGeneric fb = new arcaneresearch.client.fx.particles.FXGeneric(clientLevel, x, y, z, 0.0, 0.0, 0.0);
                        fb.setMaxAge(44);
                        fb.setColor(rf, gf, bf);
                        fb.setAlphaKeyframes(0.0f, 1.0f, 0.8f, 0.0f);
                        fb.setParticles(240, 15, 1);
                        fb.setGridSize(16);
                        fb.setLoop(true);
                        fb.setScale(9.0f * 0.1f);
                        fb.setLayer(q < 0.25f ? 3 : 2);
                        fb.setRotationSpeed(0.0f);
                        arcaneresearch.client.fx.ParticleEngine.addEffectWithDelay(clientLevel, fb, (int) (dis * 3.0));
                    }
                }
            }
        }

        private static void calcGroup(Level level, BlockPos start, ArrayList<BlockPos> group, ArrayList<BlockPos> positions) {
            BlockState startState = level.getBlockState(start);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos neighbor = start.offset(x, y, z);
                        BlockState neighborState = level.getBlockState(neighbor);
                        if (neighborState.equals(startState) && positions.contains(neighbor)) {
                            positions.remove(neighbor);
                            group.add(neighbor);
                            if (positions.isEmpty()) {
                                return;
                            }
                            calcGroup(level, neighbor, group, positions);
                        }
                    }
                }
            }
        }

        private static int getOreColor(Level level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.is(Blocks.BEDROCK)) {
                return C_DEFAULT;
            }
            if (state.is(BlockTags.IRON_ORES)) {
                return C_IRON;
            }
            if (state.is(BlockItemTags.COAL_ORES.block())) {
                return C_COAL;
            }
            if (state.is(BlockItemTags.REDSTONE_ORES.block())) {
                return C_REDSTONE;
            }
            if (state.is(BlockTags.GOLD_ORES)) {
                return C_GOLD;
            }
            if (state.is(BlockItemTags.LAPIS_ORES.block())) {
                return C_LAPIS;
            }
            if (state.is(BlockItemTags.DIAMOND_ORES.block())) {
                return C_DIAMOND;
            }
            if (state.is(BlockItemTags.EMERALD_ORES.block())) {
                return C_EMERALD;
            }
            if (state.is(BlockTags.COPPER_ORES)) {
                return C_COPPER;
            }
            if (state.is(Blocks.NETHER_QUARTZ_ORE)) {
                return C_QUARTZ;
            }
            String regName = state.getBlock().getDescriptionId().toLowerCase();
            if (regName.contains("silver")) return C_SILVER;
            if (regName.contains("tin")) return C_TIN;
            if (regName.contains("amber")) return C_AMBER;
            if (regName.contains("cinnabar")) return C_CINNABAR;
            if (regName.contains("quartz")) return C_QUARTZ;
            if (regName.contains("visnerite")) return C_VISNERITE;
            if (state.is(BlockTags.ORES)) {
                return arcaneresearch.helper.OreColorAnalyzerHelper.getGeneratedOreColor(state, level, pos);
            }
            return C_DEFAULT;
        }
    }
}
