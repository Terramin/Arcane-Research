package arcaneresearch.common.world.aura;

import arcaneresearch.Arcaneresearch;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;









public final class AuraSavedData extends SavedData {

    public record ChunkAura(short base, float vis, float flux) {
    }

    private static final String TAG_CHUNKS = "Chunks";
    private static final String TAG_X = "x";
    private static final String TAG_Z = "z";
    private static final String TAG_BASE = "base";
    private static final String TAG_VIS = "vis";
    private static final String TAG_FLUX = "flux";

    public static final Codec<AuraSavedData> CODEC = CompoundTag.CODEC
            .xmap(AuraSavedData::fromTag, AuraSavedData::toTag);
    public static final SavedDataType<AuraSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "aura"),
            AuraSavedData::new, CODEC, DataFixTypes.SAVED_DATA_MAP_DATA);

    private final Map<Long, ChunkAura> chunks = new HashMap<>();

    public AuraSavedData() {
    }

    public static AuraSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public ChunkAura get(ChunkPos pos) {
        return chunks.get(pos.pack());
    }

    public void put(ChunkPos pos, short base, float vis, float flux) {
        ChunkAura next = new ChunkAura(base, vis, flux);
        if (!next.equals(chunks.get(pos.pack()))) {
            chunks.put(pos.pack(), next);
            setDirty();
        }
    }

    private static AuraSavedData fromTag(CompoundTag tag) {
        AuraSavedData data = new AuraSavedData();
        ListTag list = tag.getListOrEmpty(TAG_CHUNKS);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            ChunkPos pos = new ChunkPos(entry.getIntOr(TAG_X, 0), entry.getIntOr(TAG_Z, 0));
            data.chunks.put(pos.pack(), new ChunkAura(
                    entry.getShortOr(TAG_BASE, (short) 0),
                    entry.getFloatOr(TAG_VIS, 0.0f),
                    entry.getFloatOr(TAG_FLUX, 0.0f)));
        }
        return data;
    }

    private CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (Map.Entry<Long, ChunkAura> entry : chunks.entrySet()) {
            CompoundTag chunkTag = new CompoundTag();
            chunkTag.putInt(TAG_X, ChunkPos.getX(entry.getKey()));
            chunkTag.putInt(TAG_Z, ChunkPos.getZ(entry.getKey()));
            chunkTag.putShort(TAG_BASE, entry.getValue().base());
            chunkTag.putFloat(TAG_VIS, entry.getValue().vis());
            chunkTag.putFloat(TAG_FLUX, entry.getValue().flux());
            list.add(chunkTag);
        }
        tag.put(TAG_CHUNKS, list);
        return tag;
    }
}
