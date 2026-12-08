package arcaneresearch.common.world.features;

import arcaneresearch.common.blocks.world.ore.BlockCrystalBase;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public class ShardCrystalClusterFeature extends Feature<ShardCrystalClusterFeature.Config> {
    private static final int ATTEMPTS = 10;
    private static final int MAX_CRYSTALS = 48;
    private static final int SET_BLOCK_FLAGS = 0;

    public ShardCrystalClusterFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Block block = ForgeRegistries.BLOCKS.getValue(context.config().block());
        if (!(block instanceof BlockCrystalBase crystalBlock)) {
            return false;
        }

        int baseX = origin.getX();
        int baseZ = origin.getZ();
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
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

    public record Config(ResourceLocation block) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ResourceLocation.CODEC.fieldOf("block").forGetter(Config::block)
        ).apply(inst, Config::new));
    }
}
