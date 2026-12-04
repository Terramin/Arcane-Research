package arcaneresearch.common.world.maze;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ITeleporter;
import arcaneresearch.common.blocks.aura.AuraBlocks;

import java.util.function.Function;

public class TeleporterArcaneresearch implements ITeleporter {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.WORLD);

    public static final int ARRIVAL_CHUNK_X = 6;
    public static final int ARRIVAL_CHUNK_Z = 6;
    public static final int NEAR_RADIUS = 16;

    // TC GenPortal: walkable floor at y+1, portal at y+3 (y = MAZE_LEVEL).
    private static final BlockPos ARRIVAL_POS =
            new BlockPos(ARRIVAL_CHUNK_X * 16 + 8, WorldProviderOuter.MAZE_LEVEL + 2,
                    ARRIVAL_CHUNK_Z * 16 + 8);
    private static final BlockPos ARRIVAL_PORTAL_SLOT =
            new BlockPos(ARRIVAL_CHUNK_X * 16 + 8, WorldProviderOuter.MAZE_LEVEL + 3,
                    ARRIVAL_CHUNK_Z * 16 + 8);

    public static BlockPos arrival() {
        return ARRIVAL_POS;
    }

    public static BlockPos arrivalPortalSlot() {
        return ARRIVAL_PORTAL_SLOT;
    }

    public static ServerLevel dimension(MinecraftServer server) {
        if (server == null) {
            return null;
        }
        return server.getLevel(MazeFeature.DIMENSION);
    }

    @Override
    public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw,
                              Function<Boolean, Entity> repositionEntity) {
        if (entity == null || destWorld == null || repositionEntity == null) {
            return entity;
        }
        if (!(entity instanceof ServerPlayer) || entity instanceof FakePlayer) {
            return entity;
        }

        Entity repositioned;
        try {
            repositioned = repositionEntity.apply(true);
        } catch (Exception e) {
            LOGGER.error("[Arcaneresearch] repositionEntity failed", e);
            return entity;
        }
        if (repositioned == null) {
            return entity;
        }

        try {
            if (destWorld.dimension().equals(MazeFeature.DIMENSION)) {
                return placeInOuterLands(repositioned, currentWorld, destWorld, yaw);
            }
            return placeOnReturn(repositioned, destWorld, yaw);
        } catch (Exception e) {
            LOGGER.error("[Arcaneresearch] placeEntity failed, emergency platform", e);
            BlockPos at = ARRIVAL_POS.offset(2, 0, 0);
            moveTo(destWorld, repositioned, at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, yaw);
            return repositioned;
        }
    }

    private static void moveTo(ServerLevel level, Entity entity, double x, double y, double z, float yaw) {
        if (level == null || entity == null) {
            return;
        }
        try {
            entity.moveTo(x, y, z, yaw, entity.getXRot());
            entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
        } catch (Exception ignored) {
        }
        if (entity instanceof ServerPlayer sp) {
            try {
                level.getChunkSource().move(sp);
            } catch (Exception e) {
                LOGGER.error("[Arcaneresearch] chunk reticket failed", e);
            }
            try {
                sp.connection.teleport(x, y, z, yaw, entity.getXRot());
            } catch (Exception e) {
                LOGGER.error("[Arcaneresearch] client teleport sync failed", e);
            }
        }
    }

    private static Entity placeInOuterLands(Entity entity, ServerLevel currentWorld, ServerLevel destWorld,
                                            float yaw) {
        if (currentWorld != null) {
            LOGGER.info("[Arcaneresearch] enter {} -> outer_lands at {}",
                    currentWorld.dimension().location(), entity.blockPosition());
        }
        long t0 = System.nanoTime();
        BlockPos roomSpawn = MazeArrival.ensureArrivalRoom(destWorld);
        LOGGER.info("[Arcaneresearch] arrival ensured in {}ms, roomSpawn {}",
                (System.nanoTime() - t0) / 1_000_000L, roomSpawn);

        // Original-like: locate existing portal block, but place on a safe spot (no void fall).
        BlockPos portal = findPortalNear(destWorld, ARRIVAL_PORTAL_SLOT, NEAR_RADIUS);
        BlockPos spawn = null;
        if (portal != null) {
            spawn = freeSpotNearPortal(destWorld, portal);
        }
        if (spawn == null && isSafeFeet(destWorld, roomSpawn)) {
            spawn = roomSpawn;
        }
        if (spawn == null) {
            spawn = MazeArrival.findRoomSpawn(destWorld);
        }
        if (spawn == null) {
            spawn = roomSpawn; // ensureArrivalRoom already falls back to a pad
        }

        moveTo(destWorld, entity, spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, yaw);
        LOGGER.info("[Arcaneresearch] spawned at {} portal={} below={} feet={} head={}",
                spawn, portal,
                destWorld.getBlockState(spawn.below()),
                destWorld.getBlockState(spawn),
                destWorld.getBlockState(spawn.above()));
        return entity;
    }

    private static Entity placeOnReturn(Entity entity, ServerLevel destWorld, float yaw) {
        if (destWorld == null) {
            return entity;
        }
        BlockPos target = null;
        if (entity instanceof ServerPlayer player) {
            try {
                BlockPos respawn = player.getRespawnPosition();
                if (respawn != null) {
                    target = respawn.immutable();
                }
            } catch (Exception ignored) {
            }
        }
        if (target == null) {
            target = destWorld.getSharedSpawnPos();
        }

        // Original TC: search for an existing eldritch portal near destination coords.
        BlockPos portal = findPortalNear(destWorld, target, 128);
        BlockPos spawn;
        if (portal != null) {
            spawn = freeSpotNearPortal(destWorld, portal);
            if (spawn == null) {
                spawn = freeSpot(destWorld, target);
            }
            LOGGER.info("[Arcaneresearch] return via portal {} -> {}", portal, spawn);
        } else {
            // No portal found (original makePortal was no-op); keep safe fallback.
            spawn = freeSpot(destWorld, target);
            LOGGER.info("[Arcaneresearch] return to personal spawn {} (no portal)", spawn);
        }

        moveTo(destWorld, entity, spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, yaw);
        return entity;
    }

    private static BlockPos freeSpotNearPortal(ServerLevel level, BlockPos portal) {
        if (level == null || portal == null) {
            return null;
        }
        // Prefer TC-like offset (one block to side) but only if safe.
        int[][] preferred = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
        for (int[] off : preferred) {
            BlockPos feet = portal.offset(off[0], 0, off[1]);
            if (isSafeFeet(level, feet)) {
                return feet;
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos feet = portal.offset(dx, 0, dz);
                if (isSafeFeet(level, feet)) {
                    return feet;
                }
            }
        }
        // Scan vertically near portal as a last resort.
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(portal.getX(), portal.getY(), portal.getZ());
        for (int dy = -2; dy <= 4; dy++) {
            cursor.set(portal.getX() + 1, portal.getY() + dy, portal.getZ());
            if (isSafeFeet(level, cursor)) {
                return cursor.immutable();
            }
            cursor.set(portal.getX() - 1, portal.getY() + dy, portal.getZ());
            if (isSafeFeet(level, cursor)) {
                return cursor.immutable();
            }
        }
        return null;
    }

    private static boolean isSafeFeet(ServerLevel level, BlockPos feet) {
        if (level == null || feet == null) {
            return false;
        }
        try {
            if (!level.getBlockState(feet).isAir()) return false;
            if (!level.getBlockState(feet.above()).isAir()) return false;
            if (!level.getBlockState(feet.below()).canOcclude()) return false;
            // Avoid standing inside/against portal block.
            if (level.getBlockState(feet).is(AuraBlocks.ELDRITCH_PORTAL.get())) return false;
            if (level.getBlockState(feet.above()).is(AuraBlocks.ELDRITCH_PORTAL.get())) return false;
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static BlockPos freeSpot(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return pos;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(
                pos.getX(), pos.getY(), pos.getZ());
        for (int i = 0; i < 8; i++) {
            if (isSafeFeet(level, cursor)) {
                return cursor.immutable();
            }
            // accept simple 2-air space even if floor is weak? no - keep safe
            if (level.getBlockState(cursor).isAir()
                    && level.getBlockState(cursor.above()).isAir()
                    && level.getBlockState(cursor.below()).canOcclude()) {
                return cursor.immutable();
            }
            cursor.move(0, 1, 0);
        }
        // Search downward a bit (avoid falling into void if pos is floating)
        cursor.set(pos.getX(), pos.getY(), pos.getZ());
        for (int i = 0; i < 8; i++) {
            cursor.move(0, -1, 0);
            if (isSafeFeet(level, cursor)) {
                return cursor.immutable();
            }
        }
        return pos;
    }

    public static BlockPos findPortalNear(ServerLevel level, BlockPos near, int radius) {
        if (level == null || near == null) {
            return null;
        }
        Block portalBlock = AuraBlocks.ELDRITCH_PORTAL.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int nx = near.getX();
        int nz = near.getZ();
        int minY = Math.max(level.getMinBuildHeight(), near.getY() - 8);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, near.getY() + 8);
        if (minY > maxY) {
            return null;
        }
        double best = -1.0D;
        BlockPos result = null;
        for (int x = nx - radius; x <= nx + radius; x++) {
            double dx = x + 0.5D - nx;
            double dx2 = dx * dx;
            for (int z = nz - radius; z <= nz + radius; z++) {
                double dz = z + 0.5D - nz;
                double horizDist = dx2 + dz * dz;
                if (best >= 0.0D && horizDist >= best) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    cursor.set(x, y, z);
                    if (!level.getBlockState(cursor).is(portalBlock)) {
                        continue;
                    }
                    if (best < 0.0D || horizDist < best) {
                        best = horizDist;
                        result = new BlockPos(x, y, z);
                    }
                }
            }
        }
        return result;
    }
}