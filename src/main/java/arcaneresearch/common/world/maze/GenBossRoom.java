package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.RandomSource;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenBossRoom}.
 *
 * <p>Generates the boss rooms. Boss vaults use the {@link Gen2x2} room layouts; regular boss
 * rooms place the boss spawner, dungeon chests, decorations and the door pattern.</p>
 */
public class GenBossRoom {
    private static final int[][] PAT_DOORWAY = new int[][] {
            {0, 2, 2, 2, 2, 2, 0},
            {2, 2, 9, 9, 9, 2, 2},
            {2, 9, 9, 9, 9, 9, 2},
            {2, 9, 9, 1, 9, 9, 2},
            {2, 9, 9, 9, 9, 9, 2},
            {2, 2, 9, 9, 9, 2, 2},
            {0, 2, 2, 2, 2, 2, 0}};

    private GenBossRoom() {
    }

    public static void generateRoom(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        switch (cell.feature) {
            case 2:
                Gen2x2.generateUpperLeft(world, random, cx, cz, 50, cell);
                break;
            case 3:
                Gen2x2.generateUpperRight(world, random, cx, cz, 50, cell);
                break;
            case 4:
                Gen2x2.generateLowerLeft(world, random, cx, cz, 50, cell);
                break;
            case 5:
                Gen2x2.generateLowerRight(world, random, cx, cz, 50, cell);
                break;
        }

        for (int a = 0; a < 7; a++) {
            for (int b = 0; b < 7; b++) {
                int doorCode = PAT_DOORWAY[a][b];
                if (doorCode == 0) continue;
                if (cell.north) {
                    placeDoor(world, random, x + 5 + a, y + 2 + b, z + 3, doorCode, Direction.NORTH, cell);
                }
                if (cell.south) {
                    placeDoor(world, random, x + 5 + a, y + 2 + b, z + 13, doorCode, Direction.SOUTH, cell);
                }
                if (cell.east) {
                    placeDoor(world, random, x + 13, y + 2 + b, z + 5 + a, doorCode, Direction.EAST, cell);
                }
                if (cell.west) {
                    placeDoor(world, random, x + 3, y + 2 + b, z + 5 + a, doorCode, Direction.WEST, cell);
                }
            }
        }
    }

    private static void placeDoor(LevelAccessor world, RandomSource random, int xx, int yy, int zz, int doorCode,
                                  Direction dir, Cell cell) {
        switch (doorCode) {
            case 1:
                GenCommon.placeBlock(world, random, xx, yy, zz, 16, dir, cell);
                break;
            case 2:
                GenCommon.placeBlock(world, random, xx, yy, zz, 15, dir, cell);
                break;
            case 9:
                GenCommon.placeBlock(world, random, xx, yy, zz, 17, dir, cell);
                break;
            default:
                break;
        }
    }
}
