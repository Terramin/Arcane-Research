package arcaneresearch;
import arcaneresearch.api.crit.CritApi;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.helper.TintHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import arcaneresearch.init.ModCreativeTabs;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModEffects;
import arcaneresearch.init.ModSounds;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModMenuTypes;
import arcaneresearch.init.ModRecipeTypes;
import arcaneresearch.init.ModRecipeSerializers;
import arcaneresearch.init.ModFeatures;
import arcaneresearch.init.ModFluids;
import arcaneresearch.init.ModStructures;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.items.casters.FocusInit;
import arcaneresearch.common.golems.GolemProperties;
import arcaneresearch.common.golems.seals.SealHandler;
import arcaneresearch.common.lib.InternalMethodHandler;
import arcaneresearch.common.config.ConfigResearch;
import arcaneresearch.common.config.ConfigAspects;
import arcaneresearch.common.config.ConfigMultiblocks;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.client.lib.events.KeyHandler;
import arcaneresearch.client.models.armor.CultistPlateArmorModel;
import arcaneresearch.client.models.armor.CultistRobeArmorModel;
import arcaneresearch.client.models.armor.FortressArmorModel;
import arcaneresearch.client.models.armor.LeaderArmorModel;
import arcaneresearch.client.models.armor.RobeArmorModel;
import arcaneresearch.client.models.armor.ThaumiumArmorModel;
import arcaneresearch.client.models.armor.VoidArmorModel;
import arcaneresearch.client.models.armor.VoidRobeArmorModel;

