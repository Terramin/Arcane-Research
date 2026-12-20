package arcaneresearch.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.fluids.FluidStack;
import arcaneresearch.common.lib.compat.RegistryObject;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.client.gui.screens.FocalManipulatorScreen;
import arcaneresearch.client.gui.screens.ResearchTableScreen;
import arcaneresearch.common.lib.crafting.ArcaneWandDynamicRecipe;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.common.lib.crafting.CrucibleRecipeType;
import arcaneresearch.common.lib.crafting.InfusionRecipeType;
import arcaneresearch.common.menu.ArcaneWorkbenchMenu;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.items.wands.WandItems;
import arcaneresearch.compat.jei.arcane.ArcaneWorkbenchCategory;
import arcaneresearch.compat.jei.aspect.AspectCompoundCategory;
import arcaneresearch.compat.jei.aspect.AspectIngredient;
import arcaneresearch.compat.jei.aspect.AspectIngredientRenderer;
import arcaneresearch.compat.jei.aspect.AspectSourcesCategory;
import arcaneresearch.compat.jei.crucible.CrucibleCategory;
import arcaneresearch.compat.jei.gui.ResearchGuiHandlers;
import arcaneresearch.compat.jei.infusion.InfusionCategory;
import arcaneresearch.compat.jei.multiblock.MultiblockCategory;
import arcaneresearch.discovered.note.DiscoveredNoteSetup;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModFluids;
import arcaneresearch.init.ModItems;
import arcaneresearch.init.ModMenuTypes;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@JeiPlugin
public class ArcaneresearchJEIPlugin implements IModPlugin {

