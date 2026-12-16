package arcaneresearch.common.world.maze;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;







@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class MazeChunkRepair {
     
    private static final int REPAIR_INTERVAL_TICKS = 10;
    private static final ArrayDeque<Room> QUEUE = new ArrayDeque<>();
    private static final Set<CellLoc> QUEUED = new HashSet<>();
    private static int cooldown;

    private record Room(ServerLevel level, int cx, int cz) {
    }

    private MazeChunkRepair() {
    }



    public static void queue(ServerLevel level, int cx, int cz) {
        if (level == null || !MazeFeature.DIMENSION.equals(level.dimension())) {
            return;
        }
        if (MazeHandler.get(new CellLoc(cx, cz)) == null) {
            return;
        }
        synchronized (QUEUE) {
            CellLoc loc = new CellLoc(cx, cz);
            if (QUEUED.add(loc)) {
                QUEUE.add(new Room(level, cx, cz));
            }
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        ChunkPos pos = chunk.getPos();
        queue(level, pos.x(), pos.z());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        Room room;
        synchronized (QUEUE) {
            room = QUEUE.poll();
            if (room != null) {
                QUEUED.remove(new CellLoc(room.cx, room.cz));
            }
        }
        if (room == null) {
            return;
        }
        cooldown = REPAIR_INTERVAL_TICKS;
        if (!room.level.getChunkSource().hasChunk(room.cx, room.cz)) {
            return;
        }
        if (!MazeArrival.isRoomMissing(room.level, room.cx, room.cz)) {
            return;
        }
        try {


            RandomSource random = RandomSource.create(
                    room.level.getSeed() ^ (room.cx * 374761393L) ^ (room.cz * 668265263L));
            MazeHandler.generateEldritch(room.level, random, room.cx, room.cz);
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Maze room repair failed at {},{}", room.cx, room.cz, e);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        synchronized (QUEUE) {
            QUEUE.clear();
            QUEUED.clear();
            cooldown = 0;
        }
    }
}
