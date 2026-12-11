package arcaneresearch.common.world.maze;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.LevelResource;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MazeHandler {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.WORLD);

    public static ConcurrentHashMap<CellLoc, Short> labyrinth = new ConcurrentHashMap<>();

    /**
     * Set only after the maze is fully generated (or loaded). Vanilla generates chunks on
     * several worker threads, so a volatile flag lets the common case skip the lock that
     * used to serialize every maze chunk.
     */
    private static volatile boolean GENERATED = false;

    private MazeHandler() {
    }

    public static boolean isGenerated() {
        return GENERATED;
    }

    public static void markGenerated() {
        GENERATED = true;
    }

    private static ConcurrentHashMap<CellLoc, Short> map() {
        ConcurrentHashMap<CellLoc, Short> m = labyrinth;
        if (m == null) {
            m = new ConcurrentHashMap<>();
            labyrinth = m;
        }
        return m;
    }

    public static void put(CellLoc key, Cell cell) {
        if (key == null || cell == null) {
            return;
        }
        map().put(key, cell.pack());
    }

    public static void putRaw(CellLoc key, short cell) {
        if (key == null) {
            return;
        }
        map().put(key, cell);
    }

    public static Cell get(CellLoc key) {
        if (key == null) {
            return null;
        }
        Short value = map().get(key);
        return value == null ? null : new Cell(value);
    }

    public static short getRaw(CellLoc key) {
        if (key == null) {
            return 0;
        }
        Short value = map().get(key);
        return value == null ? 0 : value;
    }

    public static void remove(CellLoc key) {
        if (key == null) {
            return;
        }
        map().remove(key);
    }

    public static void clear() {
        map().clear();
        GENERATED = false;
    }

    private static void readNBT(CompoundTag nbt) {
        if (nbt == null) {
            return;
        }
        ListTag tagList = nbt.getList("cells", Tag.TAG_COMPOUND);
        for (int a = 0; a < tagList.size(); a++) {
            CompoundTag cell = tagList.getCompound(a);
            putRaw(new CellLoc(cell.getInt("x"), cell.getInt("z")), cell.getShort("cell"));
        }
    }

    private static CompoundTag writeNBT() {
        CompoundTag nbt = new CompoundTag();
        ListTag tagList = new ListTag();
        for (Map.Entry<CellLoc, Short> entry : map().entrySet()) {
            CellLoc loc = entry.getKey();
            Short value = entry.getValue();
            if (loc == null || value == null || value <= 0) {
                continue;
            }
            CompoundTag cell = new CompoundTag();
            cell.putInt("x", loc.x);
            cell.putInt("z", loc.z);
            cell.putShort("cell", value);
            tagList.add(cell);
        }
        nbt.put("cells", tagList);
        return nbt;
    }

    private static File mazeFile(ServerLevel level) {
        if (level == null) {
            return null;
        }
        return level.getServer().getWorldPath(LevelResource.ROOT)
                .resolve("labyrinth.dat").toFile();
    }

    public static void loadMaze(ServerLevel level) {
        if (level == null) {
            return;
        }
        clear();
        File file = mazeFile(level);
        if (file != null && file.exists()) {
            try {
                CompoundTag root = NbtIo.readCompressed(file);
                if (root != null && root.contains("Data", Tag.TAG_COMPOUND)) {
                    readNBT(root.getCompound("Data"));
                }
                return;
            } catch (Exception e) {
                LOGGER.warn("Failed to load labyrinth data, trying backup", e);
            }
        }
        File old = (file == null) ? null : new File(file.getParentFile(), "labyrinth.dat_old");
        if (old != null && old.exists()) {
            try {
                CompoundTag root = NbtIo.readCompressed(old);
                if (root != null && root.contains("Data", Tag.TAG_COMPOUND)) {
                    readNBT(root.getCompound("Data"));
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to load labyrinth backup data", e);
            }
        }
    }

    public static void saveMaze(ServerLevel level) {
        if (level == null) {
            return;
        }
        try {
            File file = mazeFile(level);
            if (file == null) return;
            File parent = file.getParentFile();
            File fileNew = new File(parent, "labyrinth.dat_new");
            File fileOld = new File(parent, "labyrinth.dat_old");

            CompoundTag root = new CompoundTag();
            root.put("Data", writeNBT());
            NbtIo.writeCompressed(root, fileNew);

            if (fileOld.exists()) fileOld.delete();
            if (file.exists()) file.renameTo(fileOld);
            if (file.exists()) file.delete();
            fileNew.renameTo(file);
            if (fileNew.exists()) fileNew.delete();
        } catch (Exception e) {
            LOGGER.warn("Failed to save labyrinth data", e);
        }
    }

    public static boolean mazesInRange(int chunkX, int chunkZ, int w, int h) {
        ConcurrentHashMap<CellLoc, Short> m = map();
        for (int x = -w; x <= w; x++) {
            for (int z = -h; z <= h; z++) {
                if (m.get(new CellLoc(chunkX + x, chunkZ + z)) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void generateEldritch(LevelAccessor level, RandomSource random, int cx, int cz) {
        if (level == null || random == null) {
            return;
        }
        Cell cell = get(new CellLoc(cx, cz));
        if (cell == null) {
            return;
        }
        Cell effective = normalizeConnections(cell, cx, cz);
        GenCommon.clearPendingDecorations();
        MazeRooms.build(level, random, cx, cz, MazeFeature.FLOOR_Y, effective);
        GenCommon.processDecorations(level, random);
        GenCommon.settleEldritchNothing(level, cx, cz);
    }

    private static Cell normalizeConnections(Cell cell, int cx, int cz) {
        Cell n = new Cell(cell.pack());
        if (n.north && !isOpen(get(new CellLoc(cx, cz - 1)), net.minecraft.core.Direction.SOUTH)) n.north = false;
        if (n.south && !isOpen(get(new CellLoc(cx, cz + 1)), net.minecraft.core.Direction.NORTH)) n.south = false;
        if (n.east && !isOpen(get(new CellLoc(cx + 1, cz)), net.minecraft.core.Direction.WEST)) n.east = false;
        if (n.west && !isOpen(get(new CellLoc(cx - 1, cz)), net.minecraft.core.Direction.EAST)) n.west = false;
        return n;
    }

    private static boolean isOpen(Cell neighbor, net.minecraft.core.Direction towardCurrent) {
        if (neighbor == null) return false;
        return switch (towardCurrent) {
            case NORTH -> neighbor.north;
            case SOUTH -> neighbor.south;
            case EAST -> neighbor.east;
            case WEST -> neighbor.west;
            default -> false;
        };
    }
}