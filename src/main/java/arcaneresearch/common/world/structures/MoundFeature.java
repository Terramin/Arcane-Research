package arcaneresearch.common.world.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import com.mojang.serialization.MapCodec;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;









public class MoundFeature implements Feature {
    private static final Identifier TEMPLATE_ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "mound");

    public static final MapCodec<MoundFeature> CODEC = MapCodec.unit(MoundFeature::new);

    public MoundFeature() {
    }

    @Override
    public MapCodec<MoundFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(@NotNull WorldGenLevel level, @NotNull ChunkGenerator chunkGenerator,
                         @NotNull RandomSource rand, @NotNull BlockPos origin) {

        StructureTemplateManager templates = level.getLevel().getStructureTemplateManager();
        Optional<StructureTemplate> templateOpt = templates.get(TEMPLATE_ID);
        if (templateOpt.isEmpty()) {
            Arcaneresearch.LOGGER.warn("MoundFeature: missing structure template {}", TEMPLATE_ID);
            return false;
        }
        StructureTemplate template = templateOpt.get();


        // Original generator expects j as base Y (surface is around j+9); the
        // template is placed with its minimum corner at the structure origin,
        // exactly like the 1.20.1 WorldGenMound.
        int i = origin.getX();
        int j = origin.getY() - 9;
        int k = origin.getZ();
        BlockPos placePos = new BlockPos(i, j, k);

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(true)
                .setKnownShape(false);
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        if (clip != null) {
            settings.setBoundingBox(clip);
        }

        template.placeInWorld(level, placePos, placePos, settings, rand, 2);


        fillFoundation(level, i, j, k);

        placeLootAndSpawners(level, rand, i, j, k);
        return true;
    }





    private static void fillFoundation(WorldGenLevel level, int i, int j, int k) {
        int minBuild = level.getMinY();
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        for (int dx = 0; dx <= 18; dx++) {
            for (int dz = 0; dz <= 18; dz++) {
                int wx = i + dx;
                int wz = k + dz;
                if (clip != null && (wx < clip.minX() || wx > clip.maxX() || wz < clip.minZ() || wz > clip.maxZ())) {
                    continue;
                }

                int lowest = Integer.MAX_VALUE;
                for (int dy = 0; dy <= 15; dy++) {
                    BlockPos p = new BlockPos(wx, j + dy, wz);
                    if (!level.getBlockState(p).isAir()) {
                        if (dy < lowest) {
                            lowest = dy;
                        }
                    }
                }
                if (lowest == Integer.MAX_VALUE) {
                    continue;
                }



                if (lowest > 10) {
                    continue;
                }
                BlockPos below = new BlockPos(wx, j + lowest - 1, wz);
                int y = below.getY();
                while (y >= minBuild && canBeReplacedByFoundation(level, new BlockPos(wx, y, wz))) {
                    level.setBlock(new BlockPos(wx, y, wz), Blocks.DIRT.defaultBlockState(), 2);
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

        return state.canBeReplaced();
    }

    private static void placeLootAndSpawners(WorldGenLevel level, RandomSource rand, int i, int j, int k) {

        placeLootContainer(level, rand, i + 9, j + 1, k + 7);
        placeLootContainer(level, rand, i + 9, j + 1, k + 11);


        BlockPos chestPos = new BlockPos(i + 10, j + 1, k + 9);
        if (canPlace(chestPos)) {
            if (rand.nextInt(3) == 0) {
                level.setBlock(chestPos, Blocks.CHEST.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.ChestBlock.FACING, net.minecraft.core.Direction.WEST), 2);
                BlockPos tntPos = new BlockPos(i + 10, j - 1, k + 9);
                if (canPlace(tntPos)) {
                    level.setBlock(tntPos, Blocks.TNT.defaultBlockState(), 2);
                }
                BlockEntity be = level.getBlockEntity(chestPos);
                if (be instanceof RandomizableContainerBlockEntity chest) {
                    chest.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
                    chest.setLootTableSeed(rand.nextLong());
                    if (rand.nextInt(5) == 0) {
                        chest.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
                        chest.setLootTableSeed(rand.nextLong());
                    }
                }
            } else {
                level.setBlock(chestPos, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 2);
            }
        }

        setSpawner(level, rand, i + 4, j + 5, k + 4, EntityTypes.SKELETON);
        setSpawner(level, rand, i + 4, j + 5, k + 14, EntityTypes.ZOMBIE);
    }

    private static boolean canPlace(BlockPos pos) {
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        return clip == null || clip.isInside(pos);
    }

    private static void placeLootContainer(WorldGenLevel level, RandomSource rand, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!canPlace(pos)) return;
        float rr = rand.nextFloat();
        int rarity = (rr < 0.1F) ? 2 : ((rr < 0.33F) ? 1 : 0);
        level.setBlock(pos, lootBlock(rand, rarity), 2);
    }

    private static void setSpawner(WorldGenLevel level, RandomSource rand, int x, int y, int z, EntityType<?> type) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!canPlace(pos)) return;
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
