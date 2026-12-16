package arcaneresearch.common.world.biomes;

import arcaneresearch.Arcaneresearch;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBiomeSources {
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, Arcaneresearch.MODID);
    public static final DeferredHolder<MapCodec<? extends BiomeSource>, MapCodec<ModdedOverworldBiomeSource>> OVERWORLD =
            BIOME_SOURCES.register("overworld", () -> ModdedOverworldBiomeSource.CODEC);
}
