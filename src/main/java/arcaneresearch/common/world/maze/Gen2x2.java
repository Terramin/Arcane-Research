package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.RandomSource;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.Gen2x2}.
 *
 * <p>Generates the four boss "2x2" vault rooms (upper left, upper right, lower left, lower right).</p>
 */
public class Gen2x2 {
    private Gen2x2() {
    }

    static void generateUpperLeft(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 1; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 1 || b == 1) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 15; a++) {
            for (int b = 2; b <= 15; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 2 || b == 2) && (a != 2 || b <= 4 || b >= 12 || !cell.west || c >= 10) && (b != 2 || a <= 4
                            || a >= 12 || !cell.north || c >= 10)) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 8, cell);
                    }
                }
            }
        }
        for (int a = 3; a <= 15; a++) {
            for (int b = 3; b <= 15; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || b == 3) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 18, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 15; a++) {
            for (int b = 2; b <= 15; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 19, cell);
                GenCommon.placeBlock(world, random, x + a, y + 13, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 12, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 2, cell);
            }
        }
        for (int g = 4; g <= 15; g++) {
            GenCommon.placeBlock(world, random, x + g, y + 2, z + 4, 10, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + g, y + 10, z + 4, 11, Direction.NORTH, cell);
        }
        for (int g = 4; g <= 15; g++) {
            GenCommon.placeBlock(world, random, x + 4, y + 2, z + g, 10, Direction.WEST, cell);
            GenCommon.placeBlock(world, random, x + 4, y + 10, z + g, 11, Direction.WEST, cell);
        }
        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
    }

    static void generateUpperRight(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 0; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 15 || b == 1) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int a = 0; a <= 14; a++) {
            for (int b = 2; b <= 15; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 14 || b == 2) && (a != 14 || b <= 4 || b >= 12 || !cell.east || c >= 10) && (b != 2
                            || a <= 4 || a >= 12 || !cell.north || c >= 10)) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 8, cell);
                    }
                }
            }
        }
        for (int a = 0; a <= 13; a++) {
            for (int b = 3; b <= 15; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 13 || b == 3) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 18, cell);
                    }
                }
            }
        }
        for (int a = 0; a <= 14; a++) {
            for (int b = 2; b <= 15; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 19, cell);
                GenCommon.placeBlock(world, random, x + a, y + 13, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 12, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 2, cell);
            }
        }
        for (int g = 0; g <= 11; g++) {
            GenCommon.placeBlock(world, random, x + g, y + 2, z + 4, 10, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + g, y + 10, z + 4, 11, Direction.NORTH, cell);
        }
        for (int g = 4; g <= 15; g++) {
            GenCommon.placeBlock(world, random, x + 12, y + 2, z + g, 10, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 12, y + 10, z + g, 11, Direction.EAST, cell);
        }
        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
    }

    static void generateLowerLeft(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 1; a <= 15; a++) {
            for (int b = 0; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 1 || b == 15) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 15; a++) {
            for (int b = 0; b <= 14; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 2 || b == 14) && (a != 2 || b <= 4 || b >= 12 || !cell.west || c >= 10) && (b != 14
                            || a <= 4 || a >= 12 || !cell.south || c >= 10)) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 8, cell);
                    }
                }
            }
        }
        for (int a = 3; a <= 15; a++) {
            for (int b = 0; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || b == 13) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 18, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 15; a++) {
            for (int b = 0; b <= 14; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 19, cell);
                GenCommon.placeBlock(world, random, x + a, y + 13, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 12, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 2, cell);
            }
        }
        for (int g = 4; g <= 15; g++) {
            GenCommon.placeBlock(world, random, x + g, y + 2, z + 12, 10, Direction.SOUTH, cell);
            GenCommon.placeBlock(world, random, x + g, y + 10, z + 12, 11, Direction.SOUTH, cell);
        }
        for (int g = 0; g <= 11; g++) {
            GenCommon.placeBlock(world, random, x + 4, y + 2, z + g, 10, Direction.WEST, cell);
            GenCommon.placeBlock(world, random, x + 4, y + 10, z + g, 11, Direction.WEST, cell);
        }
        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
    }

    static void generateLowerRight(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 0; a <= 15; a++) {
            for (int b = 0; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 15 || b == 15) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int a = 0; a <= 14; a++) {
            for (int b = 0; b <= 14; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 14 || b == 14) && (a != 14 || b <= 4 || b >= 12 || !cell.east || c >= 10) && (b != 14
                            || a <= 4 || a >= 12 || !cell.south || c >= 10)) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 8, cell);
                    }
                }
            }
        }
        for (int a = 0; a <= 13; a++) {
            for (int b = 0; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 13 || b == 13) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 18, cell);
                    }
                }
            }
        }
        for (int a = 0; a <= 14; a++) {
            for (int b = 0; b <= 14; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 19, cell);
                GenCommon.placeBlock(world, random, x + a, y + 13, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 12, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 2, cell);
            }
        }
        for (int g = 0; g <= 11; g++) {
            GenCommon.placeBlock(world, random, x + g, y + 2, z + 12, 10, Direction.SOUTH, cell);
            GenCommon.placeBlock(world, random, x + g, y + 10, z + 12, 11, Direction.SOUTH, cell);
        }
        for (int g = 0; g <= 12; g++) {
            GenCommon.placeBlock(world, random, x + 12, y + 2, z + g, 10, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 12, y + 10, z + g, 11, Direction.EAST, cell);
        }
        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
    }
}
