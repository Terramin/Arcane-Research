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
 * Silverwood tree generator ported from legacy code.
 *
 * <p>Generation behavior is preserved, with 1.20.1 integration differences:
 * vanilla sapling growth handles sapling removal/restoration, so this feature uses {@link #worldGen}
 * to distinguish natural generation from sapling growth.</p>
 * <ul>
 *   <li>{@code worldGen=true}: natural worldgen (block flag 2, with shimmerleaf)</li>
 *   <li>{@code worldGen=false}: sapling-grown tree (block flag 3, no shimmerleaf)</li>
 * </ul>
 */
public class SilverwoodTreeFeature extends Feature<NoneFeatureConfiguration> {

    // Legacy sapling generation uses height in [7, 10].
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

        // Use actual 1.20.1 world bounds.
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        if (y <= minY || y + height + 1 > maxY) return false;

        BlockPos soilPos = new BlockPos(x, y - 1, z);
        BlockState soil = level.getBlockState(soilPos);
        // Soil must be able to sustain the sapling.
        if (!soil.canSustainPlant(level, soilPos, Direction.UP, (IPlantable) Blocks.OAK_SAPLING)) return false;
        // Mirror legacy soil conversion for grass/mycelium.
        if (soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.MYCELIUM)) {
            level.setBlock(soilPos, Blocks.DIRT.defaultBlockState(), worldGen ? 2 : 3);
        }
        // Ensure there is room for the full tree height.
        if (y >= maxY - height - 1) return false;

        if (!hasSpaceForTree(level, x, y, z, height)) return false;

        // Block flags follow generation mode.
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

        // Sapling removal/restoration is handled by vanilla sapling growth.

        generateLeafCanopy(level, random, x, y, z, height, leafState, flags);
        generateTrunk(level, random, x, y, z, height, logY, logX, logZ, knotY, flags);
        updateLeafDistances(level, x, y, z, height);

        // Generate shimmerleaf only for natural worldgen.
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

                    // Legacy canopy shape check; random is always consumed to preserve generation parity.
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
            if (!isReplaceableForTree(level, center)) continue;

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
        // 4 corners at y+1, each with probability 2/3.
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
        // 4 corners at flareY-1, each with probability 1/3.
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

            if (ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.SAND)) {
                level.setBlock(pos, shimmerState, 3);
            }
        }
    }

    /** Places a block only when the target position is replaceable for tree generation. */
    private static void setBlockReplaceable(LevelAccessor level, BlockPos pos, BlockState state, int flags) {
        if (isReplaceableForTree(level, pos)) {
            level.setBlock(pos, state, flags);
        }
    }

    private static boolean isReplaceableForTree(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced();
    }

    /**
     * Recomputes leaf distance after logs are placed so generated leaves do not decay.
     */
    private static void updateLeafDistances(WorldGenLevel level, int x, int y, int z, int height) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int ly = y + height - 5; ly <= y + height + 6; ly++) {
            for (int lx = x - 6; lx <= x + 6; lx++) {
                for (int lz = z - 6; lz <= z + 6; lz++) {
                    cursor.set(lx, ly, lz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.hasProperty(net.minecraft.world.level.block.LeavesBlock.DISTANCE)) {
                        BlockState updated = updateLeafDistance(state, level, cursor);
                        if (updated != state) {
                            level.setBlock(cursor, updated, 2);
                        }
                    }
                }
            }
        }
    }
    private static net.minecraft.world.level.block.state.BlockState updateLeafDistance(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos) {
        int i = 7;
        net.minecraft.core.BlockPos.MutableBlockPos mutable = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            mutable.setWithOffset(pos, dir);
            i = Math.min(i, getDistanceAt(level.getBlockState(mutable)) + 1);
            if (i == 1) {
                break;
            }
        }
        return state.setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, Integer.valueOf(i));
    }

    private static int getDistanceAt(net.minecraft.world.level.block.state.BlockState state) {
        if (state.is(net.minecraft.tags.BlockTags.LOGS)) {
            return 0;
        }
        return state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock ? state.getValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE) : 7;
    }
}
