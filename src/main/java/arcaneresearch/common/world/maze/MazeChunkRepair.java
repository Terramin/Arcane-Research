package arcaneresearch.common.world.maze;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import arcaneresearch.Arcaneresearch;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Repairs Outer Lands maze rooms in chunks that were generated before the maze
 * structure could be placed (void worlds used to reject the structure). Chunks are
 * queued on load and rebuilt one at a time on the server thread, so existing worlds
 * heal as the player explores them instead of freezing on entry.
 */
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MazeChunkRepair {
    /** One room per half second keeps the server thread responsive while healing a world. */
    private static final int REPAIR_INTERVAL_TICKS = 10;
    private static final ArrayDeque<Room> QUEUE = new ArrayDeque<>();
    private static final Set<CellLoc> QUEUED = new HashSet<>();
    private static int cooldown;

    private record Room(ServerLevel level, int cx, int cz) {
    }

    private MazeChunkRepair() {
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!MazeFeature.DIMENSION.equals(level.dimension())) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        ChunkPos pos = chunk.getPos();
        if (MazeHandler.get(new CellLoc(pos.x, pos.z)) == null) {
            return;
        }
        synchronized (QUEUE) {
            CellLoc loc = new CellLoc(pos.x, pos.z);
            if (QUEUED.add(loc)) {
                QUEUE.add(new Room(level, pos.x, pos.z));
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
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
            MazeHandler.generateEldritch(room.level, room.level.random, room.cx, room.cz);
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
