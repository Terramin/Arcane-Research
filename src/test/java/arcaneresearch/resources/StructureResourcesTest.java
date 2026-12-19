package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.testutil.TestGame;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ресурсы структур: JSON, template pool, NBT-шаблоны и лут")
class StructureResourcesTest {

    private static final String WORLDGEN = "data/arcaneresearch/worldgen";
    private static final String STRUCTURES = "data/arcaneresearch/structure";
    private static final String LOOT_TABLES = "data/arcaneresearch/loot_table";

    private static final Set<String> STRUCTURE_TYPES = Set.of(
            "arcaneresearch:feature", "arcaneresearch:pool");

    @Test
    void structureJsonMatchesItsCodecFields() {
        Map<String, String> types = new TreeMap<>();
        List<String> problems = new ArrayList<>();

        for (Path file : ResourceFiles.jsonFilesIn(WORLDGEN + "/structure")) {
            String name = stem(file);
            JsonObject structure = ResourceFiles.readJson(file).getAsJsonObject();
            String type = string(structure, "type");
            types.put(name, type);
            if (type == null || !STRUCTURE_TYPES.contains(type)) {
                problems.add(name + ": unknown type " + type);
                continue;
            }
            if (!structure.has("biomes")) {
                problems.add(name + ": no biomes");
            } else {
                checkBiomes(name, structure.get("biomes"), problems);
            }
            require(structure, "step", problems, name);
            require(structure, "terrain_adaptation", problems, name);
            if (structure.has("spawn_overrides") && !structure.get("spawn_overrides").isJsonObject()) {
                problems.add(name + ": spawn_overrides is not an object");
            }
            if ("arcaneresearch:feature".equals(type)) {
                String feature = string(structure, "feature");
                if (feature == null) {
                    problems.add(name + ": no feature");
                } else if (feature.startsWith("arcaneresearch:")
                        && !ResourceFiles.exists(WORLDGEN + "/placed_feature/"
                        + feature.substring(feature.indexOf(':') + 1) + ".json")) {
                    problems.add(name + ": missing placed feature " + feature);
                }
                for (String key : List.of("box_half_width", "box_height_up", "box_height_down")) {
                    if (intValue(structure, key) == null) {
                        problems.add(name + ": no " + key);
                    }
                }
            } else {
                String pool = string(structure, "start_pool");
                if (pool == null) {
                    problems.add(name + ": no start_pool");
                } else if (!ResourceFiles.exists(WORLDGEN + "/template_pool/"
                        + pool.substring(pool.indexOf(':') + 1) + ".json")) {
                    problems.add(name + ": missing template pool " + pool);
                }
                for (String key : List.of("size", "y_offset", "flat_radius", "flat_variance", "min_y", "max_y")) {
                    if (intValue(structure, key) == null) {
                        problems.add(name + ": no " + key);
                    }
                }
                Integer size = intValue(structure, "size");
                if (size != null && (size < 1 || size > 7)) {
                    problems.add(name + ": size out of range " + size);
                }
                Integer minY = intValue(structure, "min_y");
                Integer maxY = intValue(structure, "max_y");
                if (minY != null && maxY != null && minY >= maxY) {
                    problems.add(name + ": min_y >= max_y");
                }
            }
        }

        assertEquals(9, types.size(), "structure files: " + types);
        assertTrue(problems.isEmpty(), "broken structure json: " + problems);
    }

    @Test
    void everyStructureBelongsToExactlyOneStructureSet() {
        Map<String, Integer> references = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();

        for (Path file : ResourceFiles.jsonFilesIn(WORLDGEN + "/structure_set")) {
            String name = stem(file);
            JsonObject set = ResourceFiles.readJson(file).getAsJsonObject();
            JsonObject placement = set.getAsJsonObject("placement");
            if (placement == null) {
                problems.add(name + ": no placement");
                continue;
            }
            if (!"minecraft:random_spread".equals(string(placement, "type"))) {
                problems.add(name + ": unexpected placement " + string(placement, "type"));
            }
            Integer spacing = intValue(placement, "spacing");
            Integer separation = intValue(placement, "separation");
            if (spacing == null || separation == null || intValue(placement, "salt") == null) {
                problems.add(name + ": incomplete random_spread placement");
            } else if (spacing <= separation || separation < 0) {
                problems.add(name + ": spacing " + spacing + " <= separation " + separation);
            }
            JsonArray structures = set.getAsJsonArray("structures");
            if (structures == null || structures.isEmpty()) {
                problems.add(name + ": no structures");
                continue;
            }
            for (JsonElement element : structures) {
                String id = string(element.getAsJsonObject(), "structure");
                if (id == null) {
                    problems.add(name + ": structure entry without id");
                    continue;
                }
                references.merge(id, 1, Integer::sum);
                if (id.startsWith("arcaneresearch:")
                        && !ResourceFiles.exists(WORLDGEN + "/structure/"
                        + id.substring(id.indexOf(':') + 1) + ".json")) {
                    problems.add(name + ": missing structure " + id);
                }
            }
        }

        for (String structure : structureIds()) {
            int count = references.getOrDefault("arcaneresearch:" + structure, 0);
            if (count != 1) {
                problems.add(structure + ": referenced " + count + " times");
            }
        }
        assertTrue(problems.isEmpty(), "broken structure sets: " + problems);
    }

