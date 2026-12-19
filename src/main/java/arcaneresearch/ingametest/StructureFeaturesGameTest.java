package arcaneresearch.ingametest;

import java.util.List;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.entities.monster.cult.EntityCultistCleric;
import arcaneresearch.common.tiles.aura.AuraNodeTile;
import arcaneresearch.common.tiles.aura.EldritchAltarTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.AABB;

public final class StructureFeaturesGameTest {

    private StructureFeaturesGameTest() {
    }

    public static void altarFeaturePlacesTemplateAndSpawnsCultists(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        PlacedFeature feature = placed(level, "eldritch_altar");
        BlockPos base = helper.absolutePos(new BlockPos(27, 1, 27));

        if (!feature.place(level, generator, level.getRandom(), base)) {
            helper.fail("eldritch altar feature did not place");
            return;
        }

        BlockPos altarPos = null;
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-8, -32, -8), base.offset(8, 96, 8))) {
            if (level.getBlockState(pos).is(AuraBlocks.ELDRITCH_ALTAR.get())) {
                altarPos = pos.immutable();
                break;
            }
        }
        if (altarPos == null) {
            helper.fail("no eldritch altar block near " + base);
            return;
        }
        if (!(level.getBlockEntity(altarPos) instanceof EldritchAltarTile altar)) {
            helper.fail("no eldritch altar block entity at " + altarPos);
            return;
        }
        BlockPos nodePos = altarPos.above();
        if (!(level.getBlockEntity(nodePos) instanceof AuraNodeTile node)) {
            helper.fail("no aura node block entity above the altar at " + nodePos);
            return;
        }

        int tiles = count(level, base, 6, arcaneresearch.init.ModBlocks.ELDRITCH_STONE_TILE.get());
        if (tiles < 70) {
            helper.fail("altar template placed too few eldritch stone tiles: " + tiles);
            return;
        }

        altar.setSpawner(true);
        altar.setSpawnType((byte) 0);
        final BlockPos spawnPos = altarPos;
        helper.startSequence()
                .thenExecuteAfter(180, () -> {
                    List<EntityCultistCleric> clerics = level.getEntitiesOfClass(
                            EntityCultistCleric.class, new AABB(spawnPos).inflate(24.0));
                    if (clerics.size() < 3) {
                        helper.fail("altar spawned " + clerics.size() + " cultist clerics, expected at least 3");
                    }
                })
                .thenSucceed();
    }

    public static void totemFeaturePlacesTotemWithNode(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        net.minecraft.world.level.levelgen.feature.Feature feature = placed(level, "obsidian_totem").feature().value();
        BlockPos center = helper.absolutePos(new BlockPos(27, 1, 27));

        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                level.setBlock(center.offset(dx, 0, dz), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                for (int dy = 1; dy <= 8; dy++) {
                    level.setBlock(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        if (!feature.place(level, generator, level.getRandom(), center)) {
            helper.fail("obsidian totem feature did not place on grass: config="
                    + arcaneresearch.common.config.ModConfig.generateStructures
                    + " blacklisted=" + arcaneresearch.common.world.biomes.BiomeHandler.isBiomeBlacklisted(level.getBiome(center))
                    + " ground=" + level.getBlockState(center)
                    + " substrate=" + level.getBlockState(center).is(net.minecraft.tags.BlockTags.SUBSTRATE_OVERWORLD)
                    + " free=" + freeAbove(level, center)
                    + " firstBadColumn=" + firstBadTotemColumn(level, center));
            return;
        }

        int totems = count(level, center, 16, AuraBlocks.OBSIDIAN_TOTEM.get());
        if (totems == 0) {
            helper.fail("no obsidian totem blocks placed");
            return;
        }

        boolean hasNode = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-16, 1, -16), center.offset(16, 8, 16))) {
            if (level.getBlockEntity(pos) instanceof AuraNodeTile node && !node.getAspects().isEmpty()) {
                hasNode = true;
                break;
            }
        }
        if (!hasNode) {
            helper.fail("totem has no configured aura node");
        }
    }

    private static PlacedFeature placed(ServerLevel level, String path) {
        Registry<PlacedFeature> registry = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
        return registry.get(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path))
                .orElseThrow(() -> new IllegalStateException("missing placed feature " + path))
                .value();
    }

    private static String firstBadTotemColumn(ServerLevel level, BlockPos center) {
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                BlockPos column = center.offset(dx, 0, dz);
                int topY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        column.getX(), column.getZ()) - 1;
                BlockState ground = level.getBlockState(new BlockPos(column.getX(), topY, column.getZ()));
                int free = 0;
                while (free < 6 && level.isEmptyBlock(new BlockPos(column.getX(), topY + 1 + free, column.getZ()))) {
                    free++;
                }
                boolean validGround = ground.is(net.minecraft.tags.BlockTags.SUBSTRATE_OVERWORLD)
                        || ground.is(net.minecraft.tags.BlockTags.SAND)
                        || ground.is(Blocks.STONE)
                        || ground.is(Blocks.SANDSTONE)
                        || ground.is(Blocks.RED_SANDSTONE);
                if (!validGround || free < 2) {
                    return column + " topY=" + topY + " ground=" + ground + " free=" + free;
                }
            }
        }
        return "none";
    }

    private static int freeAbove(ServerLevel level, BlockPos pos) {
        int free = 0;
        while (free < 6 && level.isEmptyBlock(pos.above(free + 1))) {
            free++;
        }
        return free;
    }

    private static int count(ServerLevel level, BlockPos center, int radius, net.minecraft.world.level.block.Block block) {        int found = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (level.getBlockState(pos).is(block)) {
                found++;
            }
        }
        return found;
    }
}
