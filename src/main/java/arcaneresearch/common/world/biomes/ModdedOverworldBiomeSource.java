package arcaneresearch.common.world.biomes;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.NoiseBiomeResolver;

public class ModdedOverworldBiomeSource extends BiomeSource {
    public static final MapCodec<ModdedOverworldBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryOps.retrieveGetter(Registries.BIOME)
    ).apply(i, ModdedOverworldBiomeSource::new));

    private final MultiNoiseBiomeSource delegate;

    private ModdedOverworldBiomeSource(HolderGetter<Biome> biomes) {
        this.delegate = MultiNoiseBiomeSource.createFromList(createParameters(biomes));
    }

    private static Climate.ParameterList<Holder<Biome>> createParameters(HolderGetter<Biome> biomes) {
        List<Pair<Climate.ParameterPoint, Holder<Biome>>> values = new ArrayList<>();
        Climate.ParameterList<ResourceKey<Biome>> preset = MultiNoiseBiomeSourceParameterList.knownPresets()
                .get(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD);
        for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> entry : preset.values()) {
            values.add(Pair.of(entry.getFirst(), biomes.getOrThrow(entry.getSecond())));
        }
        values.add(arcaneresearch$entry(biomes, "magical_forest", -0.45F, 0.55F, -0.35F, 1.0F, -0.11F, 1.0F, -1.0F, 1.0F, -1.0F, 0.05F));
        values.add(arcaneresearch$entry(biomes, "eerie", -0.45F, 0.55F, -0.35F, 1.0F, -0.11F, 1.0F, -1.0F, 0.55F, 0.05F, 0.4F));
        values.add(arcaneresearch$entry(biomes, "eldritch", -0.45F, 0.2F, -0.1F, 1.0F, 0.03F, 1.0F, -0.78F, 1.0F, 0.4F, 0.93333334F));
        return new Climate.ParameterList<>(values);
    }

    private static Pair<Climate.ParameterPoint, Holder<Biome>> arcaneresearch$entry(HolderGetter<Biome> biomes, String name,
            float temperatureMin, float temperatureMax, float humidityMin, float humidityMax,
            float continentalnessMin, float continentalnessMax, float erosionMin, float erosionMax,
            float weirdnessMin, float weirdnessMax) {
        Climate.ParameterPoint point = Climate.parameters(
                Climate.Parameter.span(temperatureMin, temperatureMax),
                Climate.Parameter.span(humidityMin, humidityMax),
                Climate.Parameter.span(continentalnessMin, continentalnessMax),
                Climate.Parameter.span(erosionMin, erosionMax),
                Climate.Parameter.span(0.0F, 0.0F),
                Climate.Parameter.span(weirdnessMin, weirdnessMax),
                0.0F);
        return Pair.of(point, biomes.getOrThrow(ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("arcaneresearch", name))));
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.delegate.possibleBiomes().stream();
    }

    @Override
    public NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
        return this.delegate.createResolver(sampler);
    }

    @Override
    public NoiseBiomeResolver createResolverForChunk(Climate.Sampler sampler, int minQuartX, int minQuartY, int minQuartZ,
            int quartSizeX, int quartSizeY, int quartSizeZ) {
        return this.delegate.createResolverForChunk(sampler, minQuartX, minQuartY, minQuartZ, quartSizeX, quartSizeY, quartSizeZ);
    }
}
