package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.util.RandomSource;
import arcaneresearch.common.world.structures.StructureHelper;
import arcaneresearch.init.ModBlocks;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenLibraryRoom}.
 */
public final class GenLibraryRoom {
    private GenLibraryRoom() {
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
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 2, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 2, cell);
                GenCommon.placeBlock(world, random, x + a, y + 12, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 10, z + b, 2, cell);

                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    if ((a <= 5 && b <= 5) || (a <= 5 && b >= 11) || (a >= 11 && b <= 5) || (a >= 11 && b >= 11)) {
                        GenCommon.placeBlock(world, random, x + a, y + 2, z + b, 2, cell);
                        GenCommon.placeBlock(world, random, x + a, y + 9, z + b, 2, cell);
                    }
                    if ((a == 5 && b == 5) || (a == 5 && b == 11) || (a == 11 && b == 5) || (a == 11 && b == 11)) {
                        setCosmetic15(world, x + a, y + 3, z + b);
                        setCosmetic15(world, x + a, y + 8, z + b);
                    }
                }
            }
        }

        for (int g = 0; g < 5; g++) {
            GenCommon.placeBlock(world, random, x + 6 + g, y + 2, z + 4, 10, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 6 + g, y + 2, z + 12, 10, Direction.SOUTH, cell);
            GenCommon.placeBlock(world, random, x + 12, y + 2, z + 6 + g, 10, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 4, y + 2, z + 6 + g, 10, Direction.WEST, cell);

            GenCommon.placeBlock(world, random, x + 6 + g, y + 9, z + 4, 11, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 6 + g, y + 9, z + 12, 11, Direction.SOUTH, cell);
            GenCommon.placeBlock(world, random, x + 12, y + 9, z + 6 + g, 11, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 4, y + 9, z + 6 + g, 11, Direction.WEST, cell);
        }

        placeEldritch5(world, x + 5, y + 4, z + 5);
        placeSlab(world, x + 5, y + 5, z + 5, false);
        placeEldritch5(world, x + 5, y + 4, z + 11);
        placeSlab(world, x + 5, y + 5, z + 11, false);
        placeEldritch5(world, x + 11, y + 4, z + 5);
        placeSlab(world, x + 11, y + 5, z + 5, false);
        placeEldritch5(world, x + 11, y + 4, z + 11);
        placeSlab(world, x + 11, y + 5, z + 11, false);

        placeEldritch5(world, x + 5, y + 7, z + 5);
        placeSlab(world, x + 5, y + 6, z + 5, true);
        placeEldritch5(world, x + 5, y + 7, z + 11);
        placeSlab(world, x + 5, y + 6, z + 11, true);
        placeEldritch5(world, x + 11, y + 7, z + 5);
        placeSlab(world, x + 11, y + 6, z + 5, true);
        placeEldritch5(world, x + 11, y + 7, z + 11);
        placeSlab(world, x + 11, y + 6, z + 11, true);

        setCosmetic15(world, x + 8, y + 2, z + 8);
        placeEldritch5(world, x + 8, y + 3, z + 8);
        placeSlab(world, x + 8, y + 4, z + 8, false);

        setCosmetic15(world, x + 8, y + 9, z + 8);
        placeEldritch5(world, x + 8, y + 8, z + 8);
        placeSlab(world, x + 8, y + 7, z + 8, true);

        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
    }

    private static void setCosmetic15(LevelAccessor world, int x, int y, int z) {
        world.setBlock(new BlockPos(x, y, z), StructureHelper.state("arcaneresearch:ancient_stone_tile"), 3);
    }

    private static void placeEldritch5(LevelAccessor world, int x, int y, int z) {
        world.setBlock(new BlockPos(x, y, z), ModBlocks.ELDRITCH_STONE.get().defaultBlockState(), 3);
    }

    private static void placeSlab(LevelAccessor world, int x, int y, int z, boolean top) {
        BlockState slab = ModBlocks.ELDRITCH_STONE_SLAB.get().defaultBlockState();
        if (slab.hasProperty(SlabBlock.TYPE)) {
            slab = slab.setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
        }
        world.setBlock(new BlockPos(x, y, z), slab, 3);
    }
}
