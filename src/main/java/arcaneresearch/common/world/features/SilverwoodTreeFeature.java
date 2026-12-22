package arcaneresearch.common.world.features;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import arcaneresearch.init.ModBlocks;












public class SilverwoodTreeFeature implements Feature {


    private static final int MIN_HEIGHT = 7;
    private static final int RANDOM_HEIGHT = 4;

    private final boolean worldGen;

    public SilverwoodTreeFeature(boolean worldGen) {
        this.worldGen = worldGen;
    }

    @Override
    public MapCodec<SilverwoodTreeFeature> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        return generateTree(level, random, origin, this.worldGen);
    }

    public boolean generateTree(WorldGenLevel level, RandomSource random, BlockPos pos, boolean worldGen) {
        int height = random.nextInt(RANDOM_HEIGHT) + MIN_HEIGHT;
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();


        int minY = level.getMinY();
        // 1.20.1 compared against the exclusive getMaxBuildHeight(); getMaxY() is inclusive in 26.4.
        int maxY = level.getMaxY() + 1;
        if (y <= minY || y + height + 1 > maxY) return false;

        BlockPos soilPos = new BlockPos(x, y - 1, z);
        BlockState soil = level.getBlockState(soilPos);

        if (!Blocks.OAK_SAPLING.defaultBlockState().canSurvive(level, pos)) return false;

        if (soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.MYCELIUM)) {
            level.setBlock(soilPos, Blocks.DIRT.defaultBlockState(), worldGen ? 2 : 3);
        }

        if (y >= maxY - height - 1) return false;

        if (!hasSpaceForTree(level, x, y, z, height)) return false;


        int flags = worldGen ? 2 : 3;

        BlockState logY = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState logX = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState logZ = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState knotY = ModBlocks.SILVERWOOD_LOG_KNOT.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leafState = ModBlocks.SILVERWOOD_LEAVES.get().defaultBlockState();



        generateLeafCanopy(level, random, x, y, z, height, leafState, flags);
        generateTrunk(level, random, x, y, z, height, logY, logX, logZ, knotY, flags);
        LeafDistanceHelper.update(level, x - 6, y, z - 6, x + 6, y + height + 6, z + 6);


        if (worldGen) generateShimmerleaf(level, random, pos);
        return true;
    }

    private boolean hasSpaceForTree(WorldGenLevel level, int x, int y, int z, int height) {
        int minY = level.getMinY();
        // 1.20.1 compared against the exclusive getMaxBuildHeight(); getMaxY() is inclusive in 26.4.
        int maxY = level.getMaxY() + 1;

        for (int i1 = y; i1 <= y + 1 + height; ++i1) {
            if (i1 < minY || i1 >= maxY) return false;

            int spread = 1;
            if (i1 == y) spread = 0;
            if (i1 >= y + 1 + height - 2) spread = 3;

            for (int j1 = x - spread; j1 <= x + spread; ++j1) {
                for (int k1 = z - spread; k1 <= z + spread; ++k1) {
                    BlockState state = level.getBlockState(new BlockPos(j1, i1, k1));
                    if (state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced()) continue;
                    if (i1 > y) return false;
                }
            }
        }
        return true;
    }

    private void generateLeafCanopy(WorldGenLevel level, RandomSource random,
                                    int x, int y, int z, int height, BlockState leafState, int flags) {
        int leafStart = y + height - 5;
        int leafEnd = y + height + 3 + random.nextInt(3);
        int centerMin = y + height - 3;
        int centerMax = y + height;

        for (int ly = leafStart; ly <= leafEnd; ly++) {
            int centerY = Math.clamp(ly, centerMin, centerMax);
            double dy = ly - centerY;
            double dySq = dy * dy;

            for (int lx = x - 5; lx <= x + 5; lx++) {
                double dx = lx - x;
                double dxSq = dx * dx;

                for (int lz = z - 5; lz <= z + 5; lz++) {
                    double dz = lz - z;
                    double dist = dxSq + dySq + dz * dz;


                    if (dist >= 10 + random.nextInt(8)) continue;

                    BlockPos leafPos = new BlockPos(lx, ly, lz);
                    BlockState state = level.getBlockState(leafPos);

                    if (state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced()) {
                        setBlockReplaceable(level, leafPos, leafState, flags);
                    }
                }
            }
        }
    }

    private void generateTrunk(WorldGenLevel level, RandomSource random,
                               int x, int y, int z, int height,
                               BlockState logY, BlockState logX, BlockState logZ, BlockState knotY, int flags) {

        int knotIndex = (random.nextInt(10) == 0) ? (1 + random.nextInt(Math.max(1, height - 1))) : -1;


        for (int ty = 0; ty < height; ty++) {
            BlockPos center = new BlockPos(x, y + ty, z);
            if (!isReplaceableForTree(level, center)) continue;

            setBlockReplaceable(level, center, (ty == knotIndex ? knotY : logY), flags);
            setBlockReplaceable(level, center.offset(-1, 0, 0), logY, flags);
            setBlockReplaceable(level, center.offset(1, 0, 0), logY, flags);
            setBlockReplaceable(level, center.offset(0, 0, -1), logY, flags);
            setBlockReplaceable(level, center.offset(0, 0, 1), logY, flags);
        }


        setBlockReplaceable(level, new BlockPos(x, y + height, z), logY, flags);



        setBlockReplaceable(level, new BlockPos(x - 1, y, z - 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, y, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x - 1, y, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, y, z - 1), logY, flags);

        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x - 1, y + 1, z - 1), logY, flags);
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x + 1, y + 1, z + 1), logY, flags);
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x - 1, y + 1, z + 1), logY, flags);
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x + 1, y + 1, z - 1), logY, flags);

        setBlockReplaceable(level, new BlockPos(x - 2, y, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x + 2, y, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x, y, z - 2), logZ, flags);
        setBlockReplaceable(level, new BlockPos(x, y, z + 2), logZ, flags);

        setBlockReplaceable(level, new BlockPos(x - 2, y - 1, z), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 2, y - 1, z), logY, flags);
        setBlockReplaceable(level, new BlockPos(x, y - 1, z - 2), logY, flags);
        setBlockReplaceable(level, new BlockPos(x, y - 1, z + 2), logY, flags);


        int flareY = y + height - 4;

        setBlockReplaceable(level, new BlockPos(x - 1, flareY, z - 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, flareY, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x - 1, flareY, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, flareY, z - 1), logY, flags);

        int lowerFlareY = flareY - 1;
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x - 1, lowerFlareY, z - 1), logY, flags);
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x + 1, lowerFlareY, z + 1), logY, flags);
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x - 1, lowerFlareY, z + 1), logY, flags);
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x + 1, lowerFlareY, z - 1), logY, flags);

        setBlockReplaceable(level, new BlockPos(x - 2, flareY, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x + 2, flareY, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x, flareY, z - 2), logZ, flags);
        setBlockReplaceable(level, new BlockPos(x, flareY, z + 2), logZ, flags);
    }

    private void generateShimmerleaf(WorldGenLevel level, RandomSource random, BlockPos treePos) {
        BlockState shimmerState = ModBlocks.SHIMMERLEAF.get().defaultBlockState();
        int tx = treePos.getX(), ty = treePos.getY(), tz = treePos.getZ();

        for (int i = 0; i < 18; i++) {
            int fx = tx + random.nextInt(8) - random.nextInt(8);
            int fy = ty + random.nextInt(4) - random.nextInt(4);
            int fz = tz + random.nextInt(8) - random.nextInt(8);

            BlockPos pos = new BlockPos(fx, fy, fz);
            if (!level.getBlockState(pos).isAir()) continue;

            BlockPos below = pos.below();
            BlockState ground = level.getBlockState(below);

            if (ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.SAND)) {
                level.setBlock(pos, shimmerState, 3);
            }
        }
    }

     
    private static void setBlockReplaceable(LevelAccessor level, BlockPos pos, BlockState state, int flags) {
        if (isReplaceableForTree(level, pos)) {
            level.setBlock(pos, state, flags);
        }
    }

    private static boolean isReplaceableForTree(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced();
    }

}