@Mod(Arcaneresearch.MODID)
public class Arcaneresearch {
    public static final String MODID = "arcaneresearch";
    public static final String MODNAME = "Arcaneresearch";
    public static final String VERSION = "6.2.0";
    public static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.CORE);
    private static Arcaneresearch instance;
    public Arcaneresearch(IEventBus modEventBus, net.neoforged.fml.ModContainer modContainer) {
        instance = this;
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::processIMC);
        modEventBus.addListener(this::registerIngredientTypes);
        modEventBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, this::bindEarlyItemComponents);
        modEventBus.addListener(this::registerEntityAttributes);
        ModFluids.FLUIDS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlocks.BLOCK_ITEMS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        CritApi.init(modEventBus, modContainer);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        arcaneresearch.common.items.wands.WandItems.ITEMS.register(modEventBus);
        arcaneresearch.common.entities.WandEntities.ENTITY_TYPES.register(modEventBus);
        arcaneresearch.common.blocks.aura.AuraBlocks.BLOCKS.register(modEventBus);
        arcaneresearch.common.blocks.aura.AuraBlocks.BLOCK_ITEMS.register(modEventBus);
        arcaneresearch.common.blocks.aura.AuraBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModRecipeTypes.RECIPE_TYPES.register(modEventBus);
        ModRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        arcaneresearch.init.ModLootModifiers.LOOT_MODIFIERS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModStructures.STRUCTURE_TYPES.register(modEventBus);
        ModStructures.STRUCTURE_PIECE_TYPES.register(modEventBus);
        arcaneresearch.common.world.biomes.ModBiomeSources.BIOME_SOURCES.register(modEventBus);
        NeoForge.EVENT_BUS.register(this);
        modEventBus.addListener(PacketHandler::register);

    }
    public static Arcaneresearch getInstance() {
        return instance;
    }

    private void bindEarlyItemComponents(final RegisterEvent event) {
        if (!event.getRegistryKey().equals(net.minecraft.core.registries.Registries.ITEM)) {
            return;
        }
        net.minecraft.core.Registry<net.minecraft.world.item.Item> registry =
                event.getRegistry(net.minecraft.core.registries.Registries.ITEM);
        if (registry == null) {
            return;
        }
        for (net.minecraft.world.item.Item item : registry) {
            net.minecraft.core.Holder.Reference<net.minecraft.world.item.Item> holder = item.builtInRegistryHolder();
            holder.bindComponents(new arcaneresearch.common.lib.utils.LateComponents(holder));
        }
    }
    private void registerIngredientTypes(final RegisterEvent event) {

        event.register(NeoForgeRegistries.Keys.INGREDIENT_TYPES, helper -> {
            helper.register(arcaneresearch.common.lib.crafting.CrystalAspectIngredient.TYPE_ID,
                    arcaneresearch.common.lib.crafting.CrystalAspectIngredient.Serializer.INSTANCE);
            helper.register(arcaneresearch.common.lib.crafting.InfusedGrainIngredient.TYPE_ID,
                    arcaneresearch.common.lib.crafting.InfusedGrainIngredient.Serializer.INSTANCE);
        });
    }
    private void registerEntityAttributes(final net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent event) {
        if (!event.has(net.minecraft.world.entity.EntityTypes.PLAYER,
                net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT)) {
            event.add(net.minecraft.world.entity.EntityTypes.PLAYER,
                    net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
        }
        CritApi.addPlayerAttributes(event);
    }
    private void processIMC(final InterModProcessEvent event) {
        arcaneresearch.proxies.Proxies.get().checkInterModComs(event);
    }
    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Arcaneresearch v{} | Java {} ({}) | {} {} | {} MiB max heap",
                VERSION,
                System.getProperty("java.version"), System.getProperty("java.vendor"),
                System.getProperty("os.name"), System.getProperty("os.arch"),
                Runtime.getRuntime().maxMemory() / (1024L * 1024L));
        LOGGER.info("Arcaneresearch common setup");
        ArcaneresearchApi.internalMethods = new InternalMethodHandler();
        LOGGER.info("Initialized ArcaneresearchApi internal methods");

    }
    private static boolean deferredSetupDone = false;

    public static synchronized void runDeferredSetup() {
        if (deferredSetupDone) {
            return;
        }
        deferredSetupDone = true;
            arcaneresearch.common.world.biomes.BiomeHandler.registerBiomeInfo();
            LOGGER.info("Registered Arcaneresearch biome info");
            FocusInit.registerFoci();
            LOGGER.info("Registered {} focus elements", FocusInit.getAllFocusKeys().length);
            arcaneresearch.common.items.wands.WandItems.initWands();
            arcaneresearch.common.items.wands.IchorWand.init();
            arcaneresearch.common.items.wands.TaintedWands.init();
            arcaneresearch.common.lib.aura.ScanNode.register();
            GolemProperties.registerDefaultParts();
            LOGGER.info("Registered golem parts");
            SealHandler.registerDefaultSeals();
            ConfigResearch.init();
            ConfigAspects.init();
            arcaneresearch.common.lib.events.DimensionShardAspects.registerAspects();
            arcaneresearch.common.lib.events.StoneBlockAspects.registerAspects();
            arcaneresearch.common.necromancy.Souls.registerAspects();
            arcaneresearch.common.crops.CropsSetup.registerAspects();
            arcaneresearch.common.config.ModConfig.modCompatibility();
            arcaneresearch.common.config.ConfigEntities.initPechTrades();
            arcaneresearch.common.config.ConfigBlocks.initMisc();
            arcaneresearch.common.config.ConfigItems.initMisc();
            arcaneresearch.api.items.ItemsTC.init();
            arcaneresearch.init.ModLore.init();
            arcaneresearch.common.config.ModConfig.postInitLoot();
            arcaneresearch.common.config.ConfigEntities.postInitEntitySpawns();
            ConfigMultiblocks.init();
            arcaneresearch.common.config.ConfigRecipes.registerFakeRecipes();
            arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager.registerDynamicRecipes();
            arcaneresearch.common.config.ConfigRecipes.registerSmeltingBonuses();
            arcaneresearch.common.config.ModConfig.postInitMisc();
            LOGGER.info("Arcaneresearch setup complete!");
    }
    @SubscribeEvent
    public void onProjectileImpact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (event.getRayTraceResult().getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
            return;
        }
        net.minecraft.world.entity.projectile.Projectile projectile = event.getProjectile();
        if (projectile.level().getBlockState(projectile.blockPosition())
                .getBlock() instanceof arcaneresearch.common.blocks.misc.BlockLiquidAspect) {

            event.setCanceled(true);
            projectile.setPos(event.getRayTraceResult().getLocation());
            projectile.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            projectile.needsSync = true;
        }
    }

    @SubscribeEvent
    public void onLevelLoad(net.neoforged.neoforge.event.level.LevelEvent.Load event) {
        runDeferredSetup();
    }
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        ConfigResearch.postInit();
        LOGGER.info("Arcaneresearch server starting");
    }
    @EventBusSubscriber(modid = MODID)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.WISP.get(),
                    arcaneresearch.common.entities.monster.EntityWisp.createAttributes().build());
            event.put(ModEntities.FIRE_BAT.get(),
                    arcaneresearch.common.entities.monster.EntityFireBat.createAttributes().build());
            event.put(arcaneresearch.common.entities.WandEntities.HELLBAT.get(),
                    arcaneresearch.common.entities.monster.EntityFireBat.createAttributes().build());
            event.put(ModEntities.BRAINY_ZOMBIE.get(),
                    arcaneresearch.common.entities.monster.EntityBrainyZombie.createAttributes().build());
            event.put(ModEntities.MIND_SPIDER.get(),
                    arcaneresearch.common.entities.monster.EntityMindSpider.createAttributes().build());
            event.put(ModEntities.THAUMIC_SLIME.get(),
                    arcaneresearch.common.entities.monster.EntityThaumicSlime.createAttributes().build());
            event.put(ModEntities.GIANT_BRAINY_ZOMBIE.get(),
                    arcaneresearch.common.entities.monster.EntityGiantBrainyZombie.createAttributes().build());
            event.put(ModEntities.INHABITED_ZOMBIE.get(),
                    arcaneresearch.common.entities.monster.EntityInhabitedZombie.createAttributes().build());
            event.put(ModEntities.ELDRITCH_CRAB.get(),
                    arcaneresearch.common.entities.monster.EntityEldritchCrab.createAttributes().build());
            event.put(ModEntities.SPELL_BAT.get(),
                    arcaneresearch.common.entities.monster.EntitySpellBat.createAttributes().build());
            event.put(ModEntities.TAINT_CRAWLER.get(),
                    arcaneresearch.common.entities.monster.tainted.EntityTaintCrawler.createAttributes().build());
            event.put(ModEntities.TAINT_SWARM.get(),
                    arcaneresearch.common.entities.monster.tainted.EntityTaintSwarm.createAttributes().build());
            event.put(ModEntities.TAINTACLE.get(),
                    arcaneresearch.common.entities.monster.tainted.EntityTaintacle.createAttributes().build());
            event.put(ModEntities.TAINTACLE_SMALL.get(),
                    arcaneresearch.common.entities.monster.tainted.EntityTaintacleSmall.createAttributes().build());
            event.put(ModEntities.TAINT_SEED.get(),
                    arcaneresearch.common.entities.monster.tainted.EntityTaintSeed.createAttributes().build());
            event.put(ModEntities.TAINT_SEED_PRIME.get(),
                    arcaneresearch.common.entities.monster.tainted.EntityTaintSeedPrime.createAttributes().build());
            event.put(ModEntities.ELDRITCH_GUARDIAN.get(),
                    arcaneresearch.common.entities.monster.EntityEldritchGuardian.createAttributes().build());
            event.put(ModEntities.CULTIST.get(),
                    arcaneresearch.common.entities.monster.cult.EntityCultist.createAttributes().build());
            event.put(ModEntities.CULTIST_KNIGHT.get(),
                    arcaneresearch.common.entities.monster.cult.EntityCultistKnight.createAttributes().build());
            event.put(ModEntities.CULTIST_CLERIC.get(),
                    arcaneresearch.common.entities.monster.cult.EntityCultistCleric.createAttributes().build());
            event.put(ModEntities.CULTIST_PORTAL_LESSER.get(),
                    arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser.createAttributes().build());
            event.put(ModEntities.CULTIST_LEADER.get(),
                    arcaneresearch.common.entities.monster.boss.EntityCultistLeader.createAttributes().build());
            event.put(ModEntities.TAINTACLE_GIANT.get(),
                    arcaneresearch.common.entities.monster.boss.EntityTaintacleGiant.createAttributes().build());
            event.put(ModEntities.CULTIST_PORTAL_GREATER.get(),
                    arcaneresearch.common.entities.monster.boss.EntityCultistPortalGreater.createAttributes().build());
            event.put(ModEntities.ELDRITCH_GOLEM.get(),
                    arcaneresearch.common.entities.monster.boss.EntityEldritchGolem.createAttributes().build());
            event.put(ModEntities.ELDRITCH_WARDEN.get(),
                    arcaneresearch.common.entities.monster.boss.EntityEldritchWarden.createAttributes().build());
            event.put(ModEntities.PECH.get(),
                    arcaneresearch.common.entities.monster.EntityPech.createAttributes().build());
            event.put(ModEntities.TURRET_CROSSBOW.get(),
                    arcaneresearch.common.entities.construct.EntityTurretCrossbow.createAttributes().build());
            event.put(ModEntities.TURRET_CROSSBOW_ADVANCED.get(),
                    arcaneresearch.common.entities.construct.EntityTurretCrossbowAdvanced.createAttributes().build());
            event.put(ModEntities.TURRET_FOCUS.get(),
                    arcaneresearch.common.entities.construct.EntityTurretFocus.createAttributes().build());
            event.put(ModEntities.TURRET_ELDRITCH.get(),
                    arcaneresearch.common.entities.construct.EntityTurretEldritch.createAttributes().build());
            event.put(ModEntities.ARCANE_BORE.get(),
                    arcaneresearch.common.entities.construct.EntityArcaneBore.createAttributes().build());
            event.put(ModEntities.ARCANERESEARCH_GOLEM.get(),
                    arcaneresearch.common.golems.EntityArcaneresearchGolem.createAttributes().build());
            event.put(ModEntities.PORTAL.get(),
                    arcaneresearch.common.entities.EntityPortal.createAttributes().build());
            LOGGER.info("Registered Arcaneresearch entity attributes");
        }
    }
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        public static final net.neoforged.neoforge.client.registries.DependentDeferredRegister.MenuScreen MENU_SCREENS =
                net.neoforged.neoforge.client.registries.DependentDeferredRegister.createMenuScreens(MODID);
        public static final net.neoforged.neoforge.client.registries.DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
                net.neoforged.neoforge.client.registries.DependentDeferredRegister.createEntityRenderers(MODID);
        public static final net.neoforged.neoforge.client.registries.DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
                net.neoforged.neoforge.client.registries.DependentDeferredRegister.createBlockEntityRenderers(MODID);

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static <T extends net.minecraft.world.entity.Entity> net.minecraft.client.renderer.entity.EntityRendererProvider<T> rawProvider(net.minecraft.client.renderer.entity.EntityRendererProvider provider) {
            return (net.minecraft.client.renderer.entity.EntityRendererProvider<T>) (net.minecraft.client.renderer.entity.EntityRendererProvider) provider;
        }
        public static void registerRegistries(net.neoforged.bus.api.IEventBus modBus) {
        MENU_SCREENS.register(modBus);
        ENTITY_RENDERERS.register(modBus);
        BLOCK_ENTITY_RENDERERS.register(modBus);
        ENTITY_RENDERERS.<arcaneresearch.common.golems.EntityArcaneresearchGolem>registerRenderer(ModEntities.ARCANERESEARCH_GOLEM, arcaneresearch.client.renderers.entity.GolemRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.construct.EntityTurretCrossbow>registerRenderer(ModEntities.TURRET_CROSSBOW, arcaneresearch.client.renderers.entity.TurretCrossbowRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.construct.EntityTurretCrossbowAdvanced>registerRenderer(ModEntities.TURRET_CROSSBOW_ADVANCED, arcaneresearch.client.renderers.entity.TurretCrossbowAdvancedRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.construct.EntityTurretFocus>registerRenderer(ModEntities.TURRET_FOCUS, arcaneresearch.client.renderers.entity.TurretFocusRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.construct.EntityTurretEldritch>registerRenderer(ModEntities.TURRET_ELDRITCH, arcaneresearch.client.renderers.entity.TurretEldritchRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.construct.EntityArcaneBore>registerRenderer(ModEntities.ARCANE_BORE, arcaneresearch.client.renderers.entity.ArcaneBoreRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.EntityPortal>registerRenderer(ModEntities.PORTAL, arcaneresearch.client.renderers.entity.PortalRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityPech>registerRenderer(ModEntities.PECH, arcaneresearch.client.renderers.entity.PechRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityWisp>registerRenderer(ModEntities.WISP, arcaneresearch.client.renderers.entity.WispRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.EntityFluxRift>registerRenderer(ModEntities.FLUX_RIFT, arcaneresearch.client.renderers.entity.FluxRiftRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityBrainyZombie>registerRenderer(ModEntities.BRAINY_ZOMBIE, arcaneresearch.client.renderers.entity.BrainyZombieRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityGiantBrainyZombie>registerRenderer(ModEntities.GIANT_BRAINY_ZOMBIE, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.BrainyZombieRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityThaumicSlime>registerRenderer(ModEntities.THAUMIC_SLIME, arcaneresearch.client.renderers.entity.ThaumicSlimeRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityMindSpider>registerRenderer(ModEntities.MIND_SPIDER, arcaneresearch.client.renderers.entity.MindSpiderRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityFireBat>registerRenderer(ModEntities.FIRE_BAT, arcaneresearch.client.renderers.entity.FireBatRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.cult.EntityCultist>registerRenderer(ModEntities.CULTIST, arcaneresearch.client.renderers.entity.CultistRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.cult.EntityCultistKnight>registerRenderer(ModEntities.CULTIST_KNIGHT, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.CultistRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.cult.EntityCultistCleric>registerRenderer(ModEntities.CULTIST_CLERIC, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.CultistRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.tainted.EntityTaintCrawler>registerRenderer(ModEntities.TAINT_CRAWLER, arcaneresearch.client.renderers.entity.TaintCrawlerRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.tainted.EntityTaintSwarm>registerRenderer(ModEntities.TAINT_SWARM, arcaneresearch.client.renderers.entity.TaintSwarmRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.tainted.EntityTaintacle>registerRenderer(ModEntities.TAINTACLE, arcaneresearch.client.renderers.entity.TaintacleRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.tainted.EntityTaintacleSmall>registerRenderer(ModEntities.TAINTACLE_SMALL, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.TaintacleRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.boss.EntityTaintacleGiant>registerRenderer(ModEntities.TAINTACLE_GIANT, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.TaintacleRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.tainted.EntityTaintSeed>registerRenderer(ModEntities.TAINT_SEED, arcaneresearch.client.renderers.entity.TaintSeedRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.tainted.EntityTaintSeedPrime>registerRenderer(ModEntities.TAINT_SEED_PRIME, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.TaintSeedRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityEldritchCrab>registerRenderer(ModEntities.ELDRITCH_CRAB, arcaneresearch.client.renderers.entity.EldritchCrabRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntityEldritchGuardian>registerRenderer(ModEntities.ELDRITCH_GUARDIAN, arcaneresearch.client.renderers.entity.EldritchGuardianRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.boss.EntityEldritchGolem>registerRenderer(ModEntities.ELDRITCH_GOLEM, arcaneresearch.client.renderers.entity.EldritchGolemRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.EntitySpellBat>registerRenderer(ModEntities.SPELL_BAT, arcaneresearch.client.renderers.entity.SpellBatRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ModEntities.INHABITED_ZOMBIE, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.InhabitedZombieRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.boss.EntityCultistLeader>registerRenderer(ModEntities.CULTIST_LEADER, arcaneresearch.client.renderers.entity.CultistLeaderRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser>registerRenderer(ModEntities.CULTIST_PORTAL_LESSER, arcaneresearch.client.renderers.entity.CultistPortalRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.boss.EntityCultistPortalGreater>registerRenderer(ModEntities.CULTIST_PORTAL_GREATER, arcaneresearch.client.renderers.entity.CultistPortalGreaterRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityGolemOrb>registerRenderer(ModEntities.GOLEM_ORB, arcaneresearch.client.renderers.entity.GolemOrbRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityGolemDart>registerRenderer(ModEntities.GOLEM_DART, arcaneresearch.client.renderers.entity.GolemDartRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityPrimalArrow>registerRenderer(ModEntities.PRIMAL_ARROW, arcaneresearch.client.renderers.entity.PrimalArrowRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityEldritchOrb>registerRenderer(ModEntities.ELDRITCH_ORB, arcaneresearch.client.renderers.entity.EldritchOrbRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityHomingShard>registerRenderer(ModEntities.HOMING_SHARD, arcaneresearch.client.renderers.entity.HomingShardRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityFocusMine>registerRenderer(ModEntities.FOCUS_MINE, arcaneresearch.client.renderers.entity.FocusMineRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityFocusCloud>registerRenderer(ModEntities.FOCUS_CLOUD, arcaneresearch.client.renderers.entity.FocusCloudRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityGrapple>registerRenderer(ModEntities.GRAPPLE, arcaneresearch.client.renderers.entity.GrappleRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityRiftBlast>registerRenderer(ModEntities.RIFT_BLAST, arcaneresearch.client.renderers.entity.RiftBlastRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.EntityFallingTaint>registerRenderer(ModEntities.FALLING_TAINT, arcaneresearch.client.renderers.entity.FallingTaintRenderer::new);

        ENTITY_RENDERERS.registerRenderer(ModEntities.SPECIAL_ITEM, (net.minecraft.client.renderer.entity.EntityRendererProvider<net.minecraft.world.entity.item.ItemEntity>) arcaneresearch.client.renderers.entity.SpecialItemRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ModEntities.RIFT_JAR_ITEM, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.RiftJarItemEntityRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.EntityFollowingItem>registerRenderer(ModEntities.FOLLOWING_ITEM, rawProvider((net.minecraft.client.renderer.entity.EntityRendererProvider) arcaneresearch.client.renderers.entity.SpecialItemRenderer::new));
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityFocusProjectile>registerRenderer(ModEntities.FOCUS_PROJECTILE, arcaneresearch.client.renderers.entity.NoProjectileRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityAlumentum>registerRenderer(ModEntities.ALUMENTUM, arcaneresearch.client.renderers.entity.NoProjectileRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.items.wands.foci.Shadowbeam.Beam>registerRenderer(arcaneresearch.common.items.wands.foci.Shadowbeam.BEAM, arcaneresearch.client.renderers.entity.NoProjectileRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityCausalityCollapser>registerRenderer(ModEntities.CAUSALITY_COLLAPSER, arcaneresearch.client.renderers.entity.NoProjectileRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.projectile.EntityBottleTaint>registerRenderer(ModEntities.BOTTLE_TAINT, arcaneresearch.client.renderers.entity.BottleTaintRenderer::new);
        ENTITY_RENDERERS.<arcaneresearch.common.entities.monster.boss.EntityEldritchWarden>registerRenderer(ModEntities.ELDRITCH_WARDEN, arcaneresearch.client.renderers.entity.EldritchWardenRenderer::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.GOLEM_BUILDER, arcaneresearch.client.gui.screens.GolemBuilderScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.ARCANE_WORKBENCH, arcaneresearch.client.gui.screens.ArcaneWorkbenchScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.THAUMATORIUM, arcaneresearch.client.gui.screens.ThaumatoriumScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.SMELTER, arcaneresearch.client.gui.screens.SmelterScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.RESEARCH_TABLE, arcaneresearch.client.gui.screens.ResearchTableScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.DECONSTRUCTION_TABLE, arcaneresearch.client.gui.screens.DeconstructScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.FOCAL_MANIPULATOR, arcaneresearch.client.gui.screens.FocalManipulatorScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.FOCUS_POUCH, arcaneresearch.client.gui.screens.FocusPouchScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.HAND_MIRROR, arcaneresearch.client.gui.screens.HandMirrorScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.POTION_SPRAYER, arcaneresearch.client.gui.screens.PotionSprayerScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.SPA, arcaneresearch.client.gui.screens.SpaScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.VOID_SIPHON, arcaneresearch.client.gui.screens.VoidSiphonScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.TURRET_BASIC, arcaneresearch.client.gui.screens.TurretScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.TURRET_ADVANCED, arcaneresearch.client.gui.screens.TurretScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.TURRET_FOCUS, arcaneresearch.client.gui.screens.TurretFocusScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.ARCANE_BORE, arcaneresearch.client.gui.screens.ArcaneBoreScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.PECH_TRADING, arcaneresearch.client.gui.screens.PechScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.HUNGRY_CHEST, arcaneresearch.client.gui.screens.HungryChestScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.LOGISTICS, arcaneresearch.client.gui.screens.LogisticsScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.SEAL, arcaneresearch.client.gui.screens.SealScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.AURA_TOTEM, arcaneresearch.client.gui.screens.AuraTotemScreen::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlockEntities.SIGN, net.minecraft.client.renderer.blockentity.StandingSignRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileJarFillable, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileJarFillable>>registerRenderer(ModBlockEntities.JAR, arcaneresearch.client.renderers.tile.JarRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.DeconstructTile, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.DeconstructTile>>registerRenderer(ModBlockEntities.DECONSTRUCTION_TABLE, arcaneresearch.client.renderers.tile.DeconstructTileRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_PORTAL, arcaneresearch.client.renderers.tile.EldritchPortalRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_ALTAR, arcaneresearch.client.renderers.tile.EldritchAltarRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_OBELISK, arcaneresearch.client.renderers.tile.EldritchObeliskRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_CAP, arcaneresearch.client.renderers.tile.EldritchCapRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_CRAB, arcaneresearch.client.renderers.tile.EldritchCrabRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileJarFillable, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileJarFillable>>registerRenderer(ModBlockEntities.JAR_VOID, arcaneresearch.client.renderers.tile.JarRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileRiftJar, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileRiftJar>>registerRenderer(ModBlockEntities.RIFT_JAR, arcaneresearch.client.renderers.tile.RiftJarRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.TileArcaneresearch, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.TileArcaneresearch>>registerRenderer(ModBlockEntities.RIFT_MOVER_INPUT, arcaneresearch.client.renderers.tile.RiftMoverRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlockEntities.RIFT_MOVER_OUTPUT, arcaneresearch.client.renderers.tile.RiftMoverOutputRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TilePedestal, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TilePedestal>>registerRenderer(ModBlockEntities.PEDESTAL, arcaneresearch.client.renderers.tile.PedestalRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileRechargePedestal, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileRechargePedestal>>registerRenderer(ModBlockEntities.RECHARGE_PEDESTAL, arcaneresearch.client.renderers.tile.RechargePedestalRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileCrucible, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileCrucible>>registerRenderer(ModBlockEntities.CRUCIBLE, arcaneresearch.client.renderers.tile.CrucibleRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileInfusionMatrix, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileInfusionMatrix>>registerRenderer(ModBlockEntities.INFUSION_MATRIX, arcaneresearch.client.renderers.tile.InfusionMatrixRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileResearchTable, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileResearchTable>>registerRenderer(ModBlockEntities.RESEARCH_TABLE, arcaneresearch.client.renderers.tile.ResearchTableRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileCentrifuge, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileCentrifuge>>registerRenderer(ModBlockEntities.CENTRIFUGE, arcaneresearch.client.renderers.tile.CentrifugeRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileAlembic, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileAlembic>>registerRenderer(ModBlockEntities.ALEMBIC, arcaneresearch.client.renderers.tile.AlembicRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileBellows, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileBellows>>registerRenderer(ModBlockEntities.BELLOWS, arcaneresearch.client.renderers.tile.BellowsRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileGolemBuilder, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileGolemBuilder>>registerRenderer(ModBlockEntities.GOLEM_BUILDER, arcaneresearch.client.renderers.tile.GolemBuilderRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileMirror, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileMirror>>registerRenderer(ModBlockEntities.MIRROR_ITEM, arcaneresearch.client.renderers.tile.MirrorRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileMirrorEssentia, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileMirrorEssentia>>registerRenderer(ModBlockEntities.MIRROR_ESSENTIA, arcaneresearch.client.renderers.tile.EssentiaMirrorRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.misc.TileStarfieldGlass, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.misc.TileStarfieldGlass>>registerRenderer(ModBlockEntities.STARFIELD_GLASS, arcaneresearch.client.renderers.tile.StarfieldGlassRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileTubeValve, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileTubeValve>>registerRenderer(ModBlockEntities.TUBE_VALVE, arcaneresearch.client.renderers.tile.TubeValveRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileTubeBuffer, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileTubeBuffer>>registerRenderer(ModBlockEntities.TUBE_BUFFER, arcaneresearch.client.renderers.tile.TubeBufferRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileTubeOneway, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileTubeOneway>>registerRenderer(ModBlockEntities.TUBE_ONEWAY, arcaneresearch.client.renderers.tile.TubeOnewayRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.essentia.TileJarBrain, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.essentia.TileJarBrain>>registerRenderer(ModBlockEntities.JAR_BRAIN, arcaneresearch.client.renderers.tile.JarBrainRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.misc.TileBanner, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.misc.TileBanner>>registerRenderer(ModBlockEntities.BANNER, arcaneresearch.client.renderers.tile.BannerRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileHungryChest, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileHungryChest>>registerRenderer(ModBlockEntities.HUNGRY_CHEST, arcaneresearch.client.renderers.tile.HungryChestRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileVoidSiphon, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileVoidSiphon>>registerRenderer(ModBlockEntities.VOID_SIPHON, arcaneresearch.client.renderers.tile.VoidSiphonRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileDioptra, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileDioptra>>registerRenderer(ModBlockEntities.DIOPTRA, arcaneresearch.client.renderers.tile.DioptraRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.devices.TileRiftMonitor, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.devices.TileRiftMonitor>>registerRenderer(ModBlockEntities.RIFT_MONITOR, arcaneresearch.client.renderers.tile.RiftMonitorRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.blocks.misc.Funnel.FunnelBlockEntity, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.blocks.misc.Funnel.FunnelBlockEntity>>registerRenderer(ModBlockEntities.FUNNEL, arcaneresearch.client.renderers.tile.FunnelRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileFocalManipulator, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileFocalManipulator>>registerRenderer(ModBlockEntities.FOCAL_MANIPULATOR, arcaneresearch.client.renderers.tile.FocalManipulatorRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.misc.TileHole, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.misc.TileHole>>registerRenderer(ModBlockEntities.HOLE, arcaneresearch.client.renderers.tile.HoleRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TilePatternCrafter, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TilePatternCrafter>>registerRenderer(ModBlockEntities.PATTERN_CRAFTER, arcaneresearch.client.renderers.tile.PatternCrafterRenderer::new);
        BLOCK_ENTITY_RENDERERS.<arcaneresearch.common.tiles.crafting.TileThaumatorium, arcaneresearch.client.renderers.compat.ARBlockEntityRenderState<arcaneresearch.common.tiles.crafting.TileThaumatorium>>registerRenderer(ModBlockEntities.THAUMATORIUM, arcaneresearch.client.renderers.tile.ThaumatoriumRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.NODE_CONVERTER, arcaneresearch.client.renderers.tile.NodeConverterRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.STABILIZER_TILE, arcaneresearch.client.renderers.tile.StabilizerRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.TRANSDUCER_TILE, arcaneresearch.client.renderers.tile.TransducerRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.ENERGIZED_NODE, arcaneresearch.client.renderers.tile.EnergizedNodeRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(arcaneresearch.common.blocks.aura.AuraBlockEntities.VIS_RELAY, arcaneresearch.client.renderers.tile.VisRelayRenderer::new);
    }

        @SubscribeEvent
        public static void onAddPackFinders(AddPackFindersEvent event) {
            if (event.getPackType() != PackType.CLIENT_RESOURCES) {
                return;
            }

            try {
                net.neoforged.neoforgespi.locating.IModFile modFile = net.neoforged.fml.ModList.get()
                        .getModContainerById(MODID)
                        .map(container -> container.getModInfo().getOwningFile().getFile())
                        .orElse(null);
                if (modFile == null
                        || !modFile.getContents().containsFile("resourcepacks/legacy-textures/pack.mcmeta")) {
                    LOGGER.info("Arcaneresearch legacy textures pack is not shipped in this jar");
                    return;
                }
                event.addPackFinders(
                        net.minecraft.resources.Identifier.fromNamespaceAndPath(MODID, "resourcepacks/legacy-textures"),
                        PackType.CLIENT_RESOURCES,
                        net.minecraft.network.chat.Component.literal("Arcaneresearch Legacy Textures"),
                        net.minecraft.server.packs.repository.PackSource.BUILT_IN,
                        false,
                        net.minecraft.server.packs.repository.Pack.Position.TOP);
                LOGGER.info("Registered Arcaneresearch legacy textures pack");
            } catch (Exception e) {
                LOGGER.error("Failed to register legacy textures pack", e);
            }
        }
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("Arcaneresearch client setup");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
            event.enqueueWork(() -> {

                arcaneresearch.common.items.wands.foci.Foci.XpDrainFocus.useClientTicks(() -> {
                    Minecraft mc = Minecraft.getInstance();
                    return mc.player != null ? mc.player.tickCount : 0;
                });
            });
        }
        @SubscribeEvent
        public static void onRegisterLayerDefinitions(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.JarNodeModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.JarNodeModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.armor.GogglesHeadModel.LAYER_LOCATION,
                arcaneresearch.client.models.armor.GogglesHeadModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.armor.GogglesHeadModel.EMPTY_ARMOR_LAYER_LOCATION,
                arcaneresearch.client.models.armor.GogglesHeadModel::createEmptyArmorLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.GolemModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.GolemModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.CrossbowModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.CrossbowModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.ArcaneBoreModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.ArcaneBoreModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.PechModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.PechModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.TaintacleModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.TaintacleModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.TaintSeedModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.TaintSeedModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.EldritchGolemModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.EldritchGolemModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.EldritchCrabModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.EldritchCrabModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.EldritchGuardianModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.EldritchGuardianModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.FireBatModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.FireBatModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.SpellBatModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.SpellBatModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.GrapplerModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.GrapplerModel::createBodyLayer
            );
            event.registerLayerDefinition(
                LeaderArmorModel.LAYER_LOCATION,
                LeaderArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                FortressArmorModel.LAYER_LOCATION,
                FortressArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                CultistRobeArmorModel.LAYER_LOCATION,
                CultistRobeArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                CultistPlateArmorModel.LAYER_LOCATION,
                CultistPlateArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                ThaumiumArmorModel.LAYER_LOCATION,
                ThaumiumArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                ThaumiumArmorModel.INNER_LAYER_LOCATION,
                ThaumiumArmorModel::createInnerBodyLayer
            );
            event.registerLayerDefinition(
                VoidArmorModel.LAYER_LOCATION,
                VoidArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                VoidArmorModel.INNER_LAYER_LOCATION,
                VoidArmorModel::createInnerBodyLayer
            );
            event.registerLayerDefinition(
                VoidRobeArmorModel.LAYER_LOCATION,
                VoidRobeArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                RobeArmorModel.LAYER_LOCATION,
                RobeArmorModel::createBodyLayer
            );
            event.registerLayerDefinition(
                RobeArmorModel.INNER_LAYER_LOCATION,
                RobeArmorModel::createInnerBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.JarModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.JarModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.CentrifugeModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.CentrifugeModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.BellowsModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.BellowsModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.BellowsNozzleModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.BellowsNozzleModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.TubeValveModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.TubeValveModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.BrainModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.BrainModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.BannerModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.BannerModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.block.ResearchTableModel.LAYER_LOCATION,
                arcaneresearch.client.models.block.ResearchTableModel::createBodyLayer
            );
            event.registerLayerDefinition(
                arcaneresearch.client.models.entity.PortalModel.LAYER_LOCATION,
                arcaneresearch.client.models.entity.PortalModel::createBodyLayer
            );

            LOGGER.info("Registered Arcaneresearch model layers");
        }

        @SubscribeEvent
        public static void onRegisterKeyMappings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
            KeyHandler.registerKeyMappings(event);
        }
        @SubscribeEvent
        public static void onRegisterTooltipComponents(
                net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) {
            arcaneresearch.client.lib.events.AspectTooltipEvents.registerFactory(event);
        }
        @SubscribeEvent
        public static void onModifyBakingResult(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event) {
            try {
                arcaneresearch.client.models.block.CrystalBakedModel crystalModel =
                        new arcaneresearch.client.models.block.CrystalBakedModel(
                                event.getBlockAtlasPreparations().getSprite(
                                        arcaneresearch.client.renderers.block.CrystalModel.TEXTURE_LOCATION));
                int replaced = 0;

                for (java.util.Map.Entry<BlockState,
                        net.minecraft.client.renderer.block.dispatch.BlockStateModel> entry
                        : event.getBakingResult().blockStateModels().entrySet()) {
                    if (entry.getKey().getBlock() instanceof arcaneresearch.common.blocks.world.ore.BlockCrystalBase) {
                        entry.setValue(new CrystalBlockStateModel(crystalModel));
                        replaced++;
                    }
                }
                LOGGER.info("Replaced {} crystal block state models with CrystalBakedModel adapter", replaced);

            } catch (Exception e) {
                LOGGER.error("Failed to install CrystalBakedModel", e);
            }
        }

        private record CrystalBlockStateModel(arcaneresearch.client.models.block.CrystalBakedModel crystal)
                implements net.minecraft.client.renderer.block.dispatch.BlockStateModel {
            @Override
            public void collectParts(net.minecraft.util.RandomSource random,
                                     java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> output) {

            }

            @Override
            public void collectParts(net.minecraft.client.renderer.block.BlockAndTintGetter level,
                                     net.minecraft.core.BlockPos pos,
                                     BlockState state,
                                     net.minecraft.util.RandomSource random,
                                     java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> output) {
                output.add(new CrystalPart(crystal, level, pos, state, random.nextLong()));
            }

            @Override
            public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
                return CrystalPart.particle(crystal);
            }

            @Override
            public int materialFlags() {
                return 0;
            }
        }

        private record CrystalPart(java.util.List<net.minecraft.client.resources.model.geometry.BakedQuad> quads,
                                   net.minecraft.client.resources.model.sprite.Material.Baked particle)
                implements net.minecraft.client.renderer.block.dispatch.BlockStateModelPart {
            CrystalPart(arcaneresearch.client.models.block.CrystalBakedModel crystal,
                        BlockAndTintGetter level,
                        BlockPos pos,
                        BlockState state,
                        long seed) {
                this(crystal.getQuads(state, null, net.minecraft.util.RandomSource.create(seed), level, pos).stream()
                                .filter(java.util.Objects::nonNull).toList(),
                        particle(crystal));
            }

            private static net.minecraft.client.resources.model.sprite.Material.Baked particle(
                    arcaneresearch.client.models.block.CrystalBakedModel crystal) {
                net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = crystal.getParticleTexture();
                if (sprite == null) {
                    sprite = Minecraft.getInstance().getAtlasManager()
                            .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
                            .missingSprite();
                }
                return new net.minecraft.client.resources.model.sprite.Material.Baked(sprite, false);
            }

            @Override
            public java.util.List<net.minecraft.client.resources.model.geometry.BakedQuad> getQuads(
                    net.minecraft.core.Direction direction) {

                return direction == null ? quads : java.util.List.of();
            }

            @Override
            public boolean useAmbientOcclusion() {
                return true;
            }

            @Override
            public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
                return particle;
            }

            @Override
            public int materialFlags() {
                return 0;
            }
        }

        private record IndexedBlockTint(int tintIndex, BlockColor color) implements BlockTintSource {
            @Override
            public int color(BlockState state) {
                return color.color(state, null, null, tintIndex);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return color.color(state, level, pos, tintIndex);
            }
        }

        @FunctionalInterface
        private interface BlockColor {
            int color(BlockState state, BlockAndTintGetter level, BlockPos pos, int tintIndex);
        }

        private static java.util.List<BlockTintSource> tintLayers(int layers, BlockColor color) {
            java.util.List<BlockTintSource> sources = new java.util.ArrayList<>(layers);
            for (int i = 0; i < layers; i++) {
                sources.add(new IndexedBlockTint(i, color));
            }
            return java.util.List.copyOf(sources);
        }

        @SubscribeEvent
        public static void onRegisterBlockTintSources(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources event) {
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    arcaneresearch.api.aspects.Aspect aspect = null;
                    if (level != null && pos != null
                            && level.getBlockEntity(pos) instanceof arcaneresearch.common.crops.InfusedGrainBlockEntity grain) {
                        aspect = grain.getAspect();
                    }
                    if (aspect == null) {
                        arcaneresearch.common.crops.CropKind kind = state.getValue(
                                arcaneresearch.common.crops.InfusedGrainBlock.KIND);
                        aspect = switch (kind) {
                            case AER -> arcaneresearch.api.aspects.Aspect.AIR;
                            case IGNIS -> arcaneresearch.api.aspects.Aspect.FIRE;
                            case AQUA -> arcaneresearch.api.aspects.Aspect.WATER;
                            case TERRA -> arcaneresearch.api.aspects.Aspect.EARTH;
                            case ORDO -> arcaneresearch.api.aspects.Aspect.ORDER;
                            case PERDITIO -> arcaneresearch.api.aspects.Aspect.ENTROPY;
                            default -> arcaneresearch.api.aspects.Aspect.PLANT;
                        };
                    }
                    return tintIndex == 0 ? aspect.getColor() : 0xFFFFFF;
                }),
                ModBlocks.INFUSED_GRAIN.get());
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    if (state.getBlock() instanceof arcaneresearch.common.blocks.world.ore.BlockCrystalBase crystal) {
                        return 0xFF000000 | crystal.getColor();
                    }
                    return 0xFFFFFFFF;
                }),
                ModBlocks.CRYSTAL_AIR.get(),
                ModBlocks.CRYSTAL_FIRE.get(),
                ModBlocks.CRYSTAL_WATER.get(),
                ModBlocks.CRYSTAL_EARTH.get(),
                ModBlocks.CRYSTAL_ORDER.get(),
                ModBlocks.CRYSTAL_ENTROPY.get(),
                ModBlocks.CRYSTAL_FLUX.get(),
                ModBlocks.CRYSTAL_NETHER.get(),
                ModBlocks.CRYSTAL_ENDER.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    if (state.getBlock() instanceof arcaneresearch.common.blocks.basic.BlockCandle candle) {
                        return TintHelper.dyeMapColor(candle.getColor());
                    }
                    return 0xFFFFFF;
                }),
                ModBlocks.CANDLE_WHITE.get(),
                ModBlocks.CANDLE_ORANGE.get(),
                ModBlocks.CANDLE_MAGENTA.get(),
                ModBlocks.CANDLE_LIGHT_BLUE.get(),
                ModBlocks.CANDLE_YELLOW.get(),
                ModBlocks.CANDLE_LIME.get(),
                ModBlocks.CANDLE_PINK.get(),
                ModBlocks.CANDLE_GRAY.get(),
                ModBlocks.CANDLE_LIGHT_GRAY.get(),
                ModBlocks.CANDLE_CYAN.get(),
                ModBlocks.CANDLE_PURPLE.get(),
                ModBlocks.CANDLE_BLUE.get(),
                ModBlocks.CANDLE_BROWN.get(),
                ModBlocks.CANDLE_GREEN.get(),
                ModBlocks.CANDLE_RED.get(),
                ModBlocks.CANDLE_BLACK.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    if (tintIndex == 0 && level != null && pos != null
                            && level.getBlockEntity(pos) instanceof arcaneresearch.common.tiles.devices.TileStabilizer stabilizer) {
                        return arcaneresearch.common.blocks.devices.BlockStabilizer.colorMultiplier(stabilizer.getEnergy());
                    }
                    return tintIndex == 0
                            ? arcaneresearch.common.blocks.devices.BlockStabilizer.colorMultiplier(0)
                            : 0xFFFFFF;
                }),
                ModBlocks.STABILIZER.get()
            );
            event.register(
                tintLayers(3, (state, level, pos, tintIndex) -> {
                    if (state.getBlock() instanceof arcaneresearch.common.blocks.basic.BlockBannerTC banner) {
                        net.minecraft.world.item.DyeColor dye = banner.getDyeColor();
                        return dye != null ? TintHelper.dyeMapColor(dye)
                                : net.minecraft.world.level.material.MapColor.COLOR_RED.col;
                    }
                    return 0xFFFFFF;
                }),
                ModBlocks.BANNER_WHITE.get(),
                ModBlocks.BANNER_ORANGE.get(),
                ModBlocks.BANNER_MAGENTA.get(),
                ModBlocks.BANNER_LIGHT_BLUE.get(),
                ModBlocks.BANNER_YELLOW.get(),
                ModBlocks.BANNER_LIME.get(),
                ModBlocks.BANNER_PINK.get(),
                ModBlocks.BANNER_GRAY.get(),
                ModBlocks.BANNER_LIGHT_GRAY.get(),
                ModBlocks.BANNER_CYAN.get(),
                ModBlocks.BANNER_PURPLE.get(),
                ModBlocks.BANNER_BLUE.get(),
                ModBlocks.BANNER_BROWN.get(),
                ModBlocks.BANNER_GREEN.get(),
                ModBlocks.BANNER_RED.get(),
                ModBlocks.BANNER_BLACK.get(),
                ModBlocks.BANNER_CRIMSON_CULT.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    if (level != null && pos != null) {
                        return net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos);
                    }
                    return net.minecraft.world.level.GrassColor.get(0.5D, 1.0D);
                }),
                ModBlocks.GRASS_AMBIENT.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) ->
                        TintHelper.nitorBlockColor(state)),
                ModBlocks.NITOR_WHITE.get(),
                ModBlocks.NITOR_ORANGE.get(),
                ModBlocks.NITOR_MAGENTA.get(),
                ModBlocks.NITOR_LIGHT_BLUE.get(),
                ModBlocks.NITOR_YELLOW.get(),
                ModBlocks.NITOR_LIME.get(),
                ModBlocks.NITOR_PINK.get(),
                ModBlocks.NITOR_GRAY.get(),
                ModBlocks.NITOR_LIGHT_GRAY.get(),
                ModBlocks.NITOR_CYAN.get(),
                ModBlocks.NITOR_PURPLE.get(),
                ModBlocks.NITOR_BLUE.get(),
                ModBlocks.NITOR_BROWN.get(),
                ModBlocks.NITOR_GREEN.get(),
                ModBlocks.NITOR_RED.get(),
                ModBlocks.NITOR_BLACK.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    if (state.getBlock() == ModBlocks.SILVERWOOD_LEAVES.get()) {
                        return 0xFFFFFF;
                    }
                    if (level != null && pos != null) {
                        return net.minecraft.client.renderer.BiomeColors.getAverageFoliageColor(level, pos);
                    }
                    return net.minecraft.world.level.FoliageColor.get(0.5D, 1.0D);
                }),
                ModBlocks.GREATWOOD_LEAVES.get(),
                ModBlocks.SILVERWOOD_LEAVES.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) -> {
                    if (tintIndex == 1 && level != null && pos != null
                            && state.getBlock() instanceof arcaneresearch.common.blocks.essentia.BlockTube
                            && level.getBlockEntity(pos) instanceof arcaneresearch.common.tiles.essentia.TileTubeFilter filter
                            && filter.aspectFilter != null) {
                        return filter.aspectFilter.getColor();
                    }
                    return 0xFFFFFF;
                }),
                ModBlocks.TUBE_FILTER.get()
            );
            event.register(
                tintLayers(2, (state, level, pos, tintIndex) ->
                        TintHelper.inlayChargeColor(state, tintIndex)),
                ModBlocks.INLAY.get()
            );
            LOGGER.info("Registered Arcaneresearch block tint sources");
        }
    }
}
