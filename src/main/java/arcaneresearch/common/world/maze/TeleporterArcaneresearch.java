package arcaneresearch.common.world.maze;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import arcaneresearch.common.blocks.aura.AuraBlocks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

public class TeleporterArcaneresearch {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.WORLD);

     
    private static final ExecutorService PORTAL_SEARCH_POOL = Executors.newFixedThreadPool(
            Math.max(2, Math.min(8, Runtime.getRuntime().availableProcessors())),
            r -> {
                Thread t = new Thread(r, "Arcaneresearch-Portal-Search");
                t.setDaemon(true);
                return t;
            });

    public static final int ARRIVAL_CHUNK_X = MazeFeature.SIZE / 2 + 1;
    public static final int ARRIVAL_CHUNK_Z = MazeFeature.SIZE / 2 + 1;
    public static final int NEAR_RADIUS = 16;
    private static final String ENTRY_PORTAL_KEY = "arcaneresearch.outer_entry_portal";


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

     
    public static void rememberEntryPortal(ServerPlayer player, BlockPos portalPos, ResourceKey<Level> dim) {
        if (player == null || portalPos == null || dim == null) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        CompoundTag entry = new CompoundTag();
        entry.putInt("x", portalPos.getX());
        entry.putInt("y", portalPos.getY());
        entry.putInt("z", portalPos.getZ());
        entry.putString("dim", dim.identifier().toString());
        data.put(ENTRY_PORTAL_KEY, entry);
    }

    @Nullable
    private static BlockPos entryPortalPos(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(ENTRY_PORTAL_KEY)) {
            return null;
        }
        CompoundTag entry = data.getCompoundOrEmpty(ENTRY_PORTAL_KEY);
        return new BlockPos(entry.getIntOr("x", 0), entry.getIntOr("y", 0), entry.getIntOr("z", 0));
    }

    @Nullable
    public static ResourceKey<Level> entryPortalDim(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(ENTRY_PORTAL_KEY)) {
            return null;
        }
        String id = data.getCompoundOrEmpty(ENTRY_PORTAL_KEY).getStringOr("dim", "");
        if (id.isEmpty()) {
            return null;
        }
        Identifier loc = Identifier.tryParse(id);
        return loc == null ? null : ResourceKey.create(Registries.DIMENSION, loc);
    }

    private static void forgetEntryPortal(ServerPlayer player) {
        player.getPersistentData().remove(ENTRY_PORTAL_KEY);
    }

    public static Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw) {
        if (entity == null || destWorld == null) {
            return entity;
        }
        if (!(entity instanceof ServerPlayer) || entity instanceof FakePlayer) {
            return entity;
        }

        Entity repositioned = entity;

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
        entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
        if (entity instanceof ServerPlayer sp) {
            try {
                sp.teleport(new TeleportTransition(level, new Vec3(x, y, z), Vec3.ZERO,
                        yaw, entity.getXRot(), TeleportTransition.DO_NOTHING));
            } catch (Exception e) {
                LOGGER.error("[Arcaneresearch] teleport failed", e);
            }
        } else {
            try {
                entity.snapTo(x, y, z, yaw, entity.getXRot());
            } catch (Exception ignored) {
            }
        }
    }

    private static Entity placeInOuterLands(Entity entity, ServerLevel currentWorld, ServerLevel destWorld,
                                            float yaw) {
        if (currentWorld != null) {
            LOGGER.info("[Arcaneresearch] enter {} -> outer_lands at {}",
                    currentWorld.dimension().identifier(), entity.blockPosition());
        }
        long t0 = System.nanoTime();
        BlockPos roomSpawn = MazeArrival.ensureArrivalRoom(destWorld);
        LOGGER.info("[Arcaneresearch] arrival ensured in {}ms, roomSpawn {}",
                (System.nanoTime() - t0) / 1_000_000L, roomSpawn);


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
            spawn = roomSpawn;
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
            ResourceKey<Level> entryDim = entryPortalDim(player);
            BlockPos entryPos = entryPortalPos(player);
            if (entryPos != null && (entryDim == null || entryDim.equals(destWorld.dimension()))) {
                target = entryPos;
                LOGGER.info("[Arcaneresearch] return to entry portal near {}", entryPos);
            }
            forgetEntryPortal(player);
        }
        if (target == null && entity instanceof ServerPlayer player) {
            try {
                var respawn = player.getRespawnConfig();
                if (respawn != null) {
                    target = respawn.respawnData().pos();
                }
            } catch (Exception ignored) {
            }
        }
        if (target == null) {
            target = destWorld.getRespawnData().pos();
        }


        BlockPos portal = findPortalNear(destWorld, target, 128);
        BlockPos spawn;
        if (portal != null) {
            spawn = freeSpotNearPortal(destWorld, portal);
            if (spawn == null) {
                spawn = freeSpot(destWorld, target);
            }
            LOGGER.info("[Arcaneresearch] return via portal {} -> {}", portal, spawn);
        } else {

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

        BlockPos feetBase = portal.below();

        int[][] preferred = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
        for (int[] off : preferred) {
            BlockPos feet = feetBase.offset(off[0], 0, off[1]);
            if (isSafeFeet(level, feet)) {
                return feet;
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos feet = feetBase.offset(dx, 0, dz);
                if (isSafeFeet(level, feet)) {
                    return feet;
                }
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -3; dy <= 4; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    cursor.set(portal.getX() + dx, portal.getY() + dy, portal.getZ() + dz);
                    if (isSafeFeet(level, cursor)) {
                        return cursor.immutable();
                    }
                }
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

            if (level.getBlockState(cursor).isAir()
                    && level.getBlockState(cursor.above()).isAir()
                    && level.getBlockState(cursor.below()).canOcclude()) {
                return cursor.immutable();
            }
            cursor.move(0, 1, 0);
        }

        cursor.set(pos.getX(), pos.getY(), pos.getZ());
        for (int i = 0; i < 8; i++) {
            cursor.move(0, -1, 0);
            if (isSafeFeet(level, cursor)) {
                return cursor.immutable();
            }
        }
        return pos;
    }

     
    private static final class PortalHit {
        final BlockPos pos;
        final double distSq;

        PortalHit(BlockPos pos, double distSq) {
            this.pos = pos;
            this.distSq = distSq;
        }
    }







    public static BlockPos findPortalNear(ServerLevel level, BlockPos near, int radius) {
        if (level == null || near == null) {
            return null;
        }
        Block portalBlock = AuraBlocks.ELDRITCH_PORTAL.get();
        int nx = near.getX();
        int nz = near.getZ();
        int minY = Math.max(level.getMinY(), near.getY() - 8);
        int maxY = Math.min(level.getMaxY() - 1, near.getY() + 8);
        if (minY > maxY) {
            return null;
        }

        int minCX = (nx - radius) >> 4;
        int maxCX = (nx + radius) >> 4;
        int minCZ = (nz - radius) >> 4;
        int maxCZ = (nz + radius) >> 4;
        int cxCount = maxCX - minCX + 1;
        int czCount = maxCZ - minCZ + 1;



        ChunkAccess[] chunks = new ChunkAccess[cxCount * czCount];
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                chunks[(cx - minCX) * czCount + (cz - minCZ)] =
                        level.getChunk(cx, cz, ChunkStatus.FULL, false);
            }
        }

        int threads = Math.min(PORTAL_SEARCH_POOL_threads(), 2 * radius + 1);
        List<Callable<PortalHit>> tasks = new ArrayList<>(threads);
        int span = 2 * radius + 1;
        for (int t = 0; t < threads; t++) {
            final int xStart = nx - radius + (span * t) / threads;
            final int xEnd = nx - radius + (span * (t + 1)) / threads;
            tasks.add(() -> scanPortalSlice(chunks, minCX, minCZ, cxCount, czCount,
                    portalBlock, xStart, xEnd, nz - radius, nz + radius, minY, maxY, nx, nz));
        }

        PortalHit best = null;
        try {
            List<Future<PortalHit>> futures = PORTAL_SEARCH_POOL.invokeAll(tasks);
            for (Future<PortalHit> future : futures) {
                PortalHit hit = future.get();
                if (hit != null && (best == null || hit.distSq < best.distSq)) {
                    best = hit;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            LOGGER.error("[Arcaneresearch] portal search worker failed", e.getCause());
        }
        return best == null ? null : best.pos;
    }

    private static int PORTAL_SEARCH_POOL_threads() {
        return Math.max(2, Math.min(8, Runtime.getRuntime().availableProcessors()));
    }

    private static PortalHit scanPortalSlice(ChunkAccess[] chunks, int minCX, int minCZ,
                                             int cxCount, int czCount, Block portalBlock,
                                             int xStart, int xEnd, int zStart, int zEnd,
                                             int minY, int maxY, int nx, int nz) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        PortalHit best = null;
        for (int x = xStart; x < xEnd; x++) {
            double dx = x + 0.5D - nx;
            double dx2 = dx * dx;
            int cx = x >> 4;
            for (int z = zStart; z <= zEnd; z++) {
                double dz = z + 0.5D - nz;
                double horizDist = dx2 + dz * dz;
                if (best != null && horizDist >= best.distSq) {
                    continue;
                }
                ChunkAccess chunk = chunks[(cx - minCX) * czCount + ((z >> 4) - minCZ)];
                if (chunk == null) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    cursor.set(x, y, z);
                    if (!chunk.getBlockState(cursor).is(portalBlock)) {
                        continue;
                    }
                    if (best == null || horizDist < best.distSq) {
                        best = new PortalHit(new BlockPos(x, y, z), horizDist);
                    }
                    break;
                }
            }
        }
        return best;
    }
}