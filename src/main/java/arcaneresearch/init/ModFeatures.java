package arcaneresearch.init;
import com.mojang.serialization.MapCodec;
import arcaneresearch.common.world.maze.MazeFeature;
import arcaneresearch.common.world.structures.AuraNodeStructure;
import arcaneresearch.common.world.structures.EldritchAltarStructure;
import arcaneresearch.common.world.structures.HilltopStonesStructure;
import arcaneresearch.common.world.structures.MoundFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.world.features.*;
import arcaneresearch.common.world.structures.CultistPortalFeature;
public class ModFeatures {


    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, Arcaneresearch.MODID);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GreatwoodTreeFeature>> GREATWOOD_TREE =
            FEATURES.register("greatwood_tree", () -> GreatwoodTreeFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<WarpwoodTreeFeature>> WARPWOOD_TREE =
            FEATURES.register("warpwood_tree", () -> WarpwoodTreeFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GreatwoodTreeFeature>> GREATWOOD_NEST =
            FEATURES.register("greatwood_nest",
                    () -> MapCodec.unit(new GreatwoodTreeFeature(true)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SilverwoodTreeFeature>> SILVERWOOD_TREE =
            FEATURES.register("silverwood_tree",
                    () -> MapCodec.unit(new SilverwoodTreeFeature(true)));

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SilverwoodTreeFeature>> SILVERWOOD_TREE_FROM_SAPLING =
            FEATURES.register("silverwood_tree_from_sapling",
                    () -> MapCodec.unit(new SilverwoodTreeFeature(false)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<BigMagicTreeFeature>> BIG_MAGIC_TREE =
            FEATURES.register("big_magic_tree",
                    () -> MapCodec.unit(new BigMagicTreeFeature(BigMagicTreeFeature.TreeType.OAK)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<BigMagicTreeFeature>> BIG_GREATWOOD_TREE =
            FEATURES.register("big_greatwood_tree",
                    () -> MapCodec.unit(new BigMagicTreeFeature(BigMagicTreeFeature.TreeType.GREATWOOD)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<BigMagicTreeFeature>> BIG_SILVERWOOD_TREE =
            FEATURES.register("big_silverwood_tree",
                    () -> MapCodec.unit(new BigMagicTreeFeature(BigMagicTreeFeature.TreeType.SILVERWOOD)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchPlantFeature>> CINDERPEARL_PATCH =
            FEATURES.register("cinderpearl_patch",
                    () -> MapCodec.unit(new ArcaneresearchPlantFeature(
                            ArcaneresearchPlantFeature.PlantType.CINDERPEARL)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchPlantFeature>> SHIMMERLEAF_PATCH =
            FEATURES.register("shimmerleaf_patch",
                    () -> MapCodec.unit(new ArcaneresearchPlantFeature(
                            ArcaneresearchPlantFeature.PlantType.SHIMMERLEAF)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchPlantFeature>> NIGHTSHADE_PATCH =
            FEATURES.register("nightshade_patch",
                    () -> MapCodec.unit(new ArcaneresearchPlantFeature(
                            ArcaneresearchPlantFeature.PlantType.NIGHTSHADE)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchPlantFeature>> VISHROOM_PATCH =
            FEATURES.register("vishroom_patch",
                    () -> MapCodec.unit(new ArcaneresearchPlantFeature(
                            ArcaneresearchPlantFeature.PlantType.VISHROOM)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchPlantFeature>> VISHROOM_PATCH_SPARSE =
            FEATURES.register("vishroom_patch_sparse",
                    () -> MapCodec.unit(new ArcaneresearchPlantFeature(
                            ArcaneresearchPlantFeature.PlantType.VISHROOM_SPARSE)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GrassAmbientFeature>> GRASS_AMBIENT_PATCH =
            FEATURES.register("grass_ambient_patch", () -> GrassAmbientFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CrystalClusterFeature>> CRYSTAL =
            FEATURES.register("crystal", () -> CrystalClusterFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ShardCrystalClusterFeature>> SHARD_CRYSTAL =
            FEATURES.register("shard_crystal", () -> ShardCrystalClusterFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchOreFeature>> ORE_CINNABAR =
            FEATURES.register("ore_cinnabar",
                    () -> MapCodec.unit(new ArcaneresearchOreFeature(
                            ArcaneresearchOreFeature.OreType.CINNABAR)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchOreFeature>> ORE_QUARTZ =
            FEATURES.register("ore_quartz",
                    () -> MapCodec.unit(new ArcaneresearchOreFeature(
                            ArcaneresearchOreFeature.OreType.QUARTZ)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchOreFeature>> ORE_AMBER =
            FEATURES.register("ore_amber",
                    () -> MapCodec.unit(new ArcaneresearchOreFeature(
                            ArcaneresearchOreFeature.OreType.AMBER)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ArcaneresearchOreFeature>> ORE_VISNERITE =
            FEATURES.register("ore_visnerite",
                    () -> MapCodec.unit(new ArcaneresearchOreFeature(
                            ArcaneresearchOreFeature.OreType.VISNERITE)));
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CultistPortalFeature>> CULTIST_PORTAL =
            FEATURES.register("cultist_portal", () -> CultistPortalFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<AuraNodeStructure>> AURA_NODE =
            FEATURES.register("aura_node", () -> AuraNodeStructure.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<EldritchAltarStructure.Feature>> ELDRITCH_ALTAR =
            FEATURES.register("eldritch_altar", () -> EldritchAltarStructure.Feature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<HilltopStonesStructure.Feature>> HILLTOP_STONES =
            FEATURES.register("hilltop_stones", () -> HilltopStonesStructure.Feature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MoundFeature>> MOUND =
            FEATURES.register("mound", () -> MoundFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MazeFeature>> MAZE_ROOM =
            FEATURES.register("maze_room", () -> MazeFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ObsidianTotemFeature>> OBSIDIAN_TOTEM =
            FEATURES.register("obsidian_totem", () -> ObsidianTotemFeature.CODEC);
}
