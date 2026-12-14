package arcaneresearch.ingametest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlocks;

/** In-game simulation test: silverwood sapling must grow like original Thaumcraft 1.12.2. */
@GameTestHolder(Arcaneresearch.MODID)
public final class SilverwoodSaplingSimulationTest {

    private static final Logger LOGGER = LogManager.getLogger("SilverwoodSaplingSimTest");

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private SilverwoodSaplingSimulationTest() {
    }

    /** Diagnostic: print everything about the prepared sapling, then try one direct advanceTree call. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void silverwoodSaplingGrowsWithBonemeal(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        level.setBlock(pos, saplingState, 3);

        BlockState actual = level.getBlockState(pos);
        BlockState soilState = level.getBlockState(soil);
        boolean canSustain = soilState.canSustainPlant(level, soil, net.minecraft.core.Direction.UP,
                (IPlantable) ModBlocks.SILVERWOOD_SAPLING.get());
        boolean canSustainOak = soilState.canSustainPlant(level, soil, net.minecraft.core.Direction.UP,
                (IPlantable) Blocks.OAK_SAPLING);

        LOGGER.info("[SILVERWOOD-SIM] pos={} actual={} soil={} canSustain(self)={} canSustain(oak)={} isBush={} stageProp={}",
                pos, actual, soilState, canSustain, canSustainOak,
                actual.getBlock() instanceof SaplingBlock,
                actual.hasProperty(SaplingBlock.STAGE));

        // ---- Path 1: real bonemeal path (BoneMealItem -> isValidBonemealTarget + isBonemealSuccess + performBonemeal) ----
        Player player = helper.makeMockPlayer();
        ItemStack bonemeal = new ItemStack(Items.BONE_MEAL, 64);

        boolean grown = false;
        for (int attempt = 0; attempt < 8 && !grown; attempt++) {
            boolean applied = net.minecraft.world.item.BoneMealItem.applyBonemeal(bonemeal, level, pos, player);
            BlockState after = level.getBlockState(pos);
            boolean hasLog = hasSilverwoodLog(level, pos, 8);
            LOGGER.info("[SILVERWOOD-SIM] bonemeal attempt={} applied={} stateNow={} hasSilverwoodLog={} saplingGone={}",
                    attempt, applied, after, hasLog, !(after.getBlock() instanceof SaplingBlock));
            // (sapling placement removal/restoration is handled by vanilla SaplingBlock + AbstractTreeGrower)
            if (hasLog) grown = true;
            // reset sapling for next attempt if it didn't grow
            if (!grown) {
                if (!(level.getBlockState(pos).getBlock() instanceof SaplingBlock)) {
                    level.setBlock(pos, saplingState, 3);
                }
                level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
            }
        }

        if (!grown) {
            helper.fail("Silverwood sapling did NOT grow with bonemeal. state=" + level.getBlockState(pos)
                    + " canSustain(oak)=" + canSustainOak + " canSustain(self)=" + canSustain);
            return;
        }
        helper.succeed();
    }

    /** Direct advanceTree call, bypassing bonemeal RNG, to isolate the feature itself. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void silverwoodFeatureGeneratesTree(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        level.setBlock(pos, saplingState, 3);

        SaplingBlock sapling = (SaplingBlock) ModBlocks.SILVERWOOD_SAPLING.get();
        // vanilla advanceTree expects STAGE=1 for tree generation
        BlockState stage1 = saplingState.setValue(SaplingBlock.STAGE, 1);
        level.setBlock(pos, stage1, 3);

        sapling.advanceTree(level, pos, stage1, level.getRandom());

        boolean hasLog = hasSilverwoodLog(level, pos, 10);
        boolean hasLeaves = hasSilverwoodLeaves(level, pos, 10);
        BlockState after = level.getBlockState(pos);
        LOGGER.info("[SILVERWOOD-SIM] direct advanceTree hasLog={} hasLeaves={} stateNow={}", hasLog, hasLeaves, after);

        if (!hasLog || !hasLeaves) {
            helper.fail("Feature did not generate silverwood tree. hasLog=" + hasLog + " hasLeaves=" + hasLeaves
                    + " stateNow=" + after);
            return;
        }
        helper.succeed();
    }

    /** Natural random-tick growth (light + randomTick), like original func_180650_b. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 20000)
    @PrefixGameTestTemplate(false)
    public static void silverwoodSaplingGrowsOnRandomTick(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        level.setBlock(pos, saplingState, 3);

        // plenty of light
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);

        helper.runAfterDelay(15000, () -> {
            boolean hasLog = hasSilverwoodLog(level, pos, 10);
            boolean hasLeaves = hasSilverwoodLeaves(level, pos, 10);
            LOGGER.info("[SILVERWOOD-SIM] randomTick hasLog={} hasLeaves={} stateNow={}", hasLog, hasLeaves,
                    level.getBlockState(pos));
            if (!hasLog && !hasLeaves) {
                helper.fail("Silverwood sapling did NOT grow on random ticks. state=" + level.getBlockState(pos));
                return;
            }
            helper.succeed();
        });
    }

    /** Leaves must NOT decay over time once the silverwood tree has generated (original canSustainLeaves). */
    @GameTest(template = "default_3x3x3", timeoutTicks = 20000)
    @PrefixGameTestTemplate(false)
    public static void silverwoodLeavesPersist(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        SaplingBlock sapling = (SaplingBlock) ModBlocks.SILVERWOOD_SAPLING.get();
        BlockState stage1 = saplingState.setValue(SaplingBlock.STAGE, 1);
        level.setBlock(pos, stage1, 3);
        sapling.advanceTree(level, pos, stage1, level.getRandom());

        int leavesBefore = countSilverwoodLeaves(level, pos, 10);
        int decayingBefore = countDecayingSilverwoodLeaves(level, pos, 10);
        LOGGER.info("[SILVERWOOD-SIM] leaves persistence: before={} decaying={}", leavesBefore, decayingBefore);
        if (leavesBefore == 0) {
            helper.fail("no silverwood leaves generated");
            return;
        }
        if (decayingBefore > 0) {
            helper.fail("silverwood leaves generated at decay distance 7: " + decayingBefore);
            return;
        }

        helper.runAfterDelay(15000, () -> {
            int leavesAfter = countSilverwoodLeaves(level, pos, 10);
            LOGGER.info("[SILVERWOOD-SIM] leaves persistence: before={} after={}", leavesBefore, leavesAfter);
            if (leavesAfter < leavesBefore) {
                helper.fail("silverwood leaves decayed. before=" + leavesBefore + " after=" + leavesAfter);
                return;
            }
            helper.succeed();
        });
    }

