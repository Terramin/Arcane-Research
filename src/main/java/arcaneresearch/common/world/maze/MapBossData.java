package arcaneresearch.common.world.maze;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Stores the global boss counter used by eldritch maze boss encounters.
 */
public class MapBossData extends SavedData {
    public static final String DATA_NAME = "BossMapData";

    public int bossCount;

    public MapBossData() {
    }

    public MapBossData(int bossCount) {
        this.bossCount = bossCount;
    }

    public static MapBossData load(CompoundTag tag) {
        MapBossData data = new MapBossData();
        data.bossCount = tag.getInt("bossCount");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("bossCount", this.bossCount);
        return tag;
    }
}
