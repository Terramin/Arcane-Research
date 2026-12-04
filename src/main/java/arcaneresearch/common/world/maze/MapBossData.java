package arcaneresearch.common.world.maze;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.MapBossData}.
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