    /** Shimmerleaf is generated ONLY for worldgen silverwood (original worldgen=true), not sapling-grown. */
    @GameTest(template = "default_3x3x3", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void silverwoodWorldgenSpawnsShimmerleaf(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        // grass field around the tree, like a meadow; original shimmerleaf needs Blocks.GRASS or Blocks.SAND below
        for (BlockPos g : BlockPos.betweenClosed(soil.offset(-8, 0, -8), soil.offset(8, 0, 8))) {
            level.setBlock(g, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        arcaneresearch.common.world.features.SilverwoodTreeFeature feature =
                arcaneresearch.init.ModFeatures.SILVERWOOD_TREE.get();
        boolean ok = feature.generateTree(level, level.getRandom(), pos, true); // worldGen=true

        boolean shimmer = false;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-8, -4, -8), pos.offset(8, 8, 8))) {
            if (level.getBlockState(p).getBlock() == ModBlocks.SHIMMERLEAF.get()) { shimmer = true; break; }
        }
        LOGGER.info("[SILVERWOOD-SIM] worldgen shimmerleaf ok={} shimmer={}", ok, shimmer);
        if (!ok || !shimmer) {
            helper.fail("worldgen silverwood did not spawn shimmerleaf. ok=" + ok + " shimmer=" + shimmer);
            return;
        }
        helper.succeed();
    }

    private static int countSilverwoodLeaves(ServerLevel level, BlockPos center, int radius) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, radius, radius))) {
            if (level.getBlockState(p).getBlock() == ModBlocks.SILVERWOOD_LEAVES.get()) n++;
        }
        return n;
    }

    private static int countDecayingSilverwoodLeaves(ServerLevel level, BlockPos center, int radius) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(p);
            if (state.getBlock() == ModBlocks.SILVERWOOD_LEAVES.get()
                    && state.getValue(LeavesBlock.DISTANCE) == 7) {
                n++;
            }
        }
        return n;
    }

    private static boolean hasSilverwoodLog(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, radius, radius))) {
            if (level.getBlockState(p).getBlock() == ModBlocks.SILVERWOOD_LOG.get()) return true;
        }
        return false;
    }

    private static boolean hasSilverwoodLeaves(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, radius, radius))) {
            if (level.getBlockState(p).getBlock() == ModBlocks.SILVERWOOD_LEAVES.get()) return true;
        }
        return false;
    }
}
