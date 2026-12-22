package arcaneresearch.common.world.aura;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.config.ModConfig;
@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class AuraChunkHandler {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.AURA);

    @SubscribeEvent
    public static void onChunkDataLoad(ChunkDataEvent.Load event) {
        if (event.getLevel() == null || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        ChunkPos chunkPos = chunk.getPos();

        // 1.20.1 stored aura in the chunk NBT; it is captured from the raw tag before 26.4 parsing drops it.
        // Consume unconditionally so a chunk reloaded before its first save does not leak a pending entry.
        AuraChunkMigration.LegacyAura legacy = AuraChunkMigration.consume(dimension, chunkPos);
        AuraSavedData.ChunkAura saved = AuraSavedData.get(level).get(chunkPos);
        if (saved != null) {
            AuraHandler.addAuraChunk(dimension, chunk, saved.base(), saved.vis(), saved.flux());
            return;
        }
        if (legacy != null) {
            AuraSavedData.get(level).put(chunkPos, legacy.base(), legacy.vis(), legacy.flux());
            AuraHandler.addAuraChunk(dimension, chunk, legacy.base(), legacy.vis(), legacy.flux());
        }
    }
    @SubscribeEvent
    public static void onChunkDataSave(ChunkDataEvent.Save event) {
        if (event.getLevel() == null || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        ChunkPos chunkPos = event.getChunk().getPos();
        AuraChunk auraChunk = AuraHandler.getAuraChunk(dimension, chunkPos.x(), chunkPos.z());
        if (auraChunk == null) {
            return;
        }
        AuraSavedData.get(level).put(chunkPos,
                auraChunk.getBase(), auraChunk.getVis(), auraChunk.getFlux());
    }
    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() == null || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        if (!ModConfig.generateAura) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        ChunkPos chunkPos = chunk.getPos();
        AuraChunk existingAura = AuraHandler.getAuraChunk(dimension, chunkPos.x(), chunkPos.z());
        if (existingAura != null && existingAura.getBase() > 0) {
            return;
        }
        generateChunkAura(level, chunk);
    }
    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() == null || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        ChunkPos chunkPos = event.getChunk().getPos();
        AuraHandler.removeAuraChunk(dimension, chunkPos.x(), chunkPos.z());
    }
    private static void generateChunkAura(ServerLevel level, LevelChunk chunk) {
        RandomSource random = level.getRandom();
        AuraHandler.generateAura(chunk, random);
        ResourceKey<Level> dimension = level.dimension();
        ChunkPos chunkPos = chunk.getPos();
        if (!AuraHandler.dirtyChunks.containsKey(dimension)) {
            AuraHandler.dirtyChunks.put(dimension, new java.util.concurrent.CopyOnWriteArrayList<>());
        }
        AuraHandler.dirtyChunks.get(dimension).add(chunkPos);
    }
}
