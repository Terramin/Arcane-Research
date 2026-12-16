package arcaneresearch.common.wards;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.LevelResource;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.wards.PacketWardSync;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

 
public final class WardManager {
    private static final String DATA_NAME = "arcaneresearch_wards";
    private static final Set<ResourceKey<Level>> MIGRATED = ConcurrentHashMap.newKeySet();

    private WardManager() {
    }

    public static WardStorage get(ServerLevel level) {
        migrateLegacyData(level);
        return level.getDataStorage().computeIfAbsent(WardStorage.TYPE);
    }

     
    private static void migrateLegacyData(ServerLevel level) {

        if (!level.dimension().equals(Level.OVERWORLD) || !MIGRATED.add(level.dimension())) {
            return;
        }
        Path dataDir = level.getServer().getWorldPath(LevelResource.DATA);
        Path oldFile = dataDir.resolve(DATA_NAME + ".dat");
        Path newFile = dataDir.resolve(Arcaneresearch.MODID).resolve("wards.dat");
        if (!Files.exists(oldFile) || Files.exists(newFile)) {
            return;
        }
        try (InputStream in = Files.newInputStream(oldFile)) {
            CompoundTag tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            level.getDataStorage().set(WardStorage.TYPE, WardStorage.load(tag));
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Failed to migrate legacy ward data from {}", oldFile, e);
        }
    }

    public static boolean isWarded(LevelAccessor level, BlockPos pos) {
        if (pos == null) {
            return false;
        }
        if (level instanceof Level clientLevel && clientLevel.isClientSide()) {
            return WardClientRegistry.get(dimensionKey(clientLevel), pos) != null;
        }
        return level instanceof ServerLevel serverLevel && get(serverLevel).isWarded(pos);
    }

    public static WardEntry getEntry(Level level, BlockPos pos) {
        if (pos == null) {
            return null;
        }
        if (level.isClientSide()) {
            return WardClientRegistry.get(dimensionKey(level), pos);
        }
        return level instanceof ServerLevel serverLevel ? get(serverLevel).get(pos) : null;
    }

    public static String dimensionKey(Level level) {
        return level.dimension().identifier().toString();
    }

    public static void syncFull(ServerLevel level, ServerPlayer player) {
        java.util.Map<BlockPos, WardEntry> entries = new java.util.HashMap<>();
        for (java.util.Map.Entry<BlockPos, WardEntry> ward : get(level).entries().entrySet()) {
            WardEntry authoritative = getEntry(level, ward.getKey());
            entries.put(ward.getKey(), authoritative == null ? ward.getValue() : authoritative);
        }
        CompoundTag data = WardData.serialize(entries);
        PacketHandler.sendToPlayer(new PacketWardSync(dimensionKey(level), data), player);
    }

    public static void syncAdd(ServerLevel level, BlockPos pos, WardEntry entry) {
        PacketHandler.sendToDimension(new PacketWardSync(dimensionKey(level), pos, entry, true),
                level.dimension());
    }

    public static void syncRemove(ServerLevel level, BlockPos pos, WardEntry entry) {
        PacketHandler.sendToDimension(new PacketWardSync(dimensionKey(level), pos, entry, false),
                level.dimension());
    }
}
