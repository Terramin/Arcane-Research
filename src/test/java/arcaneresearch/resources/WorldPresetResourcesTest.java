package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Генерация мира: пресеты мира используют ModdedOverworldBiomeSource")
class WorldPresetResourcesTest {

    private static final String PRESETS = "data/minecraft/worldgen/world_preset";
    private static final List<String> PRESET_FILES = List.of("normal.json", "large_biomes.json", "amplified.json");

    @Test
    void everyPresetReplacesOnlyTheOverworldBiomeSource() {
        for (String preset : PRESET_FILES) {
            JsonObject dimensions = dimensions(preset);
            assertEquals("arcaneresearch:overworld", biomeSourceType(dimensions, "minecraft:overworld"), preset);
            assertEquals("minecraft:multi_noise", biomeSourceType(dimensions, "minecraft:the_nether"), preset);
            assertEquals("minecraft:the_end", biomeSourceType(dimensions, "minecraft:the_end"), preset);
            assertEquals("minecraft:nether", biomeSourcePreset(dimensions, "minecraft:the_nether"), preset);
        }
    }

    @Test
    void presetSettingsStayVanillaPerPreset() {
        assertEquals("minecraft:overworld", generatorSettings(dimensions("normal.json"), "minecraft:overworld", "normal"));
        assertEquals("minecraft:large_biomes",
                generatorSettings(dimensions("large_biomes.json"), "minecraft:overworld", "large_biomes"));
        assertEquals("minecraft:amplified",
                generatorSettings(dimensions("amplified.json"), "minecraft:overworld", "amplified"));
    }

    @Test
    void overworldBiomeSourceIsRegistered() throws IOException {
        String sources = javaSource("arcaneresearch/common/world/biomes/ModBiomeSources.java");
        assertTrue(sources.contains("BIOME_SOURCES.register("),
                "ModBiomeSources does not register a biome source codec");
        assertTrue(sources.contains("\"overworld\""),
                "ModBiomeSources does not register the codec as \"overworld\"");

        String mod = javaSource("arcaneresearch/Arcaneresearch.java");
        assertTrue(mod.contains("ModBiomeSources.BIOME_SOURCES.register("),
                "ModBiomeSources.BIOME_SOURCES is not registered in Arcaneresearch");
    }

    @Test
    void biomeSourceCodecIsASerializedMapCodec() throws IOException {
        String source = javaSource("arcaneresearch/common/world/biomes/ModdedOverworldBiomeSource.java");
        assertTrue(source.contains("MapCodec<ModdedOverworldBiomeSource> CODEC"),
                "ModdedOverworldBiomeSource does not expose a MapCodec");
        assertTrue(source.contains("codec()"),
                "ModdedOverworldBiomeSource does not override codec()");
    }

    private static JsonObject dimensions(String preset) {
        JsonObject root = ResourceFiles.readJson(PRESETS + "/" + preset).getAsJsonObject();
        JsonObject dimensions = root.getAsJsonObject("dimensions");
        assertNotNull(dimensions, preset + " has no dimensions");
        return dimensions;
    }

    private static JsonObject generator(JsonObject dimensions, String dimension) {
        JsonObject entry = dimensions.getAsJsonObject(dimension);
        assertNotNull(entry, dimension + " is missing");
        JsonObject generator = entry.getAsJsonObject("generator");
        assertNotNull(generator, dimension + " has no generator");
        return generator;
    }

    private static JsonObject biomeSource(JsonObject dimensions, String dimension) {
        JsonObject source = generator(dimensions, dimension).getAsJsonObject("biome_source");
        assertNotNull(source, dimension + " has no biome source");
        return source;
    }

    private static String biomeSourceType(JsonObject dimensions, String dimension) {
        JsonElement type = biomeSource(dimensions, dimension).get("type");
        assertNotNull(type, dimension + " biome source has no type");
        return type.getAsString();
    }

    private static String biomeSourcePreset(JsonObject dimensions, String dimension) {
        JsonElement preset = biomeSource(dimensions, dimension).get("preset");
        assertNotNull(preset, dimension + " biome source has no preset");
        return preset.getAsString();
    }

    private static String generatorSettings(JsonObject dimensions, String dimension, String preset) {
        JsonElement settings = generator(dimensions, dimension).get("settings");
        assertNotNull(settings, preset + " overworld generator has no settings");
        return settings.getAsString();
    }

    private static String javaSource(String relativePath) throws IOException {
        return Files.readString(ResourceFiles.javaRoot().resolve(relativePath), StandardCharsets.UTF_8);
    }
}
