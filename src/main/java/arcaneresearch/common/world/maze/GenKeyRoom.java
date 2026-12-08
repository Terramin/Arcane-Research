package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.RandomSource;
import arcaneresearch.common.entities.EntitySpecialItem;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.items.resources.ItemWispEssence;
import arcaneresearch.common.world.structures.StructureHelper;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModItems;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenKeyRoom}.
 */
public final class GenKeyRoom {
    private GenKeyRoom() {
    }

    public static void generateRoom(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        for (int a = 1; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 1 || a == 15 || b == 1 || b == 15) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 2 || a == 14 || b == 2 || b == 14) && (a != 2 || b <= 3 || b >= 12 || !cell.west
                            || c >= 10) && (a != 14 || b <= 3 || b >= 12 || !cell.east || c >= 10) && (b != 2 || a <= 3
                            || a >= 12 || !cell.north || c >= 10) && (b != 14 || a <= 3 || a >= 12 || !cell.south || c >= 10)) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 8, cell);
                    }
                }
            }
        }
        for (int a = 3; a <= 13; a++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        if ((c > 3 && c < 9 && (a == 8 || b == 8)) || (c > 4 && c < 8 && (a == 7 || b == 7 || a == 9 || b == 9))) {
                            if ((a != 8 && b != 8) || c != 6) {
                                GenCommon.placeBlock(world, random, x + a, y + c, z + b, 19, cell);
                            }
                        } else {
                            GenCommon.placeBlock(world, random, x + a, y + c, z + b, 18, cell);
                        }
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 2, cell);
                GenCommon.placeBlock(world, random, x + a, y + 13, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 12, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 2, cell);
                if (a > 1 && a < 15 && b > 1 && b < 15) {
                    int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));
                    for (int i = 0; i < q - 1; i++) {
                        GenCommon.placeBlock(world, random, x + a, y + 1 + i, z + b, 2, cell);
                    }
                }
                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));
                    for (int i = 0; i < q; i++) {
                        GenCommon.placeBlock(world, random, x + a, y + 11 - i, z + b, 2, cell);
                    }
                }
            }
        }
        for (int g = 0; g < 5; g++) {
            GenCommon.placeBlock(world, random, x + 6 + g, y + 2, z + 4, 10, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 6 + g, y + 2, z + 12, 10, Direction.SOUTH, cell);
            GenCommon.placeBlock(world, random, x + 12, y + 2, z + 6 + g, 10, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 4, y + 2, z + 6 + g, 10, Direction.WEST, cell);
        }
        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);

        // key pedestal (original: blockEldritch meta 3 = Eldritch Capstone)
        world.setBlock(new BlockPos(x + 8, y + 2, z + 8),
                arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_CAP.get().defaultBlockState(), 3);

        // World generation passes a WorldGenLevel (a WorldGenRegion). Spawning via the
        // backing ServerLevel at this point loses the entity: the chunk is still being
        // generated and is not yet registered in the level's chunk storage. LevelWriter
        // (implemented by WorldGenRegion) attaches entities to the chunk being generated.
        net.minecraft.server.level.ServerLevel entityLevel;
        if (world instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            entityLevel = serverLevel;
        } else if (world instanceof net.minecraft.world.level.WorldGenLevel genLevel) {
            entityLevel = genLevel.getLevel();
        } else {
            return;
        }

        // Prevent duplicate keys when generation is retried; keep a single key at the intended position.
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(x + 7.0D, y + 2.0D, z + 7.0D, x + 10.0D, y + 12.0D, z + 10.0D);
        for (EntitySpecialItem old : entityLevel.getEntitiesOfClass(EntitySpecialItem.class, box,
                e -> e.getItem().is(ModItems.RUNED_TABLET.get()))) {
            old.discard();
        }

        // permanent key item entity (faithful TC: Runed Tablet / Eldritch Object type 2)
        EntitySpecialItem key = new EntitySpecialItem(entityLevel, x + 8.5D, y + 3.5D, z + 8.5D,
                new net.minecraft.world.item.ItemStack(ModItems.RUNED_TABLET.get()));
        key.setDeltaMovement(0.0D, 0.0D, 0.0D);
        key.setNoGravity(true);
        key.setUnlimitedLifetime();
        key.setInvulnerable(true);
        spawnDuringGeneration(world, key);

        // guardian spawns
        net.minecraft.world.Difficulty diff = entityLevel.getDifficulty();
        int zz = 2 + (diff == net.minecraft.world.Difficulty.HARD ? 2
                : (diff == net.minecraft.world.Difficulty.NORMAL ? 1 : 0));
        for (int qq = 0; qq < zz; qq++) {
            EntityEldritchGuardian eg = new EntityEldritchGuardian(entityLevel);
            double i1 = x + 8.5D + (net.minecraft.util.Mth.nextInt(random, 1, 3) * net.minecraft.util.Mth.nextInt(random, -1, 1));
            double j1 = y + 2;
            double k1 = z + 8.5D + (net.minecraft.util.Mth.nextInt(random, 1, 3) * net.minecraft.util.Mth.nextInt(random, -1, 1));
            eg.moveTo(i1, j1, k1, 0.0F, 0.0F);
            // Inside world generation, finalize against the generating region: the server
            // level may block on the chunk this thread is currently generating.
            net.minecraft.world.level.ServerLevelAccessor spawnLevel =
                    world instanceof net.minecraft.world.level.WorldGenLevel genLevel ? genLevel : entityLevel;
            eg.finalizeSpawn(spawnLevel,
                    world.getCurrentDifficultyAt(new BlockPos((int) i1, (int) j1, (int) k1)),
                    net.minecraft.world.entity.MobSpawnType.STRUCTURE, null, null);
            eg.restrictTo(new BlockPos(x + 8, y + 2, z + 8), 16);
            if (qq == 0 && zz >= 4) {
                arcaneresearch.common.lib.utils.EntityUtils.makeChampion(eg, true);
            }
            spawnDuringGeneration(world, eg);
        }
    }

    /** Attach an entity to the chunk currently being generated, not to the world directly. */
    private static void spawnDuringGeneration(LevelAccessor world, net.minecraft.world.entity.Entity entity) {
        world.addFreshEntity(entity);
    }
}