    @Test
    void templatePoolsResolveToExistingTemplates() {
        List<String> problems = new ArrayList<>();
        int elements = 0;

        for (Path file : ResourceFiles.jsonFilesIn(WORLDGEN + "/template_pool")) {
            String name = stem(file);
            JsonObject pool = ResourceFiles.readJson(file).getAsJsonObject();
            assertEquals("arcaneresearch:" + name, string(pool, "name"), name + ": pool name");
            if (string(pool, "fallback") == null) {
                problems.add(name + ": no fallback");
            }
            JsonArray list = pool.getAsJsonArray("elements");
            if (list == null || list.isEmpty()) {
                problems.add(name + ": no elements");
                continue;
            }
            for (JsonElement entry : list) {
                JsonObject element = entry.getAsJsonObject().getAsJsonObject("element");
                elements++;
                String location = string(element, "location");
                if (location == null) {
                    problems.add(name + ": element without location");
                } else if (!ResourceFiles.exists(STRUCTURES + "/"
                        + location.substring(location.indexOf(':') + 1) + ".nbt")) {
                    problems.add(name + ": missing template " + location);
                }
                if (string(element, "element_type") == null) {
                    problems.add(name + ": element without element_type");
                }
                if (string(element, "projection") == null) {
                    problems.add(name + ": element without projection");
                }
            }
        }

        assertEquals(1, elements, "template pool elements");
        assertTrue(problems.isEmpty(), "broken template pools: " + problems);
    }

    @Test
    void structureTemplatesAreLoadable() {
        TestGame.ensureBootstrapped();
        List<String> problems = new ArrayList<>();
        int templates = 0;

        for (Path file : files(STRUCTURES, ".nbt")) {
            templates++;
            String name = ResourceFiles.relative(file);
            CompoundTag tag;
            try (InputStream in = Files.newInputStream(file)) {
                tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            } catch (Exception e) {
                problems.add(name + ": cannot read NBT " + e);
                continue;
            }

            ListTag size = tag.getListOrEmpty("size");
            if (size.size() != 3 || size.getIntOr(0, 0) <= 0 || size.getIntOr(1, 0) <= 0 || size.getIntOr(2, 0) <= 0) {
                problems.add(name + ": invalid size " + size);
            }
            ListTag palette = tag.getListOrEmpty("palette");
            if (palette.isEmpty()) {
                problems.add(name + ": empty palette");
                continue;
            }
            for (int i = 0; i < palette.size(); i++) {
                String blockId = palette.getCompoundOrEmpty(i).getStringOr("Name", "");
                Identifier loc = Identifier.tryParse(blockId);
                if (loc == null) {
                    problems.add(name + ": palette " + i + " has invalid block id " + blockId);
                } else if ("minecraft".equals(loc.getNamespace())
                        && (BuiltInRegistries.BLOCK.getValue(loc) == null
                        || (BuiltInRegistries.BLOCK.getValue(loc) == net.minecraft.world.level.block.Blocks.AIR
                        && !"air".equals(loc.getPath())))) {
                    problems.add(name + ": palette " + i + " has unknown block " + blockId);
                }
            }

            ListTag blocks = tag.getListOrEmpty("blocks");
            if (blocks.isEmpty()) {
                problems.add(name + ": no blocks");
            }
            for (int i = 0; i < blocks.size(); i++) {
                CompoundTag block = blocks.getCompoundOrEmpty(i);
                int state = block.getIntOr("state", -1);
                if (state < 0 || state >= palette.size()) {
                    problems.add(name + ": block " + i + " has palette index " + state);
                }
                CompoundTag nbt = block.getCompoundOrEmpty("nbt");
                String entityId = nbt.getStringOr("id", "");
                if (!entityId.isEmpty()) {
                    Identifier loc = Identifier.tryParse(entityId);
                    if (loc == null) {
                        problems.add(name + ": invalid block entity id " + entityId);
                    } else if ("minecraft".equals(loc.getNamespace())
                            && BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(loc) == null) {
                        problems.add(name + ": unknown block entity " + entityId);
                    }
                }
                String loot = nbt.getStringOr("LootTable", "");
                if (loot.startsWith("arcaneresearch:")
                        && !ResourceFiles.exists(LOOT_TABLES + "/"
                        + loot.substring(loot.indexOf(':') + 1) + ".json")) {
                    problems.add(name + ": missing loot table " + loot);
                }
            }
        }

        assertEquals(3, templates, "structure templates");
        assertTrue(problems.isEmpty(), "broken structure templates: " + problems);
    }

