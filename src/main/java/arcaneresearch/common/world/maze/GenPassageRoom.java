package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
import arcaneresearch.common.world.structures.StructureHelper;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEntities;

/**
 * Port of the original Thaumcraft 1.8.9
 * {@code thaumcraft.common.lib.world.dim.GenPassageRoom}.
 *
 * <p>Uses the standard maze passage shell and then adds a random centerpiece: a taint
 * column, mini-boss guardians, an eldritch obelisk, a liquid pool or a lesser Crimson Cult
 * portal that summons cultists (including knights).</p>
 */
public final class GenPassageRoom {
    private GenPassageRoom() {
    }

    public static void generateRoom(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        GenPassage.generateDefaultPassage(world, random, cx, cz, y, cell);

        int feature = random.nextInt(8);
        switch (feature) {
            case 0 -> taintColumn(world, random, x, y, z);
            case 1 -> generateMiniBossGuardians(world, random, x, y, z);
            case 2 -> GenCommon.genObelisk(world, x + 8, y + 3, z + 8);
            case 3, 4, 5 -> liquidPool(world, random, x, y, z);
            case 6 -> generateMiniBossPortal(world, random, x, y, z);
            default -> {
            }
        }
    }

    private static void taintColumn(LevelAccessor world, RandomSource random, int x, int y, int z) {
        // Original placed taint dust fluid (level 3). This port has no taint dust fluid,
        // so use the taint fibre block already used for taint maze rooms.
        BlockState taint = ModBlocks.TAINT_FIBRE.get().defaultBlockState();
        for (int qq = 0; qq < 16; qq++) {
            int py = y + 3 + Math.min(qq / 2, 4);
            world.setBlock(new BlockPos(
                    x + 8 + Mth.nextInt(random, -3, 3),
                    py,
                    z + 8 + Mth.nextInt(random, -3, 3)), taint, 3);
        }
    }

    private static void generateMiniBossGuardians(LevelAccessor world, RandomSource random,
                                                  int x, int y, int z) {
        ServerLevel level = entityLevel(world);
        if (level == null) {
            return;
        }
        int zz = 1 + (level.getDifficulty() == Difficulty.HARD ? 2
                : (level.getDifficulty() == Difficulty.NORMAL ? 1 : 0));
        if (random.nextFloat() < (float) zz / 10.0F) {
            GenCommon.genObelisk(world, x + 8, y + 3, z + 8);
        }
        world.setBlock(new BlockPos(x + 8, y + 2, z + 8),
                StructureHelper.state("arcaneresearch:loot_urn_rare"), 3);
        for (int qq = 0; qq < zz; qq++) {
            EntityEldritchGuardian eg = new EntityEldritchGuardian(level);
            double i1 = x + 8.5D + (Mth.nextInt(random, 1, 3) * Mth.nextInt(random, -1, 1));
            double j1 = y + 3;
            double k1 = z + 8.5D + (Mth.nextInt(random, 1, 3) * Mth.nextInt(random, -1, 1));
            eg.moveTo(i1, j1, k1, 0.0F, 0.0F);
            eg.finalizeSpawn(spawnAccessor(world, level), world.getCurrentDifficultyAt(
                    new BlockPos((int) i1, (int) j1, (int) k1)), MobSpawnType.STRUCTURE, null, null);
            eg.restrictTo(new BlockPos(x + 8, y + 2, z + 8), 16);
            if (qq == 0) {
                arcaneresearch.common.lib.utils.EntityUtils.makeChampion(eg, true);
            }
            world.addFreshEntity(eg);
        }
    }

    private static void liquidPool(LevelAccessor world, RandomSource random, int x, int y, int z) {
        int q = random.nextInt(4);
        BlockState liquid = switch (q) {
            case 0 -> Blocks.LAVA.defaultBlockState();
            case 1 -> ModBlocks.LIQUID_DEATH.get().defaultBlockState();
            case 2 -> ModBlocks.PURIFYING_FLUID.get().defaultBlockState();
            default -> Blocks.WATER.defaultBlockState();
        };
        for (int i = -1; i <= 1; i++) {
            for (int ww = -1; ww <= 1; ww++) {
                BlockPos pos = new BlockPos(x + 8 + i, y + 2, z + 8 + ww);
                GenCommon.removeDecoration(pos);
                world.setBlock(pos, liquid, 3);
            }
        }
    }

    private static void generateMiniBossPortal(LevelAccessor world, RandomSource random,
                                               int x, int y, int z) {
        ServerLevel level = entityLevel(world);
        if (level == null) {
            return;
        }
        EntityCultistPortalLesser portal = new EntityCultistPortalLesser(
                ModEntities.CULTIST_PORTAL_LESSER.get(), level);
        portal.setPos(x + 8.5D, y + 3, z + 8.5D);
        portal.finalizeSpawn(spawnAccessor(world, level), world.getCurrentDifficultyAt(new BlockPos(x + 8, y + 3, z + 8)),
                MobSpawnType.STRUCTURE, null, null);
        world.addFreshEntity(portal);
    }

    /** Use the generating region as the spawn accessor when running inside world generation. */
    private static net.minecraft.world.level.ServerLevelAccessor spawnAccessor(LevelAccessor world, ServerLevel level) {
        return world instanceof WorldGenLevel genLevel ? genLevel : level;
    }

    private static ServerLevel entityLevel(LevelAccessor world) {
        if (world instanceof ServerLevel serverLevel) {
            return serverLevel;
        }
        if (world instanceof WorldGenLevel genLevel) {
            return genLevel.getLevel();
        }
        return null;
    }
}
