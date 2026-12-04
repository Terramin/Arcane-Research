package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import arcaneresearch.common.world.structures.StructureHelper;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenNestRoom}.
 */
public final class GenNestRoom {
    private GenNestRoom() {
    }

    public static void generateRoom(LevelAccessor world, RandomSource random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        for (int a = 1; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 11; c++) {
                    if (a == 1 || a == 15 || b == 1 || b == 15) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 1, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                for (int c = 1; c < 10; c++) {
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
                for (int c = 2; c < 9; c++) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 21, cell);
                    }
                    if (((a == 4 && !cell.west) || (a == 12 && !cell.east) || (b == 4 && !cell.north) || (b == 12 && !cell.south))
                            && random.nextBoolean()) {
                        GenCommon.placeBlock(world, random, x + a, y + c, z + b, 21, cell);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                GenCommon.placeBlock(world, random, x + a, y - 1, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 1, z + b, 21, cell);
                GenCommon.placeBlock(world, random, x + a, y + 11, z + b, 1, cell);
                GenCommon.placeBlock(world, random, x + a, y + 10, z + b, 8, cell);
                GenCommon.placeBlock(world, random, x + a, y + 9, z + b, 21, cell);
                if (random.nextBoolean()) {
                    GenCommon.placeBlock(world, random, x + a, y + 8, z + b, 21, cell);
                } else if (random.nextBoolean() && world.isEmptyBlock(new BlockPos(x + a, y + 8, z + b))) {
                    BlockState crystal = StructureHelper.state("arcaneresearch:crystal_entropy");
                    world.setBlock(new BlockPos(x + a, y + 8, z + b), crystal, 3);
                }
            }
        }

        GenCommon.placeBlock(world, random, x + 8, y + 2, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 3, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 4, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 7, y + 2, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 2, z + 7, 21, cell);
        GenCommon.placeBlock(world, random, x + 9, y + 2, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 2, z + 9, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 7, y + 3, z + 8, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 8, y + 3, z + 7, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 9, y + 3, z + 8, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 8, y + 3, z + 9, 21, cell);

        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 8, y + 5, z + 8, 7, cell);

        GenCommon.placeBlock(world, random, x + 8, y + 8, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 7, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 6, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 7, y + 8, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 8, z + 7, 21, cell);
        GenCommon.placeBlock(world, random, x + 9, y + 8, z + 8, 21, cell);
        GenCommon.placeBlock(world, random, x + 8, y + 8, z + 9, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 7, y + 7, z + 8, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 8, y + 7, z + 7, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 9, y + 7, z + 8, 21, cell);
        if (random.nextBoolean()) GenCommon.placeBlock(world, random, x + 8, y + 7, z + 9, 21, cell);

        GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);

        for (int a = -5; a <= 5; a++) {
            for (int b = -5; b <= 5; b++) {
                if (random.nextFloat() < 0.15F && world.isEmptyBlock(new BlockPos(x + 8 + a, y + 2, z + 8 + b))) {
                    float rr = random.nextFloat();
                    int md = (rr < 0.15F) ? 2 : ((rr < 0.4F) ? 1 : 0);
                    BlockState loot = random.nextFloat() < 0.2F ? lootCrate(md) : lootUrn(md);
                    world.setBlock(new BlockPos(x + 8 + a, y + 2, z + 8 + b), loot, 3);
                }
            }
        }
    }

    private static BlockState lootCrate(int md) {
        return switch (md) {
            case 0 -> StructureHelper.state("arcaneresearch:loot_crate_common");
            case 1 -> StructureHelper.state("arcaneresearch:loot_crate_uncommon");
            default -> StructureHelper.state("arcaneresearch:loot_crate_rare");
        };
    }

    private static BlockState lootUrn(int md) {
        return switch (md) {
            case 0 -> StructureHelper.state("arcaneresearch:loot_urn_common");
            case 1 -> StructureHelper.state("arcaneresearch:loot_urn_uncommon");
            default -> StructureHelper.state("arcaneresearch:loot_urn_rare");
        };
    }
}
