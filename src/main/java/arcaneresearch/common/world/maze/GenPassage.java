package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenPassage}.
 *
 * <p>Default passage generation, including the {@link GenCommon#PAT_CONNECT pattern} walls,
 * optional cross-links and the special behaviour for secondary features (turrets and deeper
 * content).</p>
 */
public final class GenPassage {
    private GenPassage() {
    }

    public static void generateDefaultPassage(LevelAccessor world, RandomSource random, int cx, int cz, int y,
                                             Cell cell) {
        int x = cx * 16;
        int z = cz * 16;
        GenCommon.generateConnections(world, random, cx, cz, y, cell, 4, false);

        int mod = 0;
        if (cell.north && cell.south && cell.west && cell.east && random.nextBoolean()) {
            mod = 1;
        }
        int w;
        for (w = 1; w < 8; w++) {
            for (int h = 1; h < 8; h++) {
                if (w == 4 && h == 4 && mod == 1) {
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 2, z + 4 + h, 7, cell);
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 8, z + 4 + h, 7, cell);
                } else {
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 2, z + 4 + h,
                            (cell.feature == 11 && random.nextInt(3) == 0) ? 20 : 2, cell);
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 8, z + 4 + h,
                            (cell.feature == 11 && random.nextInt(3) == 0) ? 20 : 2, cell);
                }
                GenCommon.placeBlock(world, random, x + 4 + w, y, z + 4 + h, 1, cell);
                GenCommon.placeBlock(world, random, x + 4 + w, y + 10, z + 4 + h, 1, cell);
                GenCommon.placeBlock(world, random, x + 4 + w, y + 1, z + 4 + h, 8, cell);
                GenCommon.placeBlock(world, random, x + 4 + w, y + 9, z + 4 + h, 8, cell);
            }
        }

        if (cell.north) {
            for (w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    GenCommon.placeBlock(world, random, x + 3 + w, y + 10 - h, z + 5, GenCommon.PAT_CONNECT[h][w], Direction.NORTH, cell);
                }
            }
            if (mod == 0) {
                if (cell.west) {
                    GenCommon.placeBlock(world, random, x + 6, y + 3, z + 6, 3, Direction.EAST, cell);
                    GenCommon.placeBlock(world, random, x + 6, y + 7, z + 6, 5, Direction.EAST, cell);
                }
                if (cell.east) {
                    GenCommon.placeBlock(world, random, x + 10, y + 3, z + 6, 3, Direction.EAST, cell);
                    GenCommon.placeBlock(world, random, x + 10, y + 7, z + 6, 5, Direction.EAST, cell);
                }
            }
        } else {
            for (w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 9 - h, z + 5,
                            (cell.feature == 11 && random.nextInt(3) == 0) ? 20 : 2, cell);
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 9 - h, z + 4, 8, cell);
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 9 - h, z + 3, 1, cell);
                    if (h == 7) {
                        GenCommon.placeBlock(world, random, x + 4 + w, y + 1, z + 4, 1, cell);
                        GenCommon.placeBlock(world, random, x + 4 + w, y + 9, z + 4, 1, cell);
                    }
                    if (w == 7) {
                        GenCommon.placeBlock(world, random, x + 4, y + 9 - h, z + 4, 1, cell);
                        GenCommon.placeBlock(world, random, x + 12, y + 9 - h, z + 4, 1, cell);
                    }
                }
            }
            for (w = 2; w < 7; w++) {
                GenCommon.placeBlock(world, random, x + 4 + w, y + 3, z + 6, 3, Direction.EAST, cell);
                GenCommon.placeBlock(world, random, x + 4 + w, y + 7, z + 6, 5, Direction.EAST, cell);
            }
        }

        if (cell.south) {
            for (w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    GenCommon.placeBlock(world, random, x + 3 + w, y + 10 - h, z + 11, GenCommon.PAT_CONNECT[h][w], Direction.SOUTH, cell);
                }
            }
            if (mod == 0) {
                if (cell.west) {
                    GenCommon.placeBlock(world, random, x + 6, y + 3, z + 10, 4, Direction.EAST, cell);
                    GenCommon.placeBlock(world, random, x + 6, y + 7, z + 10, 6, Direction.EAST, cell);
                }
                if (cell.east) {
                    GenCommon.placeBlock(world, random, x + 10, y + 3, z + 10, 4, Direction.EAST, cell);
                    GenCommon.placeBlock(world, random, x + 10, y + 7, z + 10, 6, Direction.EAST, cell);
                }
            }
        } else {
            for (w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 9 - h, z + 11,
                            (cell.feature == 11 && random.nextInt(3) == 0) ? 20 : 2, cell);
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 9 - h, z + 12, 8, cell);
                    GenCommon.placeBlock(world, random, x + 4 + w, y + 9 - h, z + 13, 1, cell);
                    if (h == 7) {
                        GenCommon.placeBlock(world, random, x + 4 + w, y + 1, z + 12, 1, cell);
                        GenCommon.placeBlock(world, random, x + 4 + w, y + 9, z + 12, 1, cell);
                    }
                    if (w == 7) {
                        GenCommon.placeBlock(world, random, x + 4, y + 9 - h, z + 12, 1, cell);
                        GenCommon.placeBlock(world, random, x + 12, y + 9 - h, z + 12, 1, cell);
                    }
                }
            }
            for (w = 2; w < 7; w++) {
                GenCommon.placeBlock(world, random, x + 4 + w, y + 3, z + 10, 4, Direction.EAST, cell);
                GenCommon.placeBlock(world, random, x + 4 + w, y + 7, z + 10, 6, Direction.EAST, cell);
            }
        }

        if (cell.east) {
            for (w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    GenCommon.placeBlock(world, random, x + 11, y + 10 - h, z + 3 + w, GenCommon.PAT_CONNECT[h][w], Direction.EAST, cell);
                }
            }
            if (mod == 0) {
                if (cell.north) {
                    GenCommon.placeBlock(world, random, x + 10, y + 3, z + 6, 4, Direction.NORTH, cell);
                    GenCommon.placeBlock(world, random, x + 10, y + 7, z + 6, 6, Direction.NORTH, cell);
                }
                if (cell.south) {
                    GenCommon.placeBlock(world, random, x + 10, y + 3, z + 10, 4, Direction.NORTH, cell);
                    GenCommon.placeBlock(world, random, x + 10, y + 7, z + 10, 6, Direction.NORTH, cell);
                }
            }
        } else {
            for (w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    GenCommon.placeBlock(world, random, x + 11, y + 9 - h, z + 4 + w,
                            (cell.feature == 11 && random.nextInt(3) == 0) ? 20 : 2, cell);
                    GenCommon.placeBlock(world, random, x + 12, y + 9 - h, z + 4 + w, 8, cell);
                    GenCommon.placeBlock(world, random, x + 13, y + 9 - h, z + 4 + w, 1, cell);
                    if (h == 7) {
                        GenCommon.placeBlock(world, random, x + 12, y + 1, z + 4 + w, 1, cell);
                        GenCommon.placeBlock(world, random, x + 12, y + 9, z + 4 + w, 1, cell);
                    }
                    if (w == 7) {
                        GenCommon.placeBlock(world, random, x + 12, y + 9 - h, z + 4, 1, cell);
                        GenCommon.placeBlock(world, random, x + 12, y + 9 - h, z + 12, 1, cell);
                    }
                }
            }
            for (w = 2; w < 7; w++) {
                GenCommon.placeBlock(world, random, x + 10, y + 3, z + 4 + w, 4, Direction.NORTH, cell);
                GenCommon.placeBlock(world, random, x + 10, y + 7, z + 4 + w, 6, Direction.NORTH, cell);
            }
        }

        if (cell.west) {
            for (w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    GenCommon.placeBlock(world, random, x + 5, y + 10 - h, z + 3 + w, GenCommon.PAT_CONNECT[h][w], Direction.WEST, cell);
                }
            }
            if (mod == 0) {
                if (cell.north) {
                    GenCommon.placeBlock(world, random, x + 6, y + 3, z + 6, 3, Direction.NORTH, cell);
                    GenCommon.placeBlock(world, random, x + 6, y + 7, z + 6, 5, Direction.NORTH, cell);
                }
                if (cell.south) {
                    GenCommon.placeBlock(world, random, x + 6, y + 3, z + 10, 3, Direction.NORTH, cell);
                    GenCommon.placeBlock(world, random, x + 6, y + 7, z + 10, 5, Direction.NORTH, cell);
                }
            }
        } else {
            for (w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    GenCommon.placeBlock(world, random, x + 5, y + 9 - h, z + 4 + w,
                            (cell.feature == 11 && random.nextInt(3) == 0) ? 20 : 2, cell);
                    GenCommon.placeBlock(world, random, x + 4, y + 9 - h, z + 4 + w, 8, cell);
                    GenCommon.placeBlock(world, random, x + 3, y + 9 - h, z + 4 + w, 1, cell);
                    if (h == 7) {
                        GenCommon.placeBlock(world, random, x + 4, y + 1, z + 4 + w, 1, cell);
                        GenCommon.placeBlock(world, random, x + 4, y + 9, z + 4 + w, 1, cell);
                    }
                    if (w == 7) {
                        GenCommon.placeBlock(world, random, x + 4, y + 9 - h, z + 4, 1, cell);
                        GenCommon.placeBlock(world, random, x + 4, y + 9 - h, z + 12, 1, cell);
                    }
                }
            }
            for (w = 2; w < 7; w++) {
                GenCommon.placeBlock(world, random, x + 6, y + 3, z + 4 + w, 3, Direction.NORTH, cell);
                GenCommon.placeBlock(world, random, x + 6, y + 7, z + 4 + w, 5, Direction.NORTH, cell);
            }
        }

        if (mod == 1) {
            GenCommon.placeBlock(world, random, x + 5, y + 3, z + 5, 3, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 5, y + 7, z + 5, 5, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 5, y + 3, z + 6, 3, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 5, y + 7, z + 6, 5, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 11, y + 3, z + 5, 3, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 11, y + 7, z + 5, 5, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 11, y + 3, z + 6, 4, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 11, y + 7, z + 6, 6, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 5, y + 3, z + 11, 3, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 5, y + 7, z + 11, 5, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 6, y + 3, z + 11, 4, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 6, y + 7, z + 11, 6, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 11, y + 3, z + 11, 4, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 11, y + 7, z + 11, 6, Direction.NORTH, cell);
            GenCommon.placeBlock(world, random, x + 10, y + 3, z + 11, 4, Direction.EAST, cell);
            GenCommon.placeBlock(world, random, x + 10, y + 7, z + 11, 6, Direction.EAST, cell);
        }

        if (cell.feature == 12) {
            for (w = -4; w <= 4; w++) {
                for (int h = -4; h < 5; h++) {
                    for (int j = -4; j <= 4; j++) {
                        BlockPos p = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);
                        BlockState st = world.getBlockState(p);
                        boolean target = st.isAir()
                                || st.getBlock() == arcaneresearch.init.ModBlocks.ELDRITCH_STONE_TILE.get()
                                || st.getBlock() == arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_STAIRS.get();
                        if (target && random.nextBoolean()) {
                            GenCommon.placeBlock(world, random, x + 8 + w, y + 4 + h, z + 8 + j, 21, cell);
                        }
                    }
                }
            }
        }

        if (cell.feature == 13) {
            for (w = -4; w <= 4; w++) {
                for (int j = -4; j <= 4; j++) {
                    arcaneresearch.common.lib.utils.Utils.setBiomeAt(world, x + 8 + w, z + 8 + j,
                            arcaneresearch.common.world.biomes.BiomeHandler.TAINT);
                    for (int h = -3; h <= 3; h++) {
                        BlockPos p = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);
                        if (world.getBlockState(p).isAir()
                                && GenCommonIsAdjacentToSolid(world, x + 8 + w, y + 4 + h, z + 8 + j)) {
                            if (random.nextInt(3) != 0) {
                                BlockState fibre = arcaneresearch.init.ModBlocks.TAINT_FIBRE.get().defaultBlockState();
                                world.setBlock(p, fibre, 3);
                            }
                        }
                    }
                }
            }
        }

        if (cell.feature == 14) {
            BlockPos center = new BlockPos(x + 8, y + 4, z + 8);
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (w = -3; w <= 3; w++) {
                for (int h = -3; h <= 3; h++) {
                    for (int j = -3; j <= 3; j++) {
                        cursor.set(x + 8 + w, y + 4 + h, z + 8 + j);
                        if (world.getBlockState(cursor).isAir()
                                && random.nextFloat() < 0.35F) {
                            world.setBlock(cursor,
                                    net.minecraft.world.level.block.Blocks.COBWEB.defaultBlockState(), 3);
                        }
                        // Keep the original per-iteration RNG consumption for seed parity.
                        world.setBlock(center,
                                net.minecraft.world.level.block.Blocks.SPAWNER.defaultBlockState(), 3);
                        var tile = world.getBlockEntity(center);
                        if (tile instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner) {
                            spawner.setEntityId(arcaneresearch.init.ModEntities.MIND_SPIDER.get(), random);
                        }
                    }
                }
            }
        }
    }

    private static boolean GenCommonIsAdjacentToSolid(LevelAccessor world, int x, int y, int z) {
        for (Direction dir : Direction.values()) {
            BlockPos p = new BlockPos(x, y, z).relative(dir);
            BlockState state = world.getBlockState(p);
            if (state.isSolidRender(world, p)) {
                return true;
            }
        }
        return false;
    }
}
