package arcaneresearch.common.world.features;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.blocks.world.ore.AspectBlockCrystal;
import arcaneresearch.common.blocks.world.ore.ShardType;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.common.world.biomes.BiomeHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CrystalClusterFeature implements Feature {

    private static final int BIOME_CHECK_Y     = 50;
    private static final int BIOME_BIAS        = 6;
    private static final int BIOME_RANGE       = 13;
    private static final int BASE_ATTEMPTS     = 8;
    private static final int BASE_MAX_CRYSTALS = 64;
    private static final int SET_BLOCK_FLAGS   = 0;
    private static final int GENERATION_VALUE  = 1;

    private static final Map<Block, BlockState[]> CRYSTAL_STATES = new ConcurrentHashMap<>();


    private final Identifier configuredBlock;

    private static final Codec<java.util.Optional<Identifier>> CONFIGURED_BLOCK =
            com.mojang.serialization.codecs.RecordCodecBuilder.<java.util.Optional<Identifier>>create(
                    inst -> inst.group(
                            Identifier.CODEC.optionalFieldOf("block").forGetter(o -> o),
                            CompoundTag.CODEC.optionalFieldOf("config")
                                    .forGetter(o -> java.util.Optional.empty())
                    ).apply(inst, (block, config) -> block.isPresent()
                            ? block
                            : config.flatMap(tag -> tag.getString("block").map(Identifier::parse))));

    public static final MapCodec<CrystalClusterFeature> CODEC = MapCodec.assumeMapUnsafe(
            CONFIGURED_BLOCK.xmap(block -> new CrystalClusterFeature(block.orElse(null)),
                    feature -> java.util.Optional.ofNullable(feature.configuredBlock)));

    public CrystalClusterFeature() {
        this(null);
    }

    public CrystalClusterFeature(Identifier configuredBlock) {
        this.configuredBlock = configuredBlock;
    }

    @Override
    public MapCodec<CrystalClusterFeature> codec() {
        return CODEC;
    }

    private static BlockState[] getStates(Block block) {
        return CRYSTAL_STATES.computeIfAbsent(block, b -> {
            BlockState base = b.defaultBlockState();
            BlockState[] arr = new BlockState[4];
            for (int i = 1; i <= 3; i++) {
                arr[i] = base.setValue(AspectBlockCrystal.SIZE, i)
                        .setValue(AspectBlockCrystal.GENERATION, GENERATION_VALUE);
            }
            return arr;
        });
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        if (!ModConfig.generateCrystals) return false;

        ChunkPos chunk = ChunkPos.containing(origin);

        int baseX = chunk.getMinBlockX() + 8;
        int baseZ = chunk.getMinBlockZ() + 8;

        if (BiomeHandler.isBiomeBlacklisted(
                level.getBiome(new BlockPos(baseX, BIOME_CHECK_Y, baseZ)))) {
            return false;
        }

        float density = ModConfig.oreDensity / 100.0f;
        int maxCrystals = Math.round(BASE_MAX_CRYSTALS * density);
        int attempts    = Math.round(BASE_ATTEMPTS * density);
        if (attempts <= 0) return false;

        int minY = level.getMinY();
        // getMaxBuildHeight() equivalent: 1.20.1 compared against the exclusive bound.
        int maxY = level.getMaxY() + 1;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int cc = 0;
        int placed = 0;

        for (int j = 0; j < attempts; j++) {
            int px = baseX + random.nextInt(BIOME_RANGE) - BIOME_BIAS;
            int pz = baseZ + random.nextInt(BIOME_RANGE) - BIOME_BIAS;

            int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, px, pz);
            int yRange   = Math.max(5, surfaceY - 5 - minY);
            int py       = minY + random.nextInt(yRange);

            int md = random.nextInt(6);
            if (random.nextInt(3) == 0) {
                cursor.set(px, py, pz);
                Aspect tag = BiomeHandler.getRandomBiomeTag(level.getBiome(cursor), random);
                md = tag == null ? random.nextInt(6) : ShardType.getMetaByAspect(tag);
            }

            ShardType shard = ShardType.byMetadata(md);
            if (!(shard.getOre() instanceof AspectBlockCrystal)) continue;

            BlockState[] states;
            if (configuredBlock != null) {
                Block configured = BuiltInRegistries.BLOCK.getValue(configuredBlock);
                if (!(configured instanceof AspectBlockCrystal)) continue;
                states = getStates(configured);
            } else {
                states = getStates(shard.getOre());
            }

            for (int xx = -1; xx <= 1; xx++) {
                for (int yy = -1; yy <= 1; yy++) {
                    for (int zz = -1; zz <= 1; zz++) {
                        if (random.nextInt(3) == 0) continue;

                        int ty = py + yy;
                        if (ty < minY || ty >= maxY) continue;

                        cursor.set(px + xx, ty, pz + zz);

                        BlockState bs = level.getBlockState(cursor);
                        if (!bs.getFluidState().isEmpty()) continue;
                        if ((bs.isAir() || bs.canBeReplaced())
                                && AspectBlockCrystal.isTouchingRock(level, cursor)) {
                            int amt = 1 + random.nextInt(3);
                            level.setBlock(cursor, states[amt], SET_BLOCK_FLAGS);
                            cc += amt;
                            placed++;
                        }
                    }
                }
            }
            if (cc > maxCrystals) break;
        }
        return placed > 0;
    }
}
