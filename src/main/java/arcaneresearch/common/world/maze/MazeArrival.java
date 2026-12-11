package arcaneresearch.common.world.maze;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.world.structures.StructureHelper;

public final class MazeArrival {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.WORLD);

    private MazeArrival() {
    }

    public static int arrivalChunkX() {
        return TeleporterArcaneresearch.ARRIVAL_CHUNK_X;
    }

    public static int arrivalChunkZ() {
        return TeleporterArcaneresearch.ARRIVAL_CHUNK_Z;
    }

    public static BlockPos ensureArrivalRoom(ServerLevel level) {
        if (level == null) {
            return BlockPos.ZERO;
        }
        long t0 = System.nanoTime();
        try (ArcaneLogger.Timing ignored = LOGGER.timer("maze.ensure")) {
            MazeFeature.ensureMaze(level);
        }
        var labyrinth = MazeHandler.labyrinth;
        LOGGER.info("[Arcaneresearch] ensureMaze done in {}ms, cells={}",
                (System.nanoTime() - t0) / 1_000_000L, labyrinth == null ? 0 : labyrinth.size());
        t0 = System.nanoTime();
        try (ArcaneLogger.Timing ignored = LOGGER.timer("maze.arrival.neighborhood")) {
            forceLoad(level, arrivalChunkX(), arrivalChunkZ(), 1);
            if (!isArrivalRoomReady(level)) {
                buildNeighborhood(level);
            }
            // Only the arrival room is needed for a safe spawn; neighbours are settled
            // by MazeChunkRepair on later server ticks instead of blocking the teleport.
            GenCommon.settleEldritchNothing(level, arrivalChunkX(), arrivalChunkZ());
        }
        LOGGER.info("[Arcaneresearch] arrival neighborhood checked in {}ms",
                (System.nanoTime() - t0) / 1_000_000L);

        boolean ready = isArrivalRoomReady(level);
        if (!ready) {
            LOGGER.warn("[Arcaneresearch] arrival room missing after build, retrying once");
            buildNeighborhood(level);
            ready = isArrivalRoomReady(level);
        }
        if (!ready) {
            LOGGER.error("[Arcaneresearch] arrival room FAILED, using minimal pad spawn");
            return fallbackPad(level);
        }
        try {
            MazeHandler.saveMaze(level);
        } catch (Exception e) {
            LOGGER.warn("[Arcaneresearch] saveMaze after arrival failed", e);
        }
        BlockPos spawn = findRoomSpawn(level);
        if (spawn == null) {
            LOGGER.warn("[Arcaneresearch] no free spot in arrival room, using pad spawn");
            return fallbackPad(level);
        }
        LOGGER.info("[Arcaneresearch] arrival spawn {}", spawn);
        return spawn;
    }

    public static void buildNeighborhood(ServerLevel level) {
        if (level == null) {
            return;
        }
        int ax = arrivalChunkX();
        int az = arrivalChunkZ();
        // Arrival room first so the player can spawn immediately. The four neighbours
        // go through MazeChunkRepair, which checks readiness on the server tick and never
        // reads level state from ChunkEvent.Load (that caused a deadlock earlier).
        buildRoom(level, ax, az);
        MazeChunkRepair.queue(level, ax + 1, az);
        MazeChunkRepair.queue(level, ax - 1, az);
        MazeChunkRepair.queue(level, ax, az + 1);
        MazeChunkRepair.queue(level, ax, az - 1);
    }

    public static void buildRoom(ServerLevel level, int cx, int cz) {
        if (level == null) {
            return;
        }
        if (MazeHandler.get(new CellLoc(cx, cz)) == null) {
            return;
        }
        if (!isRoomMissing(level, cx, cz)) {
            return;
        }
        try {
            MazeHandler.generateEldritch(level, level.random, cx, cz);
        } catch (Exception e) {
            LOGGER.error("[Arcaneresearch] buildRoom failed at {},{}", cx, cz, e);
        }
    }

    /**
     * A maze room always has a non-air block at the center of its floor (bedrock, void,
     * stone or portal base). If that position is air, the room was never generated.
     */
    public static boolean isRoomMissing(ServerLevel level, int cx, int cz) {
        BlockPos center = new BlockPos(cx * 16 + 8, MazeFeature.FLOOR_Y + 1, cz * 16 + 8);
        return level.getBlockState(center).isAir();
    }

    public static void forceLoad(ServerLevel level, int cx, int cz, int radius) {
        if (level == null) {
            return;
        }
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int tx = cx + dx;
                int tz = cz + dz;
                try {
                    level.getChunk(tx, tz, ChunkStatus.FULL, true);
                } catch (Exception e) {
                    LOGGER.error("[Arcaneresearch] forceLoad failed at {},{}", tx, tz, e);
                }
            }
        }
    }

    public static boolean isArrivalRoomReady(ServerLevel level) {
        if (level == null) {
            return false;
        }
        // TC GenPortal: y+1 is walkable stone floor, y+3 is portal, y+2 is stone under portal.
        int floorY = WorldProviderOuter.MAZE_LEVEL + 1;
        int cx = arrivalChunkX() * 16 + 8;
        int cz = arrivalChunkZ() * 16 + 8;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        cursor.set(cx, floorY, cz);
        if (!level.getBlockState(cursor).canOcclude()) {
            return false;
        }
        cursor.set(cx + 2, floorY, cz);
        if (!level.getBlockState(cursor).canOcclude()) {
            return false;
        }
        cursor.set(cx, WorldProviderOuter.MAZE_LEVEL + 2, cz);
        // TC GenPortal: blockEldritch meta 3 (cap) sits under the portal. It has noOcclusion(),
        // so a plain canOcclude() check would reject a perfectly valid arrival room.
        BlockState underPortal = level.getBlockState(cursor);
        if (!underPortal.is(AuraBlocks.ELDRITCH_CAP.get()) && !underPortal.canOcclude()) {
            return false;
        }
        return isPortal(level, TeleporterArcaneresearch.arrivalPortalSlot());
    }

    public static BlockPos findRoomSpawn(ServerLevel level) {
        if (level == null) {
            return null;
        }
        BlockPos slot = TeleporterArcaneresearch.arrivalPortalSlot();
        // TC GenPortal: walkable floor block is at MAZE_LEVEL+1; player feet at MAZE_LEVEL+2.
        int feetY = WorldProviderOuter.MAZE_LEVEL + 2;
        int floorY = WorldProviderOuter.MAZE_LEVEL + 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int fx = slot.getX() + dx;
                int fz = slot.getZ() + dz;
                try {
                    cursor.set(fx, feetY, fz);
                    if (!level.getBlockState(cursor).isAir()) {
                        continue;
                    }
                    cursor.set(fx, feetY + 1, fz);
                    if (!level.getBlockState(cursor).isAir()) {
                        continue;
                    }
                    cursor.set(fx, floorY, fz);
                    if (!level.getBlockState(cursor).canOcclude()) {
                        continue;
                    }
                    if (!hasCeiling(level, fx, feetY, fz, cursor)) {
                        continue;
                    }
                } catch (Exception ignored) {
                    continue;
                }
                double dist = dx * dx + dz * dz;
                if (dist < bestDist) {
                    bestDist = dist;
                    best = new BlockPos(fx, feetY, fz);
                }
            }
        }
        if (best != null) {
            LOGGER.info("[Arcaneresearch] room spawn at {}", best);
        }
        return best;
    }

    public static boolean hasCeiling(ServerLevel level, BlockPos feet) {
        if (level == null || feet == null) {
            return false;
        }
        return hasCeiling(level, feet.getX(), feet.getY(), feet.getZ(),
                new BlockPos.MutableBlockPos());
    }

    private static boolean hasCeiling(ServerLevel level, int fx, int fy, int fz,
                                      BlockPos.MutableBlockPos cursor) {
        for (int dy = 2; dy <= 12; dy++) {
            cursor.set(fx, fy + dy, fz);
            if (level.getBlockState(cursor).canOcclude()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPortal(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        var portal = AuraBlocks.ELDRITCH_PORTAL.get();
        try {
            return level.getBlockState(pos).is(portal);
        } catch (Exception e) {
            return false;
        }
    }

    private static BlockPos fallbackPad(ServerLevel level) {
        BlockPos at = TeleporterArcaneresearch.arrival().offset(2, 0, 0);
        if (level == null) {
            return at;
        }
        try {
            BlockState pad = StructureHelper.state("arcaneresearch:eldritch_stone_tile");
            StructureHelper.set(level, at.below(), pad);
            StructureHelper.set(level, at, Blocks.AIR.defaultBlockState());
            StructureHelper.set(level, at.above(), Blocks.AIR.defaultBlockState());
        } catch (Exception ignored) {
        }
        return at;
    }
}