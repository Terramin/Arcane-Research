package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import arcaneresearch.common.world.structures.StructureHelper;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenPortal}.
 */
public final class GenPortal {
    private GenPortal() {
    }

    public static void generatePortal(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;
        for (int i = 1; i <= 15; i++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (i == 1 || i == 15 || b == 1 || b == 15) {
                        GenCommon.placeBlock(world, random, x + i, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int i = 2; i <= 14; i++) {
            for (int b = 2; b <= 14; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((i == 2 || i == 14 || b == 2 || b == 14) && (i != 2 || b <= 3 || b >= 12 || !cell.west
                            || c >= 10) && (i != 14 || b <= 3 || b >= 12 || !cell.east || c >= 10) && (b != 2 || i <= 3
                            || i >= 12 || !cell.north || c >= 10) && (b != 14 || i <= 3 || i >= 12 || !cell.south || c >= 10)) {
                        GenCommon.placeBlock(world, random, x + i, y + c, z + b, 8, cell);
                    }
                }
            }
        }
        for (int i = 3; i <= 13; i++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if ((i == 3 || i == 13 || b == 3 || b == 13) && (i > 4 || b > 4) && (i > 4 || b < 12) && (i < 12
                            || b > 4) && (i < 12 || b < 12)) {
                        GenCommon.placeBlock(world, random, x + i, y + c, z + b, 2, cell);
                    }
                }
            }
        }
        for (int i = 2; i <= 14; i++) {
            for (int b = 2; b <= 14; b++) {
                GenCommon.placeBlock(world, random, x + i, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + i, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + i, y + 1, z + b, 19, cell);
                GenCommon.placeBlock(world, random, x + i, y + 13, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + i, y + 12, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + i, y + 11, z + b, 2, cell);
                if (i > 1 && i < 15 && b > 1 && b < 15) {
                    int q = Math.min(Math.abs(8 - i), Math.abs(8 - b));
                    for (int j = 0; j < q - 1; j++) {
                        GenCommon.placeBlock(world, random, x + i, y + 1 + j, z + b, 19, cell);
                    }
                }
                if (i > 3 && i < 13 && b > 3 && b < 13) {
                    int q = Math.min(Math.abs(8 - i), Math.abs(8 - b));
                    for (int j = 0; j < q; j++) {
                        GenCommon.placeBlock(world, random, x + i, y + 11 - j, z + b, 19, cell);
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
        for (int i = 3; i <= 13; i++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((i <= 4 && b <= 4) || (i <= 4 && b >= 12) || (i >= 12 && b <= 4) || (i >= 12 && b >= 12)) {
                        GenCommon.placeBlock(world, random, x + i, y + c, z + b, 9, cell);
                        world.removeBlock(new BlockPos(x + i, y + c, z + b), false);
                    }
                }
            }
        }
        GenCommon.placeBlock(world, random, x + 5, y + 3, z + 5, 10, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 4, y + 3, z + 5, 10, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 3, z + 4, 10, Direction.WEST, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 8, z + 5, 11, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 4, y + 8, z + 5, 11, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 8, z + 4, 11, Direction.WEST, cell);
        GenCommon.placeBlock(world, random, x + 12, y + 3, z + 5, 10, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 3, z + 5, 10, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 3, z + 4, 10, Direction.EAST, cell);
        GenCommon.placeBlock(world, random, x + 12, y + 8, z + 5, 11, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 8, z + 5, 11, Direction.NORTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 8, z + 4, 11, Direction.EAST, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 3, z + 11, 10, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 4, y + 3, z + 11, 10, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 3, z + 12, 10, Direction.WEST, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 8, z + 11, 11, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 4, y + 8, z + 11, 11, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 5, y + 8, z + 12, 11, Direction.WEST, cell);
        GenCommon.placeBlock(world, random, x + 12, y + 3, z + 11, 10, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 3, z + 11, 10, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 3, z + 12, 10, Direction.EAST, cell);
        GenCommon.placeBlock(world, random, x + 12, y + 8, z + 11, 11, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 8, z + 11, 11, Direction.SOUTH, cell);
        GenCommon.placeBlock(world, random, x + 11, y + 8, z + 12, 11, Direction.EAST, cell);
        // TC 1.7.10: blockEldritch meta 3 (cap) below portal, portal at y+3, obelisk above.
        world.setBlock(new BlockPos(x + 8, y + 2, z + 8),
                arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_CAP.get().defaultBlockState(), 3);
        world.setBlock(new BlockPos(x + 8, y + 3, z + 8),
                StructureHelper.state("arcaneresearch:eldritch_portal"), 3);
        GenCommon.genObelisk(world, x + 8, y + 4, z + 8);
    }
}
