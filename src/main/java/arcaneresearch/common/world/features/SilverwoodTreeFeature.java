package arcaneresearch.common.world.features;

import com.mojang.serialization.Codec;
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
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.IPlantable;
import arcaneresearch.init.ModBlocks;

/**
 * Silverwood tree, faithful port of Thaumcraft 1.12.2 {@code WorldGenSilverwoodTrees}.
 *
 * <p>Differences vs. original that cannot exist in 1.20.1 are noted:
 * the original distinguishes {@code doBlockNotify} (sapling -> true, worldgen -> false).
 * In 1.20.1 vanilla {@code SaplingBlock}/{@code AbstractTreeGrower} handles sapling removal,
 * restoration, stage and events, so this feature only needs {@link #worldGen}:
 * <ul>
 *   <li>{@code worldGen=true}: block flag 2 + shimmerleaf (natural worldgen, original {@code doBlockNotify=false})</li>
 *   <li>{@code worldGen=false}: block flag 3 + no shimmerleaf (sapling-grown, original {@code doBlockNotify=true})</li>
 * </ul>
 */
public class SilverwoodTreeFeature extends Feature<NoneFeatureConfiguration> {

    // original sapling: new WorldGenSilverwoodTrees(true, 7, 4); height = random.nextInt(4) + 7 -> [7,10]
    private static final int MIN_HEIGHT = 7;
    private static final int RANDOM_HEIGHT = 4;

    private final boolean worldGen;

