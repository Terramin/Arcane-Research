package arcaneresearch.common.world.maze;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;

/**
 * Dispatcher for the Outer Lands maze rooms.
 *
 * <p>Port of the original {@code thaumcraft.common.lib.world.dim.MazeHandler#generateEldritch}
 * feature dispatch: feature 1 = portal, 2-5 = boss room, 6 = key room, 7 = nest room, 8 = library
 * room, 9-10 = turret room, 11 = passage room, default = passage.</p>
 */
public final class MazeRooms {
    private MazeRooms() {
    }

    public static void build(LevelAccessor level, RandomSource random, int cx, int cz, int y, Cell cell) {
        if (level == null || random == null || cell == null) {
            return;
        }
        switch (cell.feature) {
            case 1:
                GenPortal.generatePortal(level, random, cx, cz, y, cell);
                break;
            case 2:
            case 3:
            case 4:
            case 5:
                GenBossRoom.generateRoom(level, random, cx, cz, y, cell);
                break;
            case 6:
                GenKeyRoom.generateRoom(level, random, cx, cz, y, cell);
                break;
            case 7:
                GenNestRoom.generateRoom(level, random, cx, cz, y, cell);
                break;
            case 8:
                GenLibraryRoom.generateRoom(level, random, cx, cz, y, cell);
                break;
            case 9:
            case 10:
                GenTurretRoom.generateRoom(level, random, cx, cz, y, cell);
                break;
            case 11:
                GenPassageRoom.generateRoom(level, random, cx, cz, y, cell);
                break;
            default:
                GenPassage.generateDefaultPassage(level, random, cx, cz, y, cell);
                break;
        }
    }

    public static void decorate(LevelAccessor level, RandomSource random, int x1, int y, int z1, int x2, int z2, boolean nest) {
        if (level == null || random == null) {
            return;
        }
        int xMin = Math.min(x1, x2);
        int xMax = Math.max(x1, x2);
        int zMin = Math.min(z1, z2);
        int zMax = Math.max(z1, z2);
        for (int x = xMin; x <= xMax; x++) {
            for (int z = zMin; z <= zMax; z++) {
                BlockPos floorPos = new BlockPos(x, y, z);
                if (!isMazeFloor(level.getBlockState(floorPos))) {
                    continue;
                }
                BlockPos above = floorPos.above();
                if (!level.getBlockState(above).isAir()) {
                    continue;
                }
                if (random.nextInt(25) != 0) {
                    continue;
                }
                GenCommon.urn(level, above, random);
            }
        }
        int cx = (xMin + xMax) / 2;
        int cz = (zMin + zMax) / 2;
        int crabs = nest ? 2 : (random.nextInt(50) == 0 ? 1 : 0);
        MazeRoomCarver.crabOnWalls(level, random, cx, cz, y, crabs);
    }

    private static boolean isMazeFloor(net.minecraft.world.level.block.state.BlockState state) {
        return state != null && (state.getBlock().equals(arcaneresearch.init.ModBlocks.ELDRITCH_STONE_TILE.get())
                || state.getBlock().equals(arcaneresearch.init.ModBlocks.ANCIENT_STONE.get()));
    }
}
