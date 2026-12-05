package arcaneresearch.common.world.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import com.mojang.serialization.Codec;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Procedural mound/barrow generator, ported from Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.WorldGenMound}.
 *
 * <p>Structure layout is stored as an NBT template
 * ({@code data/arcaneresearch/structures/mound.nbt}) and placed through
 * Minecraft's structure template engine. Loot and spawner contents are
 * randomized after placement.
 */
public class MoundFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation TEMPLATE_ID = new ResourceLocation(Arcaneresearch.MODID, "mound");

    public MoundFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource rand = context.random();

        StructureTemplateManager templates = level.getLevel().getServer().getStructureManager();
        Optional<StructureTemplate> templateOpt = templates.get(TEMPLATE_ID);
        if (templateOpt.isEmpty()) {
            Arcaneresearch.LOGGER.warn("MoundFeature: missing structure template {}", TEMPLATE_ID);
            return false;
        }
        StructureTemplate template = templateOpt.get();

        // Original generator expects j as base Y (surface is around j+9).
        int i = origin.getX();
        int j = origin.getY() - 9;
        int k = origin.getZ();
        BlockPos placePos = new BlockPos(i, j, k);

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(true)
                .setKnownShape(false);

        template.placeInWorld(level, placePos, placePos, settings, rand, 2);

        // Bury/foundation fill: prevent the structure from hanging on uneven terrain.
        fillFoundation(level, i, j, k);

        placeLootAndSpawners(level, rand, i, j, k);
        return true;
    }

    /**
     * Fills air/fluid gaps below the structure footprint with dirt so the mound
     * does not float on slopes or uneven ground.
     */
    private static void fillFoundation(WorldGenLevel level, int i, int j, int k) {
        int minBuild = level.getMinBuildHeight();
        for (int dx = 0; dx <= 18; dx++) {
            for (int dz = 0; dz <= 18; dz++) {
                // Find the lowest non-air block placed by the structure in this column.
                int lowest = Integer.MAX_VALUE;
                for (int dy = 0; dy <= 15; dy++) {
                    BlockPos p = new BlockPos(i + dx, j + dy, k + dz);
                    if (!level.getBlockState(p).isAir()) {
                        if (dy < lowest) {
                            lowest = dy;
                        }
                    }
                }
                if (lowest == Integer.MAX_VALUE) {
                    continue;
                }
                // Only fill columns that actually touch the intended ground band.
                // The structure's surface level is around dy=9; skip high floating
                // decorative bits by limiting to columns that have structure at/below dy=10.
                if (lowest > 10) {
                    continue;
                }
                BlockPos below = new BlockPos(i + dx, j + lowest - 1, k + dz);
                int y = below.getY();
                while (y >= minBuild && canBeReplacedByFoundation(level, new BlockPos(i + dx, y, k + dz))) {
                    level.setBlock(new BlockPos(i + dx, y, k + dz), Blocks.DIRT.defaultBlockState(), 2);
                    y--;
                }
            }
        }
    }

    private static boolean canBeReplacedByFoundation(WorldGenLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.isAir()) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return true;
        }
        // Replace common surface plants/snow so the mound embeds cleanly.
        return state.canBeReplaced();
    }

    private static void placeLootAndSpawners(WorldGenLevel level, RandomSource rand, int i, int j, int k) {
        // Loot urns/crates (original: 2 rolls, 10% rare, 23% uncommon, 67% common).
        placeLootContainer(level, rand, i + 9, j + 1, k + 7);
        placeLootContainer(level, rand, i + 9, j + 1, k + 11);

        // Original: 33% trapped chest + TNT below, else chiseled stone bricks.
        BlockPos chestPos = new BlockPos(i + 10, j + 1, k + 9);
        if (rand.nextInt(3) == 0) {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.ChestBlock.FACING, net.minecraft.core.Direction.WEST), 2);
            level.setBlock(new BlockPos(i + 10, j - 1, k + 9), Blocks.TNT.defaultBlockState(), 2);
            BlockEntity be = level.getBlockEntity(chestPos);
            if (be instanceof RandomizableContainerBlockEntity chest) {
                chest.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON, rand.nextLong());
                if (rand.nextInt(5) == 0) {
                    chest.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON, rand.nextLong());
                }
            }
        } else {
            level.setBlock(chestPos, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 2);
        }

        setSpawner(level, rand, i + 4, j + 5, k + 4, EntityType.SKELETON);
        setSpawner(level, rand, i + 4, j + 5, k + 14, EntityType.ZOMBIE);
    }

    private static void placeLootContainer(WorldGenLevel level, RandomSource rand, int x, int y, int z) {
        float rr = rand.nextFloat();
        int rarity = (rr < 0.1F) ? 2 : ((rr < 0.33F) ? 1 : 0);
        level.setBlock(new BlockPos(x, y, z), lootBlock(rand, rarity), 2);
    }

    private static void setSpawner(WorldGenLevel level, RandomSource rand, int x, int y, int z, EntityType<?> type) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.getBlockState(pos).is(Blocks.SPAWNER)) {
            level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
        }
        BlockEntity sp = level.getBlockEntity(pos);
        if (sp instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(type, rand);
        }
    }

    private static BlockState lootBlock(RandomSource rand, int rarity) {
        boolean crate = rand.nextFloat() < 0.3F;
        if (crate) {
            return switch (rarity) {
                case 2 -> ModBlocks.LOOT_CRATE_RARE.get().defaultBlockState();
                case 1 -> ModBlocks.LOOT_CRATE_UNCOMMON.get().defaultBlockState();
                default -> ModBlocks.LOOT_CRATE_COMMON.get().defaultBlockState();
            };
        }
        return switch (rarity) {
            case 2 -> ModBlocks.LOOT_URN_RARE.get().defaultBlockState();
            case 1 -> ModBlocks.LOOT_URN_UNCOMMON.get().defaultBlockState();
            default -> ModBlocks.LOOT_URN_COMMON.get().defaultBlockState();
        };
    }
}
