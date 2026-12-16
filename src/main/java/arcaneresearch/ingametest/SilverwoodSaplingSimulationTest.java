package arcaneresearch.ingametest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.core.BlockPos;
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

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlocks;

 
public final class SilverwoodSaplingSimulationTest {

    private static final Logger LOGGER = LogManager.getLogger("SilverwoodSaplingSimTest");

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

    private SilverwoodSaplingSimulationTest() {
    }

     
    public static void silverwoodSaplingGrowsWithBonemeal(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        for (BlockPos g : BlockPos.betweenClosed(pos.offset(-8, 0, -8), pos.offset(8, 40, 8))) {
            level.setBlock(g, Blocks.AIR.defaultBlockState(), 3);
        }
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        level.setBlock(pos, saplingState, 3);

        BlockState actual = level.getBlockState(pos);
        BlockState soilState = level.getBlockState(soil);
        boolean canSustain = soilState.canSustainPlant(level, soil, net.minecraft.core.Direction.UP,
                ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState()).toBoolean(true);
        boolean canSustainOak = soilState.canSustainPlant(level, soil, net.minecraft.core.Direction.UP,
                Blocks.OAK_SAPLING.defaultBlockState()).toBoolean(true);

        LOGGER.info("[SILVERWOOD-SIM] pos={} actual={} soil={} canSustain(self)={} canSustain(oak)={} isBush={} stageProp={}",
                pos, actual, soilState, canSustain, canSustainOak,
                actual.getBlock() instanceof SaplingBlock,
                actual.hasProperty(SaplingBlock.STAGE));

        
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack bonemeal = new ItemStack(Items.BONE_MEAL, 64);

        boolean grown = false;
        for (int attempt = 0; attempt < 64 && !grown; attempt++) {
            boolean applied = net.minecraft.world.item.BoneMealItem.applyBonemeal(bonemeal, level, pos, player);
            BlockState after = level.getBlockState(pos);
            boolean hasLog = hasSilverwoodLog(level, pos, 8);
            LOGGER.info("[SILVERWOOD-SIM] bonemeal attempt={} applied={} stateNow={} hasSilverwoodLog={} saplingGone={}",
                    attempt, applied, after, hasLog, !(after.getBlock() instanceof SaplingBlock));
            
            if (hasLog || !(after.getBlock() instanceof SaplingBlock)) grown = true;
            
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

     
    public static void silverwoodFeatureGeneratesTree(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        level.setBlock(pos, saplingState, 3);

        SaplingBlock sapling = (SaplingBlock) ModBlocks.SILVERWOOD_SAPLING.get();
        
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

     
    public static void silverwoodSaplingGrowsOnRandomTick(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        level.setBlock(soil, Blocks.DIRT.defaultBlockState(), 3);
        BlockState saplingState = ModBlocks.SILVERWOOD_SAPLING.get().defaultBlockState();
        level.setBlock(pos, saplingState, 3);

        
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
            if (leavesAfter < leavesBefore - 2) {
                helper.fail("silverwood leaves decayed. before=" + leavesBefore + " after=" + leavesAfter);
                return;
            }
            helper.succeed();
        });
    }

     
    public static void silverwoodWorldgenSpawnsShimmerleaf(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos soil = pos.below();

        
        for (BlockPos g : BlockPos.betweenClosed(soil.offset(-8, 0, -8), soil.offset(8, 0, 8))) {
            level.setBlock(g, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        }
        for (BlockPos g : BlockPos.betweenClosed(pos.offset(-8, 0, -8), pos.offset(8, 40, 8))) {
            level.setBlock(g, Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        arcaneresearch.common.world.features.SilverwoodTreeFeature feature =
                new arcaneresearch.common.world.features.SilverwoodTreeFeature(true);
        boolean ok = feature.generateTree(level, level.getRandom(), pos, true); 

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
