package arcaneresearch.common.world.maze;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import arcaneresearch.Arcaneresearch;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;




public class MapBossData extends SavedData {
    public static final String DATA_NAME = "BossMapData";
    public static final Codec<MapBossData> CODEC = Codec.INT
            .fieldOf("bossCount")
            .xmap(MapBossData::new, data -> data.bossCount)
            .codec();
    public static final SavedDataType<MapBossData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "boss_map_data"),
            MapBossData::new, CODEC);

    private static final Set<ResourceKey<Level>> MIGRATED = ConcurrentHashMap.newKeySet();

    public int bossCount;

    public MapBossData() {
    }

    public static MapBossData get(ServerLevel level) {
        migrateLegacyData(level);
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

     
    private static void migrateLegacyData(ServerLevel level) {

        if (!MIGRATED.add(level.dimension())) {
            return;
        }
        // 1.20.1 kept saved data per dimension: <dimension>/data/BossMapData.dat
        Path dataDir = level.dimension().identifier()
                .resolveAgainst(level.getServer().getWorldPath(LevelResource.ROOT).resolve("dimensions"))
                .resolve("data");
        Path oldFile = dataDir.resolve(DATA_NAME + ".dat");
        Path newFile = dataDir.resolve(Arcaneresearch.MODID).resolve("boss_map_data.dat");
        if (!Files.exists(oldFile) || Files.exists(newFile)) {
            return;
        }
        try (InputStream in = Files.newInputStream(oldFile)) {
            CompoundTag tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            // 1.20.1 SavedDataStorage wrapped the payload: {"data": {"bossCount": n}}
            level.getDataStorage().set(TYPE, load(tag.getCompoundOrEmpty("data")));
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Failed to migrate legacy boss map data from {}", oldFile, e);
        }
    }

    public MapBossData(int bossCount) {
        this.bossCount = bossCount;
    }

    public static MapBossData load(CompoundTag tag) {
        MapBossData data = new MapBossData();
        data.bossCount = tag.getIntOr("bossCount", 0);
        return data;
    }

}