    public SilverwoodTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        this(codec, true);
    }

    public SilverwoodTreeFeature(Codec<NoneFeatureConfiguration> codec, boolean worldGen) {
        super(codec);
        this.worldGen = worldGen;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return generateTree(context.level(), context.random(), context.origin(), this.worldGen);
    }

    public boolean generateTree(WorldGenLevel level, RandomSource random, BlockPos pos, boolean worldGen) {
        int height = random.nextInt(RANDOM_HEIGHT) + MIN_HEIGHT;
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        // original: y >= 1 && y + height + 1 <= 256 ; modern 1.20.1 uses real world bounds (minY=-64, maxHeight=320)
        // original `y >= 1` because 1.12.2 minY==0; faithful intent = "y-1 must be inside world and sustainable"
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        if (y <= minY || y + height + 1 > maxY) return false;

        BlockPos soilPos = new BlockPos(x, y - 1, z);
        BlockState soil = level.getBlockState(soilPos);
        // original: block.canSustainPlant(state, world, (x,y-1,z), UP, (IPlantable) Blocks.SAPLING)
        if (!soil.canSustainPlant(level, soilPos, Direction.UP, (IPlantable) Blocks.OAK_SAPLING)) return false;
        // original also calls block.onPlantGrow(...) which converts grass/mycelium to dirt;
        // 1.20.1 has no onPlantGrow hook, replicate it manually (see vanilla TreeConfiguration.dirtProvider too)
        if (soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.MYCELIUM)) {
            level.setBlock(soilPos, Blocks.DIRT.defaultBlockState(), worldGen ? 2 : 3);
        }
        // original also required y < 256 - height - 1 ; use actual max build height
        if (y >= maxY - height - 1) return false;

        if (!hasSpaceForTree(level, x, y, z, height)) return false;

        // block flags follow worldGen of THIS call (original doBlockNotify/worldgen are tied together)
        int flags = worldGen ? 2 : 3;

        BlockState logY = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);   // meta 1
        BlockState logX = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);   // meta 0
        BlockState logZ = ModBlocks.SILVERWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);   // meta 2
        BlockState knotY = ModBlocks.SILVERWOOD_LOG_KNOT.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leafState = ModBlocks.SILVERWOOD_LEAVES.get().defaultBlockState(); // persistent=false

        // NOTE: sapling removal/restoration is done by vanilla SaplingBlock + AbstractTreeGrower,
        // matching original func_180501_a(pos, AIR, 4) + restore func_180501_a(pos, state, 4).

        generateLeafCanopy(level, random, x, y, z, height, leafState, flags);
        generateTrunk(level, random, x, y, z, height, logY, logX, logZ, knotY, flags);

        // original: only if this.worldgen (doBlockNotify == false)
        if (worldGen) generateShimmerleaf(level, random, pos);
        return true;
    }

    private boolean hasSpaceForTree(WorldGenLevel level, int x, int y, int z, int height) {
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();

        for (int i1 = y; i1 <= y + 1 + height; ++i1) {
            if (i1 < minY || i1 >= maxY) return false;

            int spread = 1;
            if (i1 == y) spread = 0;
            if (i1 >= y + 1 + height - 2) spread = 3;

            for (int j1 = x - spread; j1 <= x + spread; ++j1) {
                for (int k1 = z - spread; k1 <= z + spread; ++k1) {
                    BlockState state = level.getBlockState(new BlockPos(j1, i1, k1));
                    if (state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced()) continue; // original isAir/isLeaves/isReplaceable
                    if (i1 > y) return false;
                }
            }
        }
        return true;
    }

    private void generateLeafCanopy(WorldGenLevel level, RandomSource random,
                                    int x, int y, int z, int height, BlockState leafState, int flags) {
        int leafStart = y + height - 5;
        int leafEnd = y + height + 3 + random.nextInt(3);       // inclusive; called ONCE
        int centerMin = y + height - 3;
        int centerMax = y + height;

        for (int ly = leafStart; ly <= leafEnd; ly++) {
            int centerY = Mth.clamp(ly, centerMin, centerMax);   // MathHelper.clamp(k2, y+height-3, y+height)
            double dy = ly - centerY;
            double dySq = dy * dy;

            for (int lx = x - 5; lx <= x + 5; lx++) {
                double dx = lx - x;
                double dxSq = dx * dx;

                for (int lz = z - 5; lz <= z + 5; lz++) {
                    double dz = lz - z;
                    double dist = dxSq + dySq + dz * dz;

                    // original: dist < (10 + random.nextInt(8)) ; nextInt(8) ALWAYS consumed ; then canBeReplacedByLeaves
                    if (dist >= 10 + random.nextInt(8)) continue;

                    BlockPos leafPos = new BlockPos(lx, ly, lz);
                    BlockState state = level.getBlockState(leafPos);
                    // canBeReplacedByLeaves == isAir || isLeaves || isReplaceable
                    if (state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced()) {
                        setBlockReplaceable(level, leafPos, leafState, flags); // func_175903_a rechecks
                    }
                }
            }
        }
    }

    private void generateTrunk(WorldGenLevel level, RandomSource random,
                               int x, int y, int z, int height,
                               BlockState logY, BlockState logX, BlockState logZ, BlockState knotY, int flags) {
        // 10% chance: replace exactly one vertical trunk block with a knot.
        int knotIndex = (random.nextInt(10) == 0) ? (1 + random.nextInt(Math.max(1, height - 1))) : -1;

        // trunk: "plus" cross-section of 5 per layer, center check only; replaceable re-checked in func_175903_a
        for (int ty = 0; ty < height; ty++) {
            BlockPos center = new BlockPos(x, y + ty, z);
            if (!isReplaceableForTree(level, center)) continue;   // original checks CENTER only

            setBlockReplaceable(level, center, (ty == knotIndex ? knotY : logY), flags);
            setBlockReplaceable(level, center.offset(-1, 0, 0), logY, flags);   // (x-1,z)
            setBlockReplaceable(level, center.offset(1, 0, 0), logY, flags);    // (x+1,z)
            setBlockReplaceable(level, center.offset(0, 0, -1), logY, flags);   // (x,z-1)
            setBlockReplaceable(level, center.offset(0, 0, 1), logY, flags);    // (x,z+1)
        }

        // cap on top
        setBlockReplaceable(level, new BlockPos(x, y + height, z), logY, flags);

        // ---- base flare at y and y-1 ----
        // 4 corners at y
        setBlockReplaceable(level, new BlockPos(x - 1, y, z - 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, y, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x - 1, y, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, y, z - 1), logY, flags);
        // 4 corners at y+1, each with probability 2/3 (random.nextInt(3) != 0), original order
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x - 1, y + 1, z - 1), logY, flags);
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x + 1, y + 1, z + 1), logY, flags);
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x - 1, y + 1, z + 1), logY, flags);
        if (random.nextInt(3) != 0) setBlockReplaceable(level, new BlockPos(x + 1, y + 1, z - 1), logY, flags);
        // +-2 horizontal roots at y: meta 0 (X) / meta 2 (Z)
        setBlockReplaceable(level, new BlockPos(x - 2, y, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x + 2, y, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x, y, z - 2), logZ, flags);
        setBlockReplaceable(level, new BlockPos(x, y, z + 2), logZ, flags);
        // +-2 horizontal roots at y-1 (no-op on solid ground; func_175903_a requires air/leaves/replaceable)
        setBlockReplaceable(level, new BlockPos(x - 2, y - 1, z), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 2, y - 1, z), logY, flags);
        setBlockReplaceable(level, new BlockPos(x, y - 1, z - 2), logY, flags);
        setBlockReplaceable(level, new BlockPos(x, y - 1, z + 2), logY, flags);

        // ---- crown flare at y + height - 4 ----
        int flareY = y + height - 4;
        // 4 corners at flareY
        setBlockReplaceable(level, new BlockPos(x - 1, flareY, z - 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, flareY, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x - 1, flareY, z + 1), logY, flags);
        setBlockReplaceable(level, new BlockPos(x + 1, flareY, z - 1), logY, flags);
        // 4 corners at flareY-1, each with probability 1/3 (random.nextInt(3) == 0), original order
        int lowerFlareY = flareY - 1; // y + height - 5
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x - 1, lowerFlareY, z - 1), logY, flags);
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x + 1, lowerFlareY, z + 1), logY, flags);
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x - 1, lowerFlareY, z + 1), logY, flags);
        if (random.nextInt(3) == 0) setBlockReplaceable(level, new BlockPos(x + 1, lowerFlareY, z - 1), logY, flags);
        // +-2 horizontal at flareY: meta 0 (X) / meta 2 (Z)
        setBlockReplaceable(level, new BlockPos(x - 2, flareY, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x + 2, flareY, z), logX, flags);
        setBlockReplaceable(level, new BlockPos(x, flareY, z - 2), logZ, flags);
        setBlockReplaceable(level, new BlockPos(x, flareY, z + 2), logZ, flags);
    }

    private void generateShimmerleaf(WorldGenLevel level, RandomSource random, BlockPos treePos) {
        BlockState shimmerState = ModBlocks.SHIMMERLEAF.get().defaultBlockState();
        int tx = treePos.getX(), ty = treePos.getY(), tz = treePos.getZ();

        for (int i = 0; i < 18; i++) {                                  // 18 attempts
            int fx = tx + random.nextInt(8) - random.nextInt(8);
            int fy = ty + random.nextInt(4) - random.nextInt(4);
            int fz = tz + random.nextInt(8) - random.nextInt(8);

            BlockPos pos = new BlockPos(fx, fy, fz);
            if (!level.getBlockState(pos).isAir()) continue;

            BlockPos below = pos.below();
            BlockState ground = level.getBlockState(below);
            // original: Blocks.GRASS || Blocks.SAND
            if (ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.SAND)) {
                level.setBlock(pos, shimmerState, 3);
            }
        }
    }

    /** Original func_175903_a: place only if air || isLeaves || isReplaceable, then super (flag). */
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
