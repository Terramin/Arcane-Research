package arcaneresearch.ingametest;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.world.structures.FeatureStructure;
import arcaneresearch.common.world.structures.PoolStructure;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

public final class StructuresGameTest {

    private static final List<String> STRUCTURES = List.of(
            "aura_node", "barrow", "big_silverwood_tree", "cultist_portal", "eldritch_altar",
            "greatwood_nest", "hilltop_stones", "maze_room", "ruined_tower");

    private static final List<String> STRUCTURE_SETS = List.of(
            "aura_nodes", "barrow", "cultist_portal", "eldritch_altar", "greatwood_nest",
            "hilltop_stones", "magical_trees", "maze_room", "ruined_tower");

    private static final List<String> TEMPLATES = List.of("mound", "tower", "eldritch_altar_structure");

    private static final int MAX_PROBLEMS = 20;

    private StructuresGameTest() {
    }

    public static void structuresAndTemplatesAreWired(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        RegistryAccess access = level.registryAccess();
        Registry<Structure> structures = access.lookupOrThrow(Registries.STRUCTURE);
        Registry<StructureSet> sets = access.lookupOrThrow(Registries.STRUCTURE_SET);
        Registry<StructureTemplatePool> pools = access.lookupOrThrow(Registries.TEMPLATE_POOL);
        List<String> problems = new ArrayList<>();

        for (String name : STRUCTURES) {
            Identifier id = id(name);
            Holder<Structure> holder = structures.get(id).orElse(null);
            if (holder == null) {
                add(problems, "structure not registered: " + id);
                continue;
            }
            Structure structure = holder.value();
            if (structure.biomes().size() == 0) {
                add(problems, "structure has no biomes: " + id);
            }
            boolean inSet = sets.listElements().anyMatch(set -> set.value().structures().stream()
                    .anyMatch(entry -> entry.structure().is(id)));
            if (!inSet) {
                add(problems, "structure is not in any structure set: " + id);
            }
            boolean knownType = structure instanceof FeatureStructure || structure instanceof PoolStructure;
            if (!knownType) {
                add(problems, "unexpected structure type: " + id);
            }
        }

        for (String name : STRUCTURE_SETS) {
            if (sets.get(id(name)).isEmpty()) {
                add(problems, "structure set not registered: " + id(name));
            }
        }

        if (pools.get(id("ruined_tower")).isEmpty()) {
            add(problems, "template pool not registered: " + id("ruined_tower"));
        }

        for (String name : TEMPLATES) {
            StructureTemplate template = level.getStructureTemplateManager().get(id(name)).orElse(null);
            if (template == null || template.getSize().equals(net.minecraft.core.Vec3i.ZERO)) {
                add(problems, "structure template not loadable: " + id(name));
            }
            checkTemplateNbt(name, level, problems);
        }

        LootTable dungeon = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
        if (dungeon == LootTable.EMPTY) {
            add(problems, "loot table is empty: " + BuiltInLootTables.SIMPLE_DUNGEON.identifier());
        }

        checkBiomeInjection(access, problems);

        if (!problems.isEmpty()) {
            helper.fail(String.join("; ", problems));
        }
        helper.succeed();
    }

    private static void checkBiomeInjection(RegistryAccess access, List<String> problems) {
        Registry<net.minecraft.world.level.biome.Biome> biomes = access.lookupOrThrow(Registries.BIOME);
        Registry<net.minecraft.world.level.levelgen.placement.PlacedFeature> placed =
                access.lookupOrThrow(Registries.PLACED_FEATURE);
        Holder<net.minecraft.world.level.levelgen.placement.PlacedFeature> totem =
                placed.get(id("obsidian_totem")).orElse(null);
        if (totem == null) {
            add(problems, "placed feature not registered: " + id("obsidian_totem"));
            return;
        }
        boolean plainsHasTotem = biomes.get(Identifier.withDefaultNamespace("plains"))
                .map(biome -> hasFeature(biome.value(), totem)).orElse(false);
        if (!plainsHasTotem) {
            add(problems, "obsidian totem is not injected into minecraft:plains");
        }
        boolean netherHasTotem = biomes.get(Identifier.withDefaultNamespace("nether_wastes"))
                .map(biome -> hasFeature(biome.value(), totem)).orElse(false);
        if (netherHasTotem) {
            add(problems, "obsidian totem leaked into minecraft:nether_wastes");
        }
    }

    private static boolean hasFeature(net.minecraft.world.level.biome.Biome biome,
                                      Holder<net.minecraft.world.level.levelgen.placement.PlacedFeature> feature) {
        return biome.getGenerationSettings().features().stream()
                .anyMatch(set -> set.contains(feature));
    }

    private static void checkTemplateNbt(String name, ServerLevel level, List<String> problems) {
        String path = "data/arcaneresearch/structure/" + name + ".nbt";
        CompoundTag tag;
        try (InputStream in = StructuresGameTest.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                add(problems, "template resource missing: " + path);
                return;
            }
            tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
        } catch (Exception e) {
            add(problems, "cannot read template " + path);
            return;
        }

        ListTag palette = tag.getListOrEmpty("palette");
        Set<String> unknownBlocks = new LinkedHashSet<>();
        for (int i = 0; i < palette.size(); i++) {
            String blockId = palette.getCompoundOrEmpty(i).getStringOr("Name", "");
            Identifier blockLoc = Identifier.tryParse(blockId);
            if (blockLoc == null || !BuiltInRegistries.BLOCK.containsKey(blockLoc)) {
                unknownBlocks.add(blockId);
            }
        }
        for (String blockId : unknownBlocks) {
            add(problems, path + ": unknown block " + blockId);
        }

        ListTag blocks = tag.getListOrEmpty("blocks");
        Set<String> unknownEntities = new LinkedHashSet<>();
        Set<String> missingLoot = new LinkedHashSet<>();
        int badState = 0;
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag block = blocks.getCompoundOrEmpty(i);
            int state = block.getIntOr("state", -1);
            if (state < 0 || state >= palette.size()) {
                badState++;
            }
            CompoundTag nbt = block.getCompoundOrEmpty("nbt");
            String rawEntityId = nbt.getStringOr("id", "");
            if (!rawEntityId.isEmpty()) {
                Identifier entityLoc = Identifier.tryParse(rawEntityId);
                if (entityLoc == null || !BuiltInRegistries.BLOCK_ENTITY_TYPE.containsKey(entityLoc)) {
                    unknownEntities.add(rawEntityId);
                }
            }
            String loot = nbt.getStringOr("LootTable", "");
            if (loot.startsWith("arcaneresearch:")) {
                ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(loot));
                if (level.getServer().reloadableRegistries().getLootTable(key) == LootTable.EMPTY) {
                    missingLoot.add(loot);
                }
            }
        }
        if (badState > 0) {
            add(problems, path + ": " + badState + " blocks with invalid palette index");
        }
        for (String entityId : unknownEntities) {
            add(problems, path + ": unknown block entity " + entityId);
        }
        for (String loot : missingLoot) {
            add(problems, path + ": missing loot table " + loot);
        }
    }

    private static void add(List<String> problems, String problem) {
        if (problems.size() < MAX_PROBLEMS) {
            problems.add(problem);
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }
}
