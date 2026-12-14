package arcaneresearch.common.world.features;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import arcaneresearch.init.ModBlocks;

public class WarpwoodTreeFeature extends Feature<NoneFeatureConfiguration> {
    public WarpwoodTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        int height = random.nextInt(5) + 7;
        if (origin.getY() < level.getMinBuildHeight() + 1 || origin.getY() + height + 1 > level.getMaxBuildHeight()) {
            return false;
        }

        // Space check, matching legacy warpwood tree spacing rules.
        for (int y = origin.getY(); y <= origin.getY() + 1 + height; y++) {
            int spread = 1;
            if (y == origin.getY()) spread = 0;
            if (y >= origin.getY() + 1 + height - 2) spread = 3;
            for (int x = origin.getX() - spread; x <= origin.getX() + spread; x++) {
                for (int z = origin.getZ() - spread; z <= origin.getZ() + spread; z++) {
                    if (y >= level.getMinBuildHeight() && y < level.getMaxBuildHeight()) {
                        if (!canReplace(level, new BlockPos(x, y, z)) && y > origin.getY()) {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        }

        BlockState ground = level.getBlockState(origin.below());
        if (!canSustain(level, origin.below(), ground)) {
            return false;
        }
        if (origin.getY() >= level.getMaxBuildHeight() - height - 1) {
            return false;
        }

        BlockState trunk = ModBlocks.WARPWOOD_LOG.get().defaultBlockState();
        BlockState knot = ModBlocks.WARPWOOD_LOG_KNOT.get().defaultBlockState();
        BlockState leaves = ModBlocks.WARPWOOD_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, false);

        int start = origin.getY() + height - 5;
        int end = origin.getY() + height + 3 + random.nextInt(3);
        int ctyMin = origin.getY() + height - 3;
        int ctyMax = origin.getY() + height;

        // Canopy.
        for (int k = start; k <= end; k++) {
            int cty = clamp(k, ctyMin, ctyMax);
            for (int xx = origin.getX() - 5; xx <= origin.getX() + 5; xx++) {
                for (int zz = origin.getZ() - 5; zz <= origin.getZ() + 5; zz++) {
                    double dx = xx - origin.getX();
                    double dy = k - cty;
                    double dz = zz - origin.getZ();
                    double dist = dx * dx + dy * dy + dz * dz;
                    if (dist < 10 + random.nextInt(8)) {
                        BlockPos pos = new BlockPos(xx, k, zz);
                        if (canBeReplacedByLeaves(level, pos)) {
                            placeBlock(level, pos, leaves);
                        }
                    }
                }
            }
        }

        // 10% chance: replace exactly one vertical trunk block with a knot.
        int knotIndex = (random.nextInt(10) == 0) ? (1 + random.nextInt(Math.max(1, height - 1))) : -1;

        // Trunk.
        int k;
        for (k = 0; k < height; k++) {
            BlockPos pos = origin.above(k);
            if (canReplace(level, pos)) {
                if (k == knotIndex) {
                    placeBlock(level, pos, knot);
                } else {
                    placeBlock(level, pos, trunk);
                }
                placeBlock(level, pos.offset(-1, 0, 0), trunk);
                placeBlock(level, pos.offset(1, 0, 0), trunk);
                placeBlock(level, pos.offset(0, 0, -1), trunk);
                placeBlock(level, pos.offset(0, 0, 1), trunk);
            }
        }

        BlockPos top = origin.above(k);
        placeBlock(level, top, trunk);
        placeBlock(level, origin.offset(-1, 0, -1), trunk);
        placeBlock(level, origin.offset(1, 0, 1), trunk);
        placeBlock(level, origin.offset(-1, 0, 1), trunk);
        placeBlock(level, origin.offset(1, 0, -1), trunk);

        if (random.nextInt(3) != 0) placeBlock(level, origin.offset(-1, 1, -1), trunk);
        if (random.nextInt(3) != 0) placeBlock(level, origin.offset(1, 1, 1), trunk);
        if (random.nextInt(3) != 0) placeBlock(level, origin.offset(-1, 1, 1), trunk);
        if (random.nextInt(3) != 0) placeBlock(level, origin.offset(1, 1, -1), trunk);

        // Side roots at the base.
        placeBlock(level, origin.offset(-2, 0, 0), trunk);
        placeBlock(level, origin.offset(2, 0, 0), trunk);
        placeBlock(level, origin.offset(0, 0, -2), trunk);
        placeBlock(level, origin.offset(0, 0, 2), trunk);
        placeBlock(level, origin.offset(-2, -1, 0), trunk);
        placeBlock(level, origin.offset(2, -1, 0), trunk);
        placeBlock(level, origin.offset(0, -1, -2), trunk);
        placeBlock(level, origin.offset(0, -1, 2), trunk);

        // Upper spread at height - 4.
        int upperY = origin.getY() + height - 4;
        placeBlock(level, origin.offset(-1, 0, -1).atY(upperY), trunk);
        placeBlock(level, origin.offset(1, 0, 1).atY(upperY), trunk);
        placeBlock(level, origin.offset(-1, 0, 1).atY(upperY), trunk);
        placeBlock(level, origin.offset(1, 0, -1).atY(upperY), trunk);

        if (random.nextInt(3) == 0) placeBlock(level, origin.offset(-1, 0, -1).atY(upperY - 1), trunk);
        if (random.nextInt(3) == 0) placeBlock(level, origin.offset(1, 0, 1).atY(upperY - 1), trunk);
        if (random.nextInt(3) == 0) placeBlock(level, origin.offset(-1, 0, 1).atY(upperY - 1), trunk);
        if (random.nextInt(3) == 0) placeBlock(level, origin.offset(1, 0, -1).atY(upperY - 1), trunk);

        placeBlock(level, origin.offset(-2, 0, 0).atY(upperY), trunk);
        placeBlock(level, origin.offset(2, 0, 0).atY(upperY), trunk);
        placeBlock(level, origin.offset(0, 0, -2).atY(upperY), trunk);
        placeBlock(level, origin.offset(0, 0, 2).atY(upperY), trunk);

        // Nightshade bushes at the base, matching legacy tree behavior.
        BlockState nightshade = ModBlocks.NIGHTSHADE_BUSH.get().defaultBlockState();
        for (int xx = origin.getX() - 2; xx <= origin.getX() + 2; xx++) {
            for (int zz = origin.getZ() - 2; zz <= origin.getZ() + 2; zz++) {
                BlockPos pos = new BlockPos(xx, origin.getY(), zz);
                if (level.isEmptyBlock(pos) && nightshade.canSurvive(level, pos) && random.nextInt(3) == 0) {
                    placeBlock(level, pos, nightshade);
                }
            }
        }

        LeafDistanceHelper.update(level, origin.getX() - 6, origin.getY(), origin.getZ() - 6,
                origin.getX() + 6, origin.getY() + height + 6, origin.getZ() + 6);
        return true;
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced();
    }

    private static boolean canBeReplacedByLeaves(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced();
    }

    private static boolean canSustain(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM)) {
            return true;
        }
        return state.canSustainPlant(level, pos, Direction.UP, (net.minecraftforge.common.IPlantable) ModBlocks.WARPWOOD_SAPLING.get());
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void placeBlock(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!canReplace(level, pos)) return;
        level.setBlock(pos, state, 3);
    }

}
