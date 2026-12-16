package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import arcaneresearch.common.entities.construct.EntityTurretEldritch;
import arcaneresearch.init.ModEntities;








public final class GenTurretRoom {
    private GenTurretRoom() {
    }

    public static void generateRoom(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        GenPassage.generateDefaultPassage(world, random, cx, cz, y, cell);
        int x = cx * 16;
        int z = cz * 16;
        if (random.nextBoolean()) {
            GenCommon.placeBlock(world, random, x + 8, y + 2, z + 8, GenCommon.DOOR_BLOCK, cell);
            GenCommon.placeBlock(world, random, x + 8, y + 3, z + 8, GenCommon.DOOR_BLOCK, cell);
            spawnTurret(world, new BlockPos(x + 8, y + 4, z + 8), new BlockPos(x + 8, y + 4, z + 8),
                    Direction.UP);
        } else {
            GenCommon.placeBlock(world, random, x + 8, y + 8, z + 8, GenCommon.DOOR_BLOCK, cell);
            GenCommon.placeBlock(world, random, x + 8, y + 7, z + 8, GenCommon.DOOR_BLOCK, cell);
            spawnTurret(world, new BlockPos(x + 8, y + 6, z + 8), new BlockPos(x + 8, y + 4, z + 8),
                    Direction.DOWN);
        }
    }

    private static void spawnTurret(LevelAccessor world, BlockPos pos, BlockPos difficultyPos, Direction facing) {
        ServerLevel level;
        if (world instanceof ServerLevel serverLevel) {
            level = serverLevel;
        } else if (world instanceof WorldGenLevel genLevel) {
            level = genLevel.getLevel();
        } else {
            return;
        }
        EntityTurretEldritch turret = new EntityTurretEldritch(
                ModEntities.TURRET_ELDRITCH.get(), level, pos, facing);


        net.minecraft.world.level.ServerLevelAccessor spawnLevel =
                world instanceof WorldGenLevel genLevel ? genLevel : level;
        turret.finalizeSpawn(spawnLevel, spawnLevel.getCurrentDifficultyAt(difficultyPos),
                EntitySpawnReason.STRUCTURE, null);
        turret.setFacing(facing);
        turret.setValidSpawn();

        world.addFreshEntity(turret);
    }
}