    @Test
    void arcaneresearchLootTablesParseAndReferenceKnownItems() {
        TestGame.ensureBootstrapped();
        List<String> problems = new ArrayList<>();
        int tables = 0;

        for (Path file : ResourceFiles.jsonFilesIn(LOOT_TABLES)) {
            tables++;
            JsonObject table = ResourceFiles.readJson(file).getAsJsonObject();
            if (string(table, "type") == null) {
                problems.add(ResourceFiles.relative(file) + ": no type");
            }
            if (!table.has("pools")) {
                problems.add(ResourceFiles.relative(file) + ": no pools");
            }
            collectUnknownItems(table, BuiltInRegistries.ITEM.keySet().stream()
                    .map(Identifier::toString).collect(java.util.stream.Collectors.toSet()),
                    ResourceFiles.relative(file), problems);
        }

        assertTrue(tables > 200, "unexpectedly few loot tables: " + tables);
        assertTrue(problems.isEmpty(), "broken loot tables: " + problems);
    }

    private static void collectUnknownItems(JsonElement element, Set<String> items,
                                            String owner, List<String> problems) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectUnknownItems(child, items, owner, problems);
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        String name = string(object, "name");
        if (name != null && name.startsWith("minecraft:") && !items.contains(name)) {
            problems.add(owner + ": unknown item " + name);
        }
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (!"name".equals(entry.getKey())) {
                collectUnknownItems(entry.getValue(), items, owner, problems);
            }
        }
    }

    private static void checkBiomes(String owner, JsonElement biomes, List<String> problems) {
        if (biomes.isJsonArray()) {
            for (JsonElement entry : biomes.getAsJsonArray()) {
                checkBiome(owner, entry.getAsString(), problems);
            }
        } else {
            checkBiome(owner, biomes.getAsString(), problems);
        }
    }

    private static void checkBiome(String owner, String biome, List<String> problems) {
        if (biome.startsWith("#arcaneresearch:")) {
            String path = biome.substring("#arcaneresearch:".length());
            if (!ResourceFiles.exists("data/arcaneresearch/tags/worldgen/biome/" + path + ".json")) {
                problems.add(owner + ": missing biome tag " + biome);
            }
        } else if (biome.startsWith("arcaneresearch:")) {
            String path = biome.substring("arcaneresearch:".length());
            if (!ResourceFiles.exists(WORLDGEN + "/biome/" + path + ".json")) {
                problems.add(owner + ": missing biome " + biome);
            }
        }
    }

    private static List<String> structureIds() {
        TreeSet<String> ids = new TreeSet<>();
        for (Path file : ResourceFiles.jsonFilesIn(WORLDGEN + "/structure")) {
            ids.add(stem(file));
        }
        return List.copyOf(ids);
    }

    private static List<Path> files(String directory, String suffix) {
        try (var paths = Files.list(ResourceFiles.file(directory))) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(suffix))
                    .sorted()
                    .toList();
        } catch (Exception e) {
            throw new AssertionError("Cannot list " + directory, e);
        }
    }

    private static String stem(Path file) {
        String name = file.getFileName().toString();
        return name.substring(0, name.lastIndexOf('.'));
    }

    private static void require(JsonObject object, String key, List<String> problems, String owner) {
        if (!object.has(key)) {
            problems.add(owner + ": no " + key);
        }
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }

    private static Integer intValue(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                ? value.getAsInt() : null;
    }
}
