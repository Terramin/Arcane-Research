package arcaneresearch.common.world.aura;
import net.minecraft.nbt.CompoundTag;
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
    private static final String TAG_ARCANERESEARCH = "arcaneresearch";
    private static final String TAG_AURA = "aura";
    private static final String TAG_BASE = "base";
    private static final String TAG_VIS = "vis";
    private static final String TAG_FLUX = "flux";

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

        AuraSavedData.ChunkAura saved = AuraSavedData.get(level).get(chunkPos);
        if (saved != null) {
            AuraHandler.addAuraChunk(dimension, chunk, saved.base(), saved.vis(), saved.flux());
            return;
        }
        CompoundTag data = event.getData().write();
        if (data.contains(TAG_ARCANERESEARCH)) {
            CompoundTag arcaneresearchData = data.getCompoundOrEmpty(TAG_ARCANERESEARCH);
            if (arcaneresearchData.contains(TAG_AURA)) {
                CompoundTag auraData = arcaneresearchData.getCompoundOrEmpty(TAG_AURA);
                short base = auraData.getShortOr(TAG_BASE, (short)0);
                float vis = auraData.getFloatOr(TAG_VIS, 0F);
                float flux = auraData.getFloatOr(TAG_FLUX, 0F);
                AuraSavedData.get(level).put(chunkPos, base, vis, flux);
                AuraHandler.addAuraChunk(dimension, chunk, base, vis, flux);
                return;
            }
        }
        if (data.contains("Arcaneresearch")) {
            CompoundTag arcaneresearchData = data.getCompoundOrEmpty("Arcaneresearch");
            if (arcaneresearchData.contains("base")) {
                short base = arcaneresearchData.getShortOr("base", (short)0);
                float vis = arcaneresearchData.contains("vis") ? arcaneresearchData.getFloatOr("vis", 0F) : 0.0f;
                float flux = arcaneresearchData.contains("flux") ? arcaneresearchData.getFloatOr("flux", 0F) : 0.0f;
                AuraSavedData.get(level).put(chunkPos, base, vis, flux);
                AuraHandler.addAuraChunk(dimension, chunk, base, vis, flux);
                return;
            }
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
