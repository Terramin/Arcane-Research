 package arcaneresearch.init;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.construct.ItemTurretPlacer;
import arcaneresearch.common.golems.ItemGolemBell;
import arcaneresearch.common.golems.ItemGolemPlacer;
import arcaneresearch.common.golems.seals.ItemSealPlacer;
import arcaneresearch.common.items.armor.*;
import arcaneresearch.common.items.casters.ItemCaster;
import arcaneresearch.common.items.casters.ItemFocus;
import arcaneresearch.common.items.casters.ItemFocusPouch;
import arcaneresearch.common.items.consumables.*;
import arcaneresearch.common.items.curios.*;
import arcaneresearch.common.items.misc.*;
import arcaneresearch.common.items.resources.*;
import arcaneresearch.common.items.misc.ItemCreativeFluxSponge;
import arcaneresearch.common.items.misc.ItemCrimsonRites;
import arcaneresearch.common.items.misc.ItemPortalScroll;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import arcaneresearch.common.items.resources.ItemMagicDust;
import arcaneresearch.common.items.resources.ItemMaterial;
import arcaneresearch.common.items.resources.ItemTallow;
import arcaneresearch.common.items.resources.ItemVisneriteIngot;
import arcaneresearch.common.items.resources.ItemVisneriteScrap;
import arcaneresearch.common.items.tools.*;
import arcaneresearch.common.items.tools.elemental.*;
import arcaneresearch.common.items.tools.thaumium.*;
import arcaneresearch.common.items.tools.voidmetal.*;
import arcaneresearch.common.items.shields.ThaumiumShieldItem;
import arcaneresearch.common.items.shields.VoidShieldItem;
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(BuiltInRegistries.ITEM, Arcaneresearch.MODID);
    public static final RegistryObject<Item> INFUSED_SEEDS =
            RegistryObject.of(RegistrationId.register(ITEMS, "infused_seeds", arcaneresearch.common.items.crops.InfusedSeedsItem::new));
    public static final RegistryObject<Item> INFUSED_GRAIN =
            RegistryObject.of(RegistrationId.register(ITEMS, "infused_grain", arcaneresearch.common.items.crops.InfusedGrainItem::new));
    public static final RegistryObject<Item> THAUMONOMICON = RegistryObject.of(RegistrationId.register(ITEMS, "thaumonomicon",
            () -> new ThaumonomiconItem()));
    public static final RegistryObject<Item> THAUMONOMICON_CHEAT = RegistryObject.of(RegistrationId.register(ITEMS, "thaumonomicon_cheat",
            () -> new ThaumonomiconItem(true)));
    public static final RegistryObject<Item> THAUMONOMICON_CREATIVE = RegistryObject.of(RegistrationId.register(ITEMS, "thaumonomicon_creative",
            () -> new ThaumonomiconItem(false, true)));
    public static final RegistryObject<Item> THAUMONOMICON_WRITTEN = RegistryObject.of(RegistrationId.register(ITEMS, "thaumonomicon_written",
            ThaumonomiconWrittenItem::new));
    public static final RegistryObject<Item> CRIMSON_RITES = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_rites",
            ItemCrimsonRites::new));
    public static final RegistryObject<Item> RUNED_TABLET = RegistryObject.of(RegistrationId.register(ITEMS, "runed_tablet",
            arcaneresearch.common.items.resources.ItemRunedTablet::new));
    public static final RegistryObject<Item> ELDRITCH_OBELISK_PLACER = RegistryObject.of(RegistrationId.register(ITEMS, "eldritch_obelisk_placer",
            arcaneresearch.common.items.misc.ItemEldritchObeliskPlacer::new));
    public static final RegistryObject<Item> THAUMOMETER = RegistryObject.of(RegistrationId.register(ITEMS, "thaumometer",
            ItemThaumometer::new));
    public static final RegistryObject<Item> SCRIBING_TOOLS = RegistryObject.of(RegistrationId.register(ITEMS, "scribing_tools",
            ItemScribingTools::new));
    public static final RegistryObject<Item> PHIAL_EMPTY = RegistryObject.of(RegistrationId.register(ITEMS, "phial_empty",
            ItemPhial::new));
    public static final RegistryObject<Item> PHIAL_FILLED = RegistryObject.of(RegistrationId.register(ITEMS, "phial_filled",
            ItemPhial::new));
    public static final RegistryObject<Item> QUICKSILVER = RegistryObject.of(RegistrationId.register(ITEMS, "quicksilver",
            ItemMaterial::basic));
    public static final RegistryObject<Item> ALUMENTUM = RegistryObject.of(RegistrationId.register(ITEMS, "alumentum",
            ItemAlumentum::new));
    public static final RegistryObject<Item> SALIS_MUNDUS = RegistryObject.of(RegistrationId.register(ITEMS, "salis_mundus",
            ItemMagicDust::new));
    public static final RegistryObject<Item> THAUMIUM_INGOT = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_ingot",
            ItemMaterial::basic));
    public static final RegistryObject<Item> THAUMIUM_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_nugget",
            ItemMaterial::basic));
    public static final RegistryObject<Item> VOID_METAL_INGOT = RegistryObject.of(RegistrationId.register(ITEMS, "void_metal_ingot",
            () -> new ItemMaterial(RegistrationId.item(new Item.Properties()).rarity(Rarity.RARE))));
    public static final RegistryObject<Item> VOID_METAL_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "void_metal_nugget",
            () -> new ItemMaterial(RegistrationId.item(new Item.Properties()).rarity(Rarity.RARE))));
    public static final RegistryObject<Item> BRASS_INGOT = RegistryObject.of(RegistrationId.register(ITEMS, "brass_ingot",
            ItemMaterial::basic));
    public static final RegistryObject<Item> BRASS_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "brass_nugget",
            ItemMaterial::basic));
    public static final RegistryObject<Item> TIN_INGOT = RegistryObject.of(RegistrationId.register(ITEMS, "tin_ingot",
            ItemMaterial::basic));
    public static final RegistryObject<Item> SILVER_INGOT = RegistryObject.of(RegistrationId.register(ITEMS, "silver_ingot",
            ItemMaterial::basic));
    public static final RegistryObject<Item> LEAD_INGOT = RegistryObject.of(RegistrationId.register(ITEMS, "lead_ingot",
            ItemMaterial::basic));
    public static final RegistryObject<Item> COPPER_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "nugget_copper",
            ItemMaterial::basic));
    public static final RegistryObject<Item> TIN_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "nugget_tin",
            ItemMaterial::basic));
    public static final RegistryObject<Item> SILVER_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "nugget_silver",
            ItemMaterial::basic));
    public static final RegistryObject<Item> LEAD_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "nugget_lead",
            ItemMaterial::basic));
    public static final RegistryObject<Item> QUICKSILVER_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "quicksilver_nugget",
            ItemMaterial::basic));
    public static final RegistryObject<Item> QUARTZ_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "quartz_nugget",
            ItemMaterial::basic));
    public static final RegistryObject<Item> RAREEARTH_NUGGET = RegistryObject.of(RegistrationId.register(ITEMS, "nugget_rareearth",
            ItemMaterial::basic));
    public static final RegistryObject<Item> AMBER = RegistryObject.of(RegistrationId.register(ITEMS, "amber",
            ItemMaterial::basic));
    public static final RegistryObject<Item> ENCHANTED_FABRIC = RegistryObject.of(RegistrationId.register(ITEMS, "enchanted_fabric",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> BLANK_SEAL = RegistryObject.of(RegistrationId.register(ITEMS, "blank_seal",
            ItemMaterial::basic));
    public static final RegistryObject<Item> MIRRORED_GLASS = RegistryObject.of(RegistrationId.register(ITEMS, "mirrored_glass",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> FILTER = RegistryObject.of(RegistrationId.register(ITEMS, "filter",
            ItemMaterial::basic));
    public static final RegistryObject<Item> MORPHIC_RESONATOR = RegistryObject.of(RegistrationId.register(ITEMS, "morphic_resonator",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> VIS_RESONATOR = RegistryObject.of(RegistrationId.register(ITEMS, "vis_resonator",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> TALLOW = RegistryObject.of(RegistrationId.register(ITEMS, "tallow",
            ItemTallow::new));
    public static final RegistryObject<Item> JAR_BRACE = RegistryObject.of(RegistrationId.register(ITEMS, "jar_brace",
            ItemMaterial::basic));
    public static final RegistryObject<Item> MECHANISM_SIMPLE = RegistryObject.of(RegistrationId.register(ITEMS, "mechanism_simple",
            ItemMaterial::basic));
    public static final RegistryObject<Item> MECHANISM_COMPLEX = RegistryObject.of(RegistrationId.register(ITEMS, "mechanism_complex",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> PLATE_IRON = RegistryObject.of(RegistrationId.register(ITEMS, "plate_iron",
            ItemMaterial::basic));
    public static final RegistryObject<Item> PLATE_BRASS = RegistryObject.of(RegistrationId.register(ITEMS, "plate_brass",
            ItemMaterial::basic));
    public static final RegistryObject<Item> PLATE_THAUMIUM = RegistryObject.of(RegistrationId.register(ITEMS, "plate_thaumium",
            ItemMaterial::basic));
    public static final RegistryObject<Item> PLATE_VOID = RegistryObject.of(RegistrationId.register(ITEMS, "plate_void",
            ItemMaterial::rare));
    public static final RegistryObject<Item> CLUSTER_IRON = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_iron",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_GOLD = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_gold",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_COPPER = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_copper",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_TIN = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_tin",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_SILVER = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_silver",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_LEAD = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_lead",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_CINNABAR = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_cinnabar",
            ItemMaterial::basic));
    public static final RegistryObject<Item> CLUSTER_QUARTZ = RegistryObject.of(RegistrationId.register(ITEMS, "cluster_quartz",
            ItemMaterial::basic));
    public static final RegistryObject<Item> BRAIN_CLOCKWORK = RegistryObject.of(RegistrationId.register(ITEMS, "brain_clockwork",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> BRAIN_CURIOUS = RegistryObject.of(RegistrationId.register(ITEMS, "brain_curious",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> CURIO_ARCANE = RegistryObject.of(RegistrationId.register(ITEMS, "curio_arcane",
            () -> new KnowledgeCurioItem("arcane")));
    public static final RegistryObject<Item> CURIO_PRESERVED = RegistryObject.of(RegistrationId.register(ITEMS, "curio_preserved",
            () -> new KnowledgeCurioItem("preserved")));
    public static final RegistryObject<Item> CURIO_ANCIENT = RegistryObject.of(RegistrationId.register(ITEMS, "curio_ancient",
            () -> new KnowledgeCurioItem("ancient")));
    public static final RegistryObject<Item> CURIO_ELDRITCH = RegistryObject.of(RegistrationId.register(ITEMS, "curio_eldritch",
            () -> new KnowledgeCurioItem("eldritch")));
    public static final RegistryObject<Item> CURIO_KNOWLEDGE = RegistryObject.of(RegistrationId.register(ITEMS, "curio_knowledge",
            () -> new KnowledgeCurioItem("knowledge")));
    public static final RegistryObject<Item> CURIO_TWISTED = RegistryObject.of(RegistrationId.register(ITEMS, "curio_twisted",
            () -> new KnowledgeCurioItem("twisted")));
    public static final RegistryObject<Item> CURIO_RITES = RegistryObject.of(RegistrationId.register(ITEMS, "curio_rites",
            () -> new KnowledgeCurioItem("rites")));
    public static final RegistryObject<Item> KNOWLEDGE_FRAGMENT = RegistryObject.of(RegistrationId.register(ITEMS, "knowledge_fragment",
            KnowledgeFragmentItem::new));
    public static final RegistryObject<Item> PRIMAL_CHARM = RegistryObject.of(RegistrationId.register(ITEMS, "primal_charm",
            arcaneresearch.common.items.resources.ItemPrimalCharm::new));
    public static final RegistryObject<Item> PRIMORDIAL_PEARL = RegistryObject.of(RegistrationId.register(ITEMS, "primordial_pearl",
            arcaneresearch.common.items.resources.PrimordialPearlItem::new));
    public static final RegistryObject<Item> ELDRITCH_EYE = RegistryObject.of(RegistrationId.register(ITEMS, "eldritch_eye",
            arcaneresearch.common.items.resources.EldritchEyeItem::new));
    public static final RegistryObject<Item> TAINT_SLIME = RegistryObject.of(RegistrationId.register(ITEMS, "taint_slime",
            ItemMaterial::basic));
    public static final RegistryObject<Item> TAINT_TENDRIL = RegistryObject.of(RegistrationId.register(ITEMS, "taint_tendril",
            ItemMaterial::basic));
    public static final RegistryObject<Item> ZOMBIE_BRAIN = RegistryObject.of(RegistrationId.register(ITEMS, "zombie_brain",
            arcaneresearch.common.items.consumables.ItemZombieBrain::new));
    public static final RegistryObject<Item> VOID_SEED = RegistryObject.of(RegistrationId.register(ITEMS, "void_seed",
            () -> new ItemMaterial(RegistrationId.item(new Item.Properties()).rarity(Rarity.RARE))));
    public static final RegistryObject<Item> TRIPLE_MEAT_TREAT = RegistryObject.of(RegistrationId.register(ITEMS, "triple_meat_treat",
            () -> new Item(RegistrationId.item(new Item.Properties())
                    .food(new net.minecraft.world.food.FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(1.0f)
                            .build()))));
    public static final RegistryObject<Item> CHUNKS_BEEF = RegistryObject.of(RegistrationId.register(ITEMS, "chunks_beef",
            ItemChunksBeef::new));
    public static final RegistryObject<Item> CHUNKS_CHICKEN = RegistryObject.of(RegistrationId.register(ITEMS, "chunks_chicken",
            ItemChunksChicken::new));
    public static final RegistryObject<Item> CHUNKS_PORK = RegistryObject.of(RegistrationId.register(ITEMS, "chunks_pork",
            ItemChunksPork::new));
    public static final RegistryObject<Item> CHUNKS_FISH = RegistryObject.of(RegistrationId.register(ITEMS, "chunks_fish",
            ItemChunksFish::new));
    public static final RegistryObject<Item> CHUNKS_RABBIT = RegistryObject.of(RegistrationId.register(ITEMS, "chunks_rabbit",
            ItemChunksRabbit::new));
    public static final RegistryObject<Item> CHUNKS_MUTTON = RegistryObject.of(RegistrationId.register(ITEMS, "chunks_mutton",
            ItemChunksMutton::new));
    public static final RegistryObject<Item> GOGGLES = RegistryObject.of(RegistrationId.register(ITEMS, "goggles",
            ItemGoggles::new));
    public static final RegistryObject<Item> CLOTH_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "cloth_chest",
            ItemRobeArmor::createChest));
    public static final RegistryObject<Item> CLOTH_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "cloth_legs",
            ItemRobeArmor::createLegs));
    public static final RegistryObject<Item> CLOTH_BOOTS = RegistryObject.of(RegistrationId.register(ITEMS, "cloth_boots",
            ItemRobeArmor::createBoots));
    public static final RegistryObject<Item> THAUMIUM_SWORD = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_sword",
            ThaumiumSwordItem::new));
    public static final RegistryObject<Item> THAUMIUM_PICK = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_pick",
            ThaumiumPickaxeItem::new));
    public static final RegistryObject<Item> THAUMIUM_AXE = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_axe",
            ThaumiumAxeItem::new));
    public static final RegistryObject<Item> THAUMIUM_SHOVEL = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_shovel",
            ThaumiumShovelItem::new));
    public static final RegistryObject<Item> THAUMIUM_HOE = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_hoe",
            ThaumiumHoeItem::new));
    public static final RegistryObject<Item> VOID_SWORD = RegistryObject.of(RegistrationId.register(ITEMS, "void_sword",
            VoidSwordItem::new));
    public static final RegistryObject<Item> VOID_PICK = RegistryObject.of(RegistrationId.register(ITEMS, "void_pick",
            VoidPickaxeItem::new));
    public static final RegistryObject<Item> VOID_AXE = RegistryObject.of(RegistrationId.register(ITEMS, "void_axe",
            VoidAxeItem::new));
    public static final RegistryObject<Item> VOID_SHOVEL = RegistryObject.of(RegistrationId.register(ITEMS, "void_shovel",
            VoidShovelItem::new));
    public static final RegistryObject<Item> VOID_HOE = RegistryObject.of(RegistrationId.register(ITEMS, "void_hoe",
            VoidHoeItem::new));
    public static final RegistryObject<Item> THAUMIUM_SHIELD = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_shield",
            ThaumiumShieldItem::new));
    public static final RegistryObject<Item> VOID_SHIELD = RegistryObject.of(RegistrationId.register(ITEMS, "void_shield",
            VoidShieldItem::new));
    public static final RegistryObject<Item> THAUMIUM_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_helm",
            ItemThaumiumArmor::createHelmet));
    public static final RegistryObject<Item> THAUMIUM_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_chest",
            ItemThaumiumArmor::createChestplate));
    public static final RegistryObject<Item> THAUMIUM_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_legs",
            ItemThaumiumArmor::createLeggings));
    public static final RegistryObject<Item> THAUMIUM_BOOTS = RegistryObject.of(RegistrationId.register(ITEMS, "thaumium_boots",
            ItemThaumiumArmor::createBoots));
    public static final RegistryObject<Item> VOID_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "void_helm",
            ItemVoidArmor::createHelmet));
    public static final RegistryObject<Item> VOID_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "void_chest",
            ItemVoidArmor::createChestplate));
    public static final RegistryObject<Item> VOID_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "void_legs",
            ItemVoidArmor::createLeggings));
    public static final RegistryObject<Item> VOID_BOOTS = RegistryObject.of(RegistrationId.register(ITEMS, "void_boots",
            ItemVoidArmor::createBoots));
    public static final RegistryObject<Item> CASTER_BASIC = RegistryObject.of(RegistrationId.register(ITEMS, "caster_basic",
            ItemCaster::createBasic));
    public static final RegistryObject<Item> FOCUS_1 = RegistryObject.of(RegistrationId.register(ITEMS, "focus_1",
            ItemFocus::createBasic));
    public static final RegistryObject<Item> FOCUS_BLANK = RegistryObject.of(RegistrationId.register(ITEMS, "focus_blank",
            ItemFocus::createBlank));
    public static final RegistryObject<Item> FOCUS_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "focus_advanced",
            ItemFocus::createAdvanced));
    public static final RegistryObject<Item> TRAVELLER_BOOTS = RegistryObject.of(RegistrationId.register(ITEMS, "traveller_boots",
            ItemBootsTraveller::new));
    public static final RegistryObject<Item> FORTRESS_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "fortress_helm",
            ItemFortressArmor::createHelmet));
    public static final RegistryObject<Item> FORTRESS_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "fortress_chest",
            ItemFortressArmor::createChestplate));
    public static final RegistryObject<Item> FORTRESS_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "fortress_legs",
            ItemFortressArmor::createLeggings));
    public static final RegistryObject<Item> VOID_ROBE_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "void_robe_helm",
            ItemVoidRobeArmor::createHelmet));
    public static final RegistryObject<Item> VOID_ROBE_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "void_robe_chest",
            ItemVoidRobeArmor::createChestplate));
    public static final RegistryObject<Item> VOID_ROBE_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "void_robe_legs",
            ItemVoidRobeArmor::createLeggings));
    public static final RegistryObject<Item> CRIMSON_ROBE_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_robe_helm",
            ItemCultistRobeArmor::createHelmet));
    public static final RegistryObject<Item> CRIMSON_ROBE_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_robe_chest",
            ItemCultistRobeArmor::createChestplate));
    public static final RegistryObject<Item> CRIMSON_ROBE_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_robe_legs",
            ItemCultistRobeArmor::createLeggings));
    public static final RegistryObject<Item> CRIMSON_PLATE_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_plate_helm",
            ItemCultistPlateArmor::createHelmet));
    public static final RegistryObject<Item> CRIMSON_PLATE_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_plate_chest",
            ItemCultistPlateArmor::createChestplate));
    public static final RegistryObject<Item> CRIMSON_PLATE_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_plate_legs",
            ItemCultistPlateArmor::createLeggings));
    public static final RegistryObject<Item> CRIMSON_BOOTS = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_boots",
            ItemCultistBoots::new));
    public static final RegistryObject<Item> CRIMSON_PRAETOR_HELM = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_praetor_helm",
            ItemCultistLeaderArmor::createHelmet));
    public static final RegistryObject<Item> CRIMSON_PRAETOR_CHEST = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_praetor_chest",
            ItemCultistLeaderArmor::createChestplate));
    public static final RegistryObject<Item> CRIMSON_PRAETOR_LEGS = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_praetor_legs",
            ItemCultistLeaderArmor::createLeggings));
    public static final RegistryObject<Item> AMULET_VIS_FOUND = RegistryObject.of(RegistrationId.register(ITEMS, "amulet_vis_found",
            AmuletVisItem::createFound));
    public static final RegistryObject<Item> AMULET_VIS_CRAFTED = RegistryObject.of(RegistrationId.register(ITEMS, "amulet_vis_crafted",
            AmuletVisItem::createCrafted));
    public static final RegistryObject<Item> CLOUD_RING = RegistryObject.of(RegistrationId.register(ITEMS, "cloud_ring",
            CloudRingItem::new));
    public static final RegistryObject<Item> CURIOSITY_BAND = RegistryObject.of(RegistrationId.register(ITEMS, "curiosity_band",
            CuriosityBandItem::new));
    public static final RegistryObject<Item> CHARM_UNDYING = RegistryObject.of(RegistrationId.register(ITEMS, "charm_undying",
            CharmUndyingItem::new));
    public static final RegistryObject<Item> VERDANT_CHARM = RegistryObject.of(RegistrationId.register(ITEMS, "verdant_charm",
            VerdantCharmItem::createBasic));
    public static final RegistryObject<Item> VERDANT_CHARM_LIFE = RegistryObject.of(RegistrationId.register(ITEMS, "verdant_charm_life",
            VerdantCharmItem::createLife));
    public static final RegistryObject<Item> VERDANT_CHARM_SUSTAIN = RegistryObject.of(RegistrationId.register(ITEMS, "verdant_charm_sustain",
            VerdantCharmItem::createSustain));
    public static final RegistryObject<Item> VOIDSEER_CHARM = RegistryObject.of(RegistrationId.register(ITEMS, "voidseer_charm",
            VoidseerCharmItem::new));
    public static final RegistryObject<Item> CURIOS_AMULET_MUNDANE = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_amulet_mundane",
            CurioItem::amuletMundane));
    public static final RegistryObject<Item> CURIOS_RING_MUNDANE = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_ring_mundane",
            CurioItem::ringMundane));
    public static final RegistryObject<Item> CURIOS_GIRDLE_MUNDANE = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_girdle_mundane",
            CurioItem::girdleMundane));
    public static final RegistryObject<Item> CURIOS_RING_APPRENTICE = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_ring_apprentice",
            CurioItem::ringApprentice));
    public static final RegistryObject<Item> CURIOS_AMULET_FANCY = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_amulet_fancy",
            CurioItem::amuletFancy));
    public static final RegistryObject<Item> CURIOS_RING_FANCY = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_ring_fancy",
            CurioItem::ringFancy));
    public static final RegistryObject<Item> CURIOS_GIRDLE_FANCY = RegistryObject.of(RegistrationId.register(ITEMS, "bauble_girdle_fancy",
            CurioItem::girdleFancy));
    public static final RegistryObject<Item> RUNIC_AMULET = RegistryObject.of(RegistrationId.register(ITEMS, "runic_amulet",
            RunicCurioItem::amulet));
    public static final RegistryObject<Item> RUNIC_AMULET_EMERGENCY = RegistryObject.of(RegistrationId.register(ITEMS, "runic_amulet_emergency",
            RunicCurioItem::amuletEmergency));
    public static final RegistryObject<Item> RUNIC_RING_LESSER = RegistryObject.of(RegistrationId.register(ITEMS, "runic_ring_lesser",
            RunicCurioItem::ringLesser));
    public static final RegistryObject<Item> RUNIC_RING = RegistryObject.of(RegistrationId.register(ITEMS, "runic_ring",
            RunicCurioItem::ring));
    public static final RegistryObject<Item> RUNIC_RING_CHARGED = RegistryObject.of(RegistrationId.register(ITEMS, "runic_ring_charged",
            RunicCurioItem::ringCharged));
    public static final RegistryObject<Item> RUNIC_RING_REGEN = RegistryObject.of(RegistrationId.register(ITEMS, "runic_ring_regen",
            RunicCurioItem::ringRegen));
    public static final RegistryObject<Item> RUNIC_GIRDLE = RegistryObject.of(RegistrationId.register(ITEMS, "runic_girdle",
            RunicCurioItem::girdle));
    public static final RegistryObject<Item> RUNIC_GIRDLE_KINETIC = RegistryObject.of(RegistrationId.register(ITEMS, "runic_girdle_kinetic",
            RunicCurioItem::girdleKinetic));
    public static final RegistryObject<Item> ENCHANTED_PLACEHOLDER = RegistryObject.of(RegistrationId.register(ITEMS, "enchanted_placeholder",
            EnchantmentPlaceholderItem::new));
    public static final RegistryObject<Item> ELEMENTAL_PICK = RegistryObject.of(RegistrationId.register(ITEMS, "elemental_pick",
            ElementalPickaxeItem::new));
    public static final RegistryObject<Item> ELEMENTAL_AXE = RegistryObject.of(RegistrationId.register(ITEMS, "elemental_axe",
            ElementalAxeItem::new));
    public static final RegistryObject<Item> ELEMENTAL_SWORD = RegistryObject.of(RegistrationId.register(ITEMS, "elemental_sword",
            ElementalSwordItem::new));
    public static final RegistryObject<Item> ELEMENTAL_SHOVEL = RegistryObject.of(RegistrationId.register(ITEMS, "elemental_shovel",
            ElementalShovelItem::new));
    public static final RegistryObject<Item> PRIMAL_CRUSHER = RegistryObject.of(RegistrationId.register(ITEMS, "primal_crusher",
            ItemPrimalCrusher::new));
    public static final RegistryObject<Item> CRIMSON_BLADE = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_blade",
            ItemCrimsonBlade::new));
    public static final RegistryObject<Item> CRIMSON_CULT_BLADE = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_cult_blade",
            ItemCrimsonCultBlade::new));
    public static final RegistryObject<Item> CRIMSON_CULT_AMULET = RegistryObject.of(RegistrationId.register(ITEMS, "crimson_cult_amulet",
            ItemMaterial::epic));
    public static final RegistryObject<Item> ELEMENTAL_HOE = RegistryObject.of(RegistrationId.register(ITEMS, "elemental_hoe",
            ElementalHoeItem::new));
    public static final RegistryObject<Item> RESONATOR = RegistryObject.of(RegistrationId.register(ITEMS, "resonator",
            ItemResonator::new));
    public static final RegistryObject<Item> SANITY_CHECKER = RegistryObject.of(RegistrationId.register(ITEMS, "sanity_checker",
            ItemSanityChecker::new));
    public static final RegistryObject<Item> HAND_MIRROR = RegistryObject.of(RegistrationId.register(ITEMS, "hand_mirror",
            ItemHandMirror::new));
    public static final RegistryObject<Item> GRAPPLE_GUN = RegistryObject.of(RegistrationId.register(ITEMS, "grapple_gun",
            ItemGrappleGun::new));
    public static final RegistryObject<Item> BONE_BOW = RegistryObject.of(RegistrationId.register(ITEMS, "bone_bow",
            arcaneresearch.common.items.tools.ItemBoneBow::new));
    public static final RegistryObject<Item> PRIMAL_ARROW_AIR = RegistryObject.of(RegistrationId.register(ITEMS, "primal_arrow_air",
            () -> new arcaneresearch.common.items.tools.ItemPrimalArrow(
                    arcaneresearch.common.items.tools.ItemPrimalArrow.AIR)));
    public static final RegistryObject<Item> PRIMAL_ARROW_FIRE = RegistryObject.of(RegistrationId.register(ITEMS, "primal_arrow_fire",
            () -> new arcaneresearch.common.items.tools.ItemPrimalArrow(
                    arcaneresearch.common.items.tools.ItemPrimalArrow.FIRE)));
    public static final RegistryObject<Item> PRIMAL_ARROW_WATER = RegistryObject.of(RegistrationId.register(ITEMS, "primal_arrow_water",
            () -> new arcaneresearch.common.items.tools.ItemPrimalArrow(
                    arcaneresearch.common.items.tools.ItemPrimalArrow.WATER)));
    public static final RegistryObject<Item> PRIMAL_ARROW_EARTH = RegistryObject.of(RegistrationId.register(ITEMS, "primal_arrow_earth",
            () -> new arcaneresearch.common.items.tools.ItemPrimalArrow(
                    arcaneresearch.common.items.tools.ItemPrimalArrow.EARTH)));
    public static final RegistryObject<Item> PRIMAL_ARROW_ORDER = RegistryObject.of(RegistrationId.register(ITEMS, "primal_arrow_order",
            () -> new arcaneresearch.common.items.tools.ItemPrimalArrow(
                    arcaneresearch.common.items.tools.ItemPrimalArrow.ORDER)));
    public static final RegistryObject<Item> PRIMAL_ARROW_ENTROPY = RegistryObject.of(RegistrationId.register(ITEMS, "primal_arrow_entropy",
            () -> new arcaneresearch.common.items.tools.ItemPrimalArrow(
                    arcaneresearch.common.items.tools.ItemPrimalArrow.ENTROPY)));
    public static final RegistryObject<Item> BATH_SALTS = RegistryObject.of(RegistrationId.register(ITEMS, "bath_salts",
            ItemBathSalts::new));
    public static final RegistryObject<Item> SANITY_SOAP = RegistryObject.of(RegistrationId.register(ITEMS, "sanity_soap",
            ItemSanitySoap::new));
    public static final RegistryObject<Item> BOTTLE_TAINT = RegistryObject.of(RegistrationId.register(ITEMS, "bottle_taint",
            ItemBottleTaint::new));
    public static final RegistryObject<Item> CAUSALITY_COLLAPSER = RegistryObject.of(RegistrationId.register(ITEMS, "causality_collapser",
            ItemCausalityCollapser::new));
    public static final RegistryObject<Item> LABEL_BLANK = RegistryObject.of(RegistrationId.register(ITEMS, "label_blank",
            ItemLabel::createBlank));
    public static final RegistryObject<Item> LABEL_FILLED = RegistryObject.of(RegistrationId.register(ITEMS, "label_filled",
            ItemLabel::createFilled));
    public static final RegistryObject<Item> LOOT_BAG_COMMON = RegistryObject.of(RegistrationId.register(ITEMS, "loot_bag_common",
            LootBagItem::createCommon));
    public static final RegistryObject<Item> LOOT_BAG_UNCOMMON = RegistryObject.of(RegistrationId.register(ITEMS, "loot_bag_uncommon",
            LootBagItem::createUncommon));
    public static final RegistryObject<Item> LOOT_BAG_RARE = RegistryObject.of(RegistrationId.register(ITEMS, "loot_bag_rare",
            LootBagItem::createRare));
    public static final RegistryObject<Item> PECH_WAND = RegistryObject.of(RegistrationId.register(ITEMS, "pech_wand",
            arcaneresearch.common.items.wands.PechWandItem::new));
    public static final RegistryObject<Item> CELESTIAL_NOTES_SUN = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_sun",
            CelestialNotesItem::createSun));
    public static final RegistryObject<Item> CELESTIAL_NOTES_STARS_1 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_stars_1",
            CelestialNotesItem::createStars1));
    public static final RegistryObject<Item> CELESTIAL_NOTES_STARS_2 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_stars_2",
            CelestialNotesItem::createStars2));
    public static final RegistryObject<Item> CELESTIAL_NOTES_STARS_3 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_stars_3",
            CelestialNotesItem::createStars3));
    public static final RegistryObject<Item> CELESTIAL_NOTES_STARS_4 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_stars_4",
            CelestialNotesItem::createStars4));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_1 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_1",
            CelestialNotesItem::createMoon1));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_2 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_2",
            CelestialNotesItem::createMoon2));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_3 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_3",
            CelestialNotesItem::createMoon3));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_4 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_4",
            CelestialNotesItem::createMoon4));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_5 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_5",
            CelestialNotesItem::createMoon5));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_6 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_6",
            CelestialNotesItem::createMoon6));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_7 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_7",
            CelestialNotesItem::createMoon7));
    public static final RegistryObject<Item> CELESTIAL_NOTES_MOON_8 = RegistryObject.of(RegistrationId.register(ITEMS, "celestial_notes_moon_8",
            CelestialNotesItem::createMoon8));
    public static final RegistryObject<Item> FOCUS_POUCH = RegistryObject.of(RegistrationId.register(ITEMS, "focus_pouch",
            ItemFocusPouch::new));
    public static final RegistryObject<Item> GOLEM_PLACER = RegistryObject.of(RegistrationId.register(ITEMS, "golem_placer",
            ItemGolemPlacer::new));
    public static final RegistryObject<Item> GOLEM_BELL = RegistryObject.of(RegistrationId.register(ITEMS, "golem_bell",
            ItemGolemBell::new));
    public static final RegistryObject<Item> SEAL_BLANK = RegistryObject.of(RegistrationId.register(ITEMS, "seal_blank",
            ItemSealPlacer::createBlank));
    public static final RegistryObject<Item> SEAL_PICKUP = RegistryObject.of(RegistrationId.register(ITEMS, "seal_pickup",
            () -> ItemSealPlacer.create("arcaneresearch:pickup")));
    public static final RegistryObject<Item> SEAL_EMPTY = RegistryObject.of(RegistrationId.register(ITEMS, "seal_empty",
            () -> ItemSealPlacer.create("arcaneresearch:empty")));
    public static final RegistryObject<Item> SEAL_FILL = RegistryObject.of(RegistrationId.register(ITEMS, "seal_fill",
            () -> ItemSealPlacer.create("arcaneresearch:fill")));
    public static final RegistryObject<Item> SEAL_GUARD = RegistryObject.of(RegistrationId.register(ITEMS, "seal_guard",
            () -> ItemSealPlacer.create("arcaneresearch:guard")));
    public static final RegistryObject<Item> SEAL_BUTCHER = RegistryObject.of(RegistrationId.register(ITEMS, "seal_butcher",
            () -> ItemSealPlacer.create("arcaneresearch:butcher")));
    public static final RegistryObject<Item> SEAL_HARVEST = RegistryObject.of(RegistrationId.register(ITEMS, "seal_harvest",
            () -> ItemSealPlacer.create("arcaneresearch:harvest")));
    public static final RegistryObject<Item> SEAL_LUMBER = RegistryObject.of(RegistrationId.register(ITEMS, "seal_lumber",
            () -> ItemSealPlacer.create("arcaneresearch:lumber")));
    public static final RegistryObject<Item> SEAL_BREAKER = RegistryObject.of(RegistrationId.register(ITEMS, "seal_breaker",
            () -> ItemSealPlacer.create("arcaneresearch:breaker")));
    public static final RegistryObject<Item> SEAL_PROVIDE = RegistryObject.of(RegistrationId.register(ITEMS, "seal_provide",
            () -> ItemSealPlacer.create("arcaneresearch:provider")));
    public static final RegistryObject<Item> SEAL_STOCK = RegistryObject.of(RegistrationId.register(ITEMS, "seal_stock",
            () -> ItemSealPlacer.create("arcaneresearch:stock")));
    public static final RegistryObject<Item> SEAL_USE = RegistryObject.of(RegistrationId.register(ITEMS, "seal_use",
            () -> ItemSealPlacer.create("arcaneresearch:use")));
    public static final RegistryObject<Item> SEAL_BREAKER_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "seal_breaker_advanced",
            () -> ItemSealPlacer.create("arcaneresearch:breaker_advanced")));
    public static final RegistryObject<Item> SEAL_PICKUP_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "seal_pickup_advanced",
            () -> ItemSealPlacer.create("arcaneresearch:pickup_advanced")));
    public static final RegistryObject<Item> SEAL_EMPTY_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "seal_empty_advanced",
            () -> ItemSealPlacer.create("arcaneresearch:empty_advanced")));
    public static final RegistryObject<Item> SEAL_FILL_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "seal_fill_advanced",
            () -> ItemSealPlacer.create("arcaneresearch:fill_advanced")));
    public static final RegistryObject<Item> SEAL_GUARD_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "seal_guard_advanced",
            () -> ItemSealPlacer.create("arcaneresearch:guard_advanced")));
    public static final RegistryObject<Item> CRYSTAL_ESSENCE = RegistryObject.of(RegistrationId.register(ITEMS, "crystal_essence",
            () -> new ItemCrystalEssence()));
    public static final RegistryObject<Item> WISP_ESSENCE = RegistryObject.of(RegistrationId.register(ITEMS, "wisp_essence",
            arcaneresearch.common.items.resources.ItemWispEssence::new));
    public static final RegistryObject<Item> TURRET_PLACER_BASIC = RegistryObject.of(RegistrationId.register(ITEMS, "turret_placer_basic",
            ItemTurretPlacer::createBasic));
    public static final RegistryObject<Item> TURRET_PLACER_ADVANCED = RegistryObject.of(RegistrationId.register(ITEMS, "turret_placer_advanced",
            ItemTurretPlacer::createAdvanced));
    public static final RegistryObject<Item> TURRET_PLACER_BORE = RegistryObject.of(RegistrationId.register(ITEMS, "turret_placer_bore",
            ItemTurretPlacer::createBore));
    public static final RegistryObject<Item> TURRET_PLACER_FOCUS = RegistryObject.of(RegistrationId.register(ITEMS, "turret_placer_focus",
            ItemTurretPlacer::createFocus));
    public static final RegistryObject<Item> GRAPPLE_GUN_SPOOL = RegistryObject.of(RegistrationId.register(ITEMS, "grapple_gun_spool",
            ItemMaterial::basic));
    public static final RegistryObject<Item> GRAPPLE_GUN_TIP = RegistryObject.of(RegistrationId.register(ITEMS, "grapple_gun_tip",
            ItemMaterial::basic));
    public static final RegistryObject<Item> GOLEM_MODULE_AGGRESSION = RegistryObject.of(RegistrationId.register(ITEMS, "golem_module_aggression",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> GOLEM_MODULE_VISION = RegistryObject.of(RegistrationId.register(ITEMS, "golem_module_vision",
            ItemMaterial::uncommon));
    public static final RegistryObject<Item> INHABITED_ZOMBIE_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "inhabited_zombie_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.INHABITED_ZOMBIE.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> ELDRITCH_GUARDIAN_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "eldritch_guardian_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.ELDRITCH_GUARDIAN.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> WISP_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "wisp_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.WISP.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> FIRE_BAT_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "fire_bat_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.FIRE_BAT.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> BRAINY_ZOMBIE_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "brainy_zombie_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.BRAINY_ZOMBIE.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> MIND_SPIDER_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "mind_spider_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.MIND_SPIDER.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> THAUMIC_SLIME_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "thaumic_slime_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.THAUMIC_SLIME.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> GIANT_BRAINY_ZOMBIE_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "giant_brainy_zombie_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.GIANT_BRAINY_ZOMBIE.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> ELDRITCH_CRAB_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "eldritch_crab_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.ELDRITCH_CRAB.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> SPELL_BAT_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "spell_bat_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.SPELL_BAT.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> CULTIST_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "cultist_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.CULTIST.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> CULTIST_KNIGHT_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "cultist_knight_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.CULTIST_KNIGHT.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> CULTIST_CLERIC_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "cultist_cleric_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.CULTIST_CLERIC.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> PECH_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "pech_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.PECH.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> TAINT_CRAWLER_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "taint_crawler_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.TAINT_CRAWLER.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> TAINT_SWARM_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "taint_swarm_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.TAINT_SWARM.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> CULTIST_LEADER_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "cultist_leader_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.CULTIST_LEADER.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> TAINTACLE_GIANT_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "taintacle_giant_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.TAINTACLE_GIANT.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> ELDRITCH_GOLEM_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "eldritch_golem_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.ELDRITCH_GOLEM.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> ELDRITCH_WARDEN_SPAWN_EGG = RegistryObject.of(RegistrationId.register(ITEMS, "eldritch_warden_spawn_egg",
            () -> new SpawnEggItem(RegistrationId.item(new Item.Properties()).spawns(ModEntities.ELDRITCH_WARDEN.get()).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.SPAWN_EGG))));
    public static final RegistryObject<Item> CREATIVE_PLACER = RegistryObject.of(RegistrationId.register(ITEMS, "creative_placer",
            ItemCreativePlacer::new));
    public static final RegistryObject<Item> CREATIVE_FLUX_SPONGE = RegistryObject.of(RegistrationId.register(ITEMS, "creative_flux_sponge",
            () -> new ItemCreativeFluxSponge(RegistrationId.item(new Item.Properties()))));

    public static final RegistryObject<Item> VISNERITEINGOT = RegistryObject.of(RegistrationId.register(ITEMS, "visnerite_ingot", () -> new ItemVisneriteIngot()));
    public static final RegistryObject<Item> VISNERITESCRAP = RegistryObject.of(RegistrationId.register(ITEMS, "visnerite_scrap", () -> new ItemVisneriteScrap()));
    public static final RegistryObject<Item> PORTAL_SCROLL = RegistryObject.of(RegistrationId.register(ITEMS, "portal_scroll", ItemPortalScroll::new));
    public static final RegistryObject<Item> NIGHTSHADE_BERRIES = RegistryObject.of(RegistrationId.register(ITEMS, "nightshade_berries",
            arcaneresearch.common.items.consumables.NightshadeBerriesItem::new));

    static {
        arcaneresearch.common.items.armor.AwakenedArmor.register(ITEMS);
        arcaneresearch.common.items.tools.AwakenedTools.register(ITEMS);
        arcaneresearch.common.items.resources.DimensionShards.register(ITEMS);
        arcaneresearch.common.items.tools.GearExtras.register(ITEMS);
        arcaneresearch.common.items.tools.IchorGear.register(ITEMS);
        arcaneresearch.common.items.resources.IchorMaterials.register(ITEMS);
        arcaneresearch.common.items.curios.IchorTrinkets.register(ITEMS);
        arcaneresearch.common.items.wands.foci.Foci.register(ITEMS);
        arcaneresearch.common.items.wands.foci.Shadowbeam.registerItem(ITEMS);
        arcaneresearch.common.necromancy.Souls.registerItems(ITEMS);
        arcaneresearch.common.blocks.misc.DarkQuartz.registerItems(ITEMS);
        arcaneresearch.common.items.tainted.TaintedItems.register(ITEMS);
    }
}