    public static final Identifier PLUGIN_ID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "jei_plugin");

    public static final IRecipeType<IArcaneRecipe> ARCANE_TYPE =
            IRecipeType.create(Arcaneresearch.MODID, "arcane_workbench", IArcaneRecipe.class);
    public static final IRecipeType<CrucibleRecipeType> CRUCIBLE_TYPE =
            IRecipeType.create(Arcaneresearch.MODID, "crucible", CrucibleRecipeType.class);
    public static final IRecipeType<InfusionRecipeType> INFUSION_TYPE =
            IRecipeType.create(Arcaneresearch.MODID, "infusion", InfusionRecipeType.class);
    public static final IRecipeType<ArcaneresearchApi.BluePrint> MULTIBLOCK_TYPE =
            IRecipeType.create(Arcaneresearch.MODID, "multiblock", ArcaneresearchApi.BluePrint.class);
    public static final IRecipeType<Aspect> ASPECT_COMPOUND_TYPE =
            IRecipeType.create(Arcaneresearch.MODID, "aspect_compound", Aspect.class);
    public static final IRecipeType<AspectSourcesCategory.Sources> ASPECT_SOURCES_TYPE =
            IRecipeType.create(Arcaneresearch.MODID, "aspect_sources", AspectSourcesCategory.Sources.class);

    @Override
    public @NotNull Identifier getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerIngredients(@NotNull IModIngredientRegistration registration) {
        try {
            var all = AspectIngredient.createAll();
            if (all.isEmpty()) {
                return;
            }
            registration.register(AspectIngredient.TYPE, all,
                    new AspectIngredient.Helper(), new AspectIngredientRenderer(),
                    AspectIngredient.CODEC);
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("JEI: failed to register aspects", e);
        }
    }


    @Override
    public void registerItemSubtypes(@NotNull ISubtypeRegistration registration) {
        try {
            
            
            
            List<Item> items = new ArrayList<>();
            items.add(DiscoveredNoteSetup.getNoteItem());
            items.add(DiscoveredNoteSetup.getDiscoveryItem());
            items.add(ModBlocks.JAR_NORMAL.get().asItem());
            items.add(ModBlocks.JAR_GOLD.get().asItem());
            items.add(ModBlocks.JAR_BRASS.get().asItem());
            items.add(ModBlocks.JAR_THAUMIUM.get().asItem());
            items.add(AuraBlocks.JAR_NODE_ITEM.get());
            items.add(AuraBlocks.AURA_NODE_ITEM.get());
            items.add(ModItems.CRYSTAL_ESSENCE.get());
            items.add(ModItems.WISP_ESSENCE.get());
            items.add(ModItems.INFUSED_SEEDS.get());
            items.add(ModItems.INFUSED_GRAIN.get());
            items.add(ModItems.LABEL_FILLED.get());
            items.add(ModItems.PHIAL_EMPTY.get());
            items.add(ModItems.PHIAL_FILLED.get());
            items.add(ModFluids.LIQUID_ASPECT_BUCKET.get());
            items.add(ModItems.ELEMENTAL_PICK.get());
            items.add(ModItems.ELEMENTAL_AXE.get());
            items.add(ModItems.ELEMENTAL_SWORD.get());
            items.add(ModItems.ELEMENTAL_SHOVEL.get());
            items.add(ModItems.PRIMAL_CRUSHER.get());
            items.add(WandItems.WAND.get());
            items.add(WandItems.WAND_CAP.get());
            items.add(ModItems.GOGGLES.get());
            items.add(ModItems.CLOTH_CHEST.get());
            items.add(ModItems.CLOTH_LEGS.get());
            items.add(ModItems.CLOTH_BOOTS.get());
            items.add(ModItems.THAUMIUM_HELM.get());
            items.add(ModItems.THAUMIUM_CHEST.get());
            items.add(ModItems.THAUMIUM_LEGS.get());
            items.add(ModItems.THAUMIUM_BOOTS.get());
            items.add(ModItems.TRAVELLER_BOOTS.get());
            items.add(ModItems.FORTRESS_HELM.get());
            items.add(ModItems.FORTRESS_CHEST.get());
            items.add(ModItems.FORTRESS_LEGS.get());
            items.add(ModItems.VOID_HELM.get());
            items.add(ModItems.VOID_CHEST.get());
            items.add(ModItems.VOID_LEGS.get());
            items.add(ModItems.VOID_BOOTS.get());
            items.add(ModItems.VOID_ROBE_HELM.get());
            items.add(ModItems.VOID_ROBE_CHEST.get());
            items.add(ModItems.VOID_ROBE_LEGS.get());
            items.add(ModItems.CRIMSON_PLATE_HELM.get());
            items.add(ModItems.CRIMSON_PLATE_CHEST.get());
            items.add(ModItems.CRIMSON_PLATE_LEGS.get());
            items.add(ModItems.CRIMSON_BOOTS.get());
            items.add(ModItems.CRIMSON_ROBE_HELM.get());
            items.add(ModItems.CRIMSON_ROBE_CHEST.get());
            items.add(ModItems.CRIMSON_ROBE_LEGS.get());
            items.add(ModItems.CRIMSON_PRAETOR_HELM.get());
            items.add(ModItems.CRIMSON_PRAETOR_CHEST.get());
            items.add(ModItems.CRIMSON_PRAETOR_LEGS.get());
            items.add(ModItems.GOLEM_PLACER.get());
            for (Item item : items) {
                if (item != null && item != Items.AIR) {
                    registration.registerFromDataComponentTypes(
                            item, net.minecraft.core.component.DataComponents.CUSTOM_DATA);
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("JEI: failed to register item subtypes", e);
        }
    }
    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        IJeiHelpers jeiHelpers = registration.getJeiHelpers();
        IGuiHelper guiHelper = jeiHelpers.getGuiHelper();
        registration.addRecipeCategories(new ArcaneWorkbenchCategory(guiHelper));
        registration.addRecipeCategories(new CrucibleCategory(guiHelper));
        registration.addRecipeCategories(new InfusionCategory(guiHelper));
        registration.addRecipeCategories(new MultiblockCategory(guiHelper));
        registration.addRecipeCategories(new AspectCompoundCategory(guiHelper));
        registration.addRecipeCategories(new AspectSourcesCategory(guiHelper));
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        
        ArcaneresearchCraftingManager.invalidateCaches();
        List<Object> availableRecipes = new ArrayList<>();
        net.minecraft.world.item.crafting.RecipeAccess recipeAccess = mc.level.recipeAccess();
        if (recipeAccess instanceof RecipeManager manager) {
            for (net.minecraft.world.item.crafting.RecipeHolder<?> holder : manager.getRecipes()) {
                availableRecipes.add(holder.value());
            }
        } else {
            availableRecipes.addAll(arcaneresearch.api.internal.CommonInternals.craftingRecipeCatalogFake.values());
        }

        List<IArcaneRecipe> arcaneRecipes = new ArrayList<>();
        List<CrucibleRecipeType> crucibleRecipes = new ArrayList<>();
        List<InfusionRecipeType> infusionRecipes = new ArrayList<>();
        for (Object recipe : availableRecipes) {
            if (recipe instanceof IArcaneRecipe arcane) {
                arcaneRecipes.add(arcane);
            } else if (recipe instanceof CrucibleRecipeType crucible) {
                crucibleRecipes.add(crucible);
            } else if (recipe instanceof InfusionRecipeType infusion) {
                infusionRecipes.add(infusion);
            }
        }
        try {
            var pairs = ArcaneWandDynamicRecipe.allPairs();
            for (var r : pairs) {
                if (r != null) {
                    arcaneRecipes.add(r);
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("JEI: failed to list wand recipes", e);
        }
        if (infusionRecipes.isEmpty()) {
            infusionRecipes = arcaneresearch.api.internal.CommonInternals.craftingRecipeCatalogFake.values()
                    .stream()
                    .filter(InfusionRecipeType.class::isInstance)
                    .map(InfusionRecipeType.class::cast)
                    .toList();
        }

        List<ArcaneresearchApi.BluePrint> blueprints = new ArrayList<>();
        try {
            Map<?, ?> crafting = ArcaneresearchApi.getCraftingRecipes();
            if (crafting != null) {
                for (Object r : crafting.values()) {
                    if (r instanceof ArcaneresearchApi.BluePrint bp) {
                        blueprints.add(bp);
                    }
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("JEI: failed to list blueprints", e);
        }

        registration.addRecipes(ARCANE_TYPE, arcaneRecipes);
        registration.addRecipes(CRUCIBLE_TYPE, crucibleRecipes);
        registration.addRecipes(INFUSION_TYPE, infusionRecipes);
        registration.addRecipes(MULTIBLOCK_TYPE, blueprints);

        var compoundRecipes = AspectCompoundCategory.recipes();
        if (compoundRecipes != null) {
            registration.addRecipes(ASPECT_COMPOUND_TYPE, compoundRecipes);
        }

        var sources = AspectSourcesCategory.buildIndex();
        registration.addRecipes(ASPECT_SOURCES_TYPE, sources);

        try {
            registration.addIngredientInfo(
                    new FluidStack(ModFluids.LIQUID_ASPECT.get(), 1000),
                    NeoForgeTypes.FLUID_STACK,
                    Component.translatable("jei.arcaneresearch.liquid_aspect"));
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("JEI: failed to register liquid aspect info", e);
        }

        Arcaneresearch.LOGGER.info("JEI: Registered {} arcane, {} crucible, {} infusion, {} multiblock, {} aspects",
                arcaneRecipes.size(), crucibleRecipes.size(), infusionRecipes.size(),
                blueprints.size(), sources.size());

        try {
            ResearchGate.track(arcaneRecipes, crucibleRecipes, infusionRecipes, blueprints);
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("JEI: ResearchGate.track failed", e);
        }
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        ResearchGate.attachRuntime(jeiRuntime);
    }

    @Override
    public void registerRecipeTransferHandlers(@NotNull IRecipeTransferRegistration registration) {
        var menuType = ModMenuTypes.ARCANE_WORKBENCH.get();
        registration.addRecipeTransferHandler(
                ArcaneWorkbenchMenu.class,
                menuType,
                ARCANE_TYPE,
                1, 9,
                16, 36);
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(ResearchTableScreen.class,
                new ResearchGuiHandlers.ResearchTableHandler());
        registration.addGuiContainerHandler(FocalManipulatorScreen.class,
                new ResearchGuiHandlers.FocalManipulatorHandler());
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        addCatalystSafe(registration, ModBlocks.ARCANE_WORKBENCH, ARCANE_TYPE);
        addCatalystSafe(registration, ModBlocks.CRUCIBLE, CRUCIBLE_TYPE);
        addCatalystSafe(registration, ModBlocks.INFUSION_MATRIX, INFUSION_TYPE);
        addCatalystSafe(registration, ModItems.SALIS_MUNDUS, MULTIBLOCK_TYPE);
        addCatalystSafe(registration, ModItems.THAUMONOMICON, ASPECT_COMPOUND_TYPE);
        addCatalystSafe(registration, ModItems.THAUMONOMICON, ASPECT_SOURCES_TYPE);
    }

    private static void addCatalystSafe(IRecipeCatalystRegistration reg, RegistryObject<?> holder, IRecipeType<?> type) {
        if (reg == null || holder == null || type == null) {
            return;
        }
        try {
            Object value = holder.get();
            if (value instanceof ItemLike item) {
                reg.addCraftingStation(type, new ItemStack(item));
            }
        } catch (Exception ignored) {
        }
    }
}