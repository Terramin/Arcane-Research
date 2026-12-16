package arcaneresearch.common.wards;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import arcaneresearch.Arcaneresearch;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;






public final class WardStorage extends SavedData {
    public static final Codec<WardStorage> CODEC = CompoundTag.CODEC
            .xmap(WardStorage::load, WardStorage::saveToTag);
    public static final SavedDataType<WardStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "wards"),
            WardStorage::new, CODEC, DataFixTypes.SAVED_DATA_MAP_DATA);

    private final Map<BlockPos, WardEntry> wards = new HashMap<>();

    public WardStorage() {
    }

    public static WardStorage load(CompoundTag tag) {
        WardStorage storage = new WardStorage();
        storage.wards.putAll(WardData.deserialize(tag));
        return storage;
    }

    private CompoundTag saveToTag() {
        CompoundTag tag = new CompoundTag();
        tag.put(WardData.TAG_WARDS, WardData.serialize(wards).getListOrEmpty(WardData.TAG_WARDS));
        return tag;
    }

    public boolean isWarded(BlockPos pos) {
        return wards.containsKey(pos);
    }

    public WardEntry get(BlockPos pos) {
        return wards.get(pos);
    }

    public Map<BlockPos, WardEntry> entries() {
        return Collections.unmodifiableMap(wards);
    }

    public boolean add(BlockPos pos, Player player) {
        UUID uuid = player == null ? null : player.getUUID();
        if (!WardData.canAdd(wards, pos, uuid)) {
            return false;
        }
        WardEntry previous = wards.put(pos, new WardEntry(uuid,
                player == null ? "" : player.getGameProfile().name()));
        if (previous == null || !previous.equals(wards.get(pos))) {
            setDirty();
            return true;
        }
        return false;
    }

    public boolean remove(BlockPos pos, Player player) {
        UUID uuid = player == null ? null : player.getUUID();
        if (!WardData.canRemove(wards, pos, uuid)) {
            return false;
        }
        wards.remove(pos);
        setDirty();
        return true;
    }

     
    public boolean forceRemove(BlockPos pos) {
        if (wards.remove(pos) != null) {
            setDirty();
            return true;
        }
        return false;
    }

}
