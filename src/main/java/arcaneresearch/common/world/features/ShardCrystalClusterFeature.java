package arcaneresearch.common.world.features;

import arcaneresearch.common.blocks.world.ore.BlockCrystalBase;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

public class ShardCrystalClusterFeature implements Feature {
    private static final int ATTEMPTS = 10;
    private static final int MAX_CRYSTALS = 48;
    private static final int SET_BLOCK_FLAGS = 0;

     
    private static final Codec<Config> LEGACY_CONFIG = Config.CODEC.fieldOf("config").codec();

    public static final MapCodec<ShardCrystalClusterFeature> CODEC = MapCodec.assumeMapUnsafe(
            Codec.either(Config.CODEC, LEGACY_CONFIG)
                    .xmap(either -> either.left().orElseGet(() -> either.right().orElseThrow()),
                            com.mojang.datafixers.util.Either::left)
                    .xmap(ShardCrystalClusterFeature::new, feature -> feature.config));

    private final Config config;

    public ShardCrystalClusterFeature(Config config) {
        this.config = config;
    }

    @Override
    public MapCodec<ShardCrystalClusterFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(@NotNull WorldGenLevel level, @NotNull ChunkGenerator chunkGenerator,
                         @NotNull RandomSource random, @NotNull BlockPos origin) {
        Block block = BuiltInRegistries.BLOCK.getValue(config.block());
        if (!(block instanceof BlockCrystalBase crystalBlock)) {
            return false;
        }

        int baseX = origin.getX();
        int baseZ = origin.getZ();
        int minY = level.getMinY();
        int maxY = level.getMaxY();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int placedCrystals = 0;
        int placed = 0;

        BlockState[] states = new BlockState[4];
        for (int i = 1; i <= 3; i++) {
            states[i] = crystalBlock.defaultBlockState().setValue(BlockCrystalBase.SIZE, i);
        }

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            int px = baseX + random.nextInt(13) - 6;
            int pz = baseZ + random.nextInt(13) - 6;
            int py = origin.getY() + random.nextInt(8) - 4;

            for (int xx = -1; xx <= 1; xx++) {
                for (int yy = -1; yy <= 1; yy++) {
                    for (int zz = -1; zz <= 1; zz++) {
                        if (random.nextInt(3) == 0) continue;
                        int ty = py + yy;
                        if (ty < minY || ty >= maxY) continue;
                        cursor.set(px + xx, ty, pz + zz);
                        BlockState bs = level.getBlockState(cursor);
                        if (!bs.getFluidState().isEmpty()) continue;
                        if ((bs.isAir() || bs.canBeReplaced()) && crystalBlock.isTouchingSupport(level, cursor)) {
                            int amount = 1 + random.nextInt(3);
                            level.setBlock(cursor, states[amount], SET_BLOCK_FLAGS);
                            placedCrystals += amount;
                            placed++;
                        }
                    }
                }
            }
            if (placedCrystals > MAX_CRYSTALS) break;
        }
        return placed > 0;
    }

    public record Config(Identifier block) {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Identifier.CODEC.fieldOf("block").forGetter(Config::block)
        ).apply(inst, Config::new));
    }
}
