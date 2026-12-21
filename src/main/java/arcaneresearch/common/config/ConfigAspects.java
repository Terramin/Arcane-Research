package arcaneresearch.common.config;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.AspectRegistryEvent;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModFluids;
import arcaneresearch.common.items.wands.WandItems;
import arcaneresearch.init.ModItems;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
public class ConfigAspects {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RESEARCH);

    private static java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.BrewingRecipe>> brewingRecipes =
            java.util.List.of();
    public static void init() {
        registerItemAspects();
        registerEntityAspects();
        registerArcaneresearchItems();
        registerNewContentAspects();
        registerMissingModAspects();
        registerNewVanillaEquipmentAspects();
        AspectRegistryEvent are = new AspectRegistryEvent();
        NeoForge.EVENT_BUS.post(are);
    }
    private static void registerEntityAspects() {
        ArcaneresearchApi.registerEntityTag("minecraft:zombie", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:husk", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 10).add(Aspect.FIRE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:giant", new AspectList().add(Aspect.UNDEAD, 25).add(Aspect.MAN, 15).add(Aspect.EARTH, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:skeleton", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:wither_skeleton", new AspectList().add(Aspect.UNDEAD, 25).add(Aspect.MAN, 5).add(Aspect.ENTROPY, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:creeper", new AspectList().add(Aspect.PLANT, 15).add(Aspect.FIRE, 15).add(Aspect.ENERGY, 15), new ArcaneresearchApi.EntityTagsNBT("powered", (byte) 1));
        ArcaneresearchApi.registerEntityTag("minecraft:creeper", new AspectList().add(Aspect.PLANT, 15).add(Aspect.FIRE, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:horse", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:donkey", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:mule", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:skeleton_horse", new AspectList().add(Aspect.BEAST, 5).add(Aspect.UNDEAD, 10).add(Aspect.EARTH, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:zombie_horse", new AspectList().add(Aspect.BEAST, 10).add(Aspect.UNDEAD, 5).add(Aspect.EARTH, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:pig", new AspectList().add(Aspect.BEAST, 10).add(Aspect.EARTH, 10).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:experience_orb", new AspectList().add(Aspect.MIND, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:sheep", new AspectList().add(Aspect.BEAST, 10).add(Aspect.EARTH, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:cow", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:mooshroom", new AspectList().add(Aspect.BEAST, 15).add(Aspect.PLANT, 15).add(Aspect.EARTH, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:snow_golem", new AspectList().add(Aspect.COLD, 10).add(Aspect.MAN, 5).add(Aspect.MECHANISM, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:ocelot", new AspectList().add(Aspect.BEAST, 10).add(Aspect.ENTROPY, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:chicken", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:squid", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:wolf", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 10).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:bat", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:spider", new AspectList().add(Aspect.BEAST, 10).add(Aspect.ENTROPY, 10).add(Aspect.TRAP, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:slime", new AspectList().add(Aspect.LIFE, 10).add(Aspect.WATER, 10).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:ghast", new AspectList().add(Aspect.UNDEAD, 15).add(Aspect.FIRE, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:zombified_piglin", new AspectList().add(Aspect.UNDEAD, 15).add(Aspect.FIRE, 15).add(Aspect.BEAST, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:enderman", new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MOTION, 15).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:cave_spider", new AspectList().add(Aspect.BEAST, 5).add(Aspect.DEATH, 10).add(Aspect.TRAP, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:silverfish", new AspectList().add(Aspect.BEAST, 5).add(Aspect.EARTH, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:blaze", new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.FIRE, 15).add(Aspect.FLIGHT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:magma_cube", new AspectList().add(Aspect.WATER, 5).add(Aspect.FIRE, 10).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:ender_dragon", new AspectList().add(Aspect.ELDRITCH, 50).add(Aspect.BEAST, 30).add(Aspect.ENTROPY, 50).add(Aspect.FLIGHT, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:wither", new AspectList().add(Aspect.UNDEAD, 50).add(Aspect.ENTROPY, 25).add(Aspect.FIRE, 25));
        ArcaneresearchApi.registerEntityTag("minecraft:witch", new AspectList().add(Aspect.MAN, 15).add(Aspect.MAGIC, 5).add(Aspect.ALCHEMY, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:villager", new AspectList().add(Aspect.MAN, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:iron_golem", new AspectList().add(Aspect.METAL, 15).add(Aspect.MAN, 5).add(Aspect.MECHANISM, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:end_crystal", new AspectList().add(Aspect.ELDRITCH, 15).add(Aspect.AURA, 15).add(Aspect.LIFE, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:guardian", new AspectList().add(Aspect.BEAST, 10).add(Aspect.ELDRITCH, 10).add(Aspect.WATER, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:elder_guardian", new AspectList().add(Aspect.BEAST, 10).add(Aspect.ELDRITCH, 15).add(Aspect.WATER, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:rabbit", new AspectList().add(Aspect.BEAST, 5).add(Aspect.EARTH, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:endermite", new AspectList().add(Aspect.BEAST, 5).add(Aspect.ELDRITCH, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:polar_bear", new AspectList().add(Aspect.BEAST, 15).add(Aspect.COLD, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:shulker", new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.TRAP, 5).add(Aspect.FLIGHT, 5).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:evoker", new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.MAGIC, 5).add(Aspect.MAN, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:vindicator", new AspectList().add(Aspect.AVERSION, 5).add(Aspect.MAGIC, 5).add(Aspect.MAN, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:illusioner", new AspectList().add(Aspect.SENSES, 5).add(Aspect.MAGIC, 5).add(Aspect.MAN, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:llama", new AspectList().add(Aspect.BEAST, 15).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:parrot", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:stray", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 5).add(Aspect.TRAP, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:vex", new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.FLIGHT, 5).add(Aspect.MAGIC, 5).add(Aspect.MAN, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:flux_rift", new AspectList().add(Aspect.FLUX, 20).add(Aspect.ELDRITCH, 20).add(Aspect.AURA, 20));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:fire_bat", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.FIRE, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:spell_bat", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.MAGIC, 10).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:wand_hellbat", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.FIRE, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:pech", new AspectList().add(Aspect.MAN, 10).add(Aspect.AURA, 5).add(Aspect.EXCHANGE, 10).add(Aspect.DESIRE, 5), new ArcaneresearchApi.EntityTagsNBT("PechType", (byte) 0));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:pech", new AspectList().add(Aspect.MAN, 10).add(Aspect.AURA, 5).add(Aspect.EXCHANGE, 10).add(Aspect.AVERSION, 5), new ArcaneresearchApi.EntityTagsNBT("PechType", (byte) 1));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:pech", new AspectList().add(Aspect.MAN, 10).add(Aspect.AURA, 5).add(Aspect.EXCHANGE, 10).add(Aspect.MAGIC, 5), new ArcaneresearchApi.EntityTagsNBT("PechType", (byte) 2));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:pech", new AspectList().add(Aspect.MAN, 10).add(Aspect.AURA, 5).add(Aspect.EXCHANGE, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:thaumic_slime", new AspectList().add(Aspect.LIFE, 5).add(Aspect.WATER, 5).add(Aspect.FLUX, 5).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:brainy_zombie", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 10).add(Aspect.MIND, 5).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:giant_brainy_zombie", new AspectList().add(Aspect.UNDEAD, 25).add(Aspect.MAN, 15).add(Aspect.MIND, 5).add(Aspect.AVERSION, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taintacle", new AspectList().add(Aspect.FLUX, 15).add(Aspect.BEAST, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taint_seed", new AspectList().add(Aspect.FLUX, 20).add(Aspect.AURA, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taint_seed_prime", new AspectList().add(Aspect.FLUX, 25).add(Aspect.AURA, 15).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taintacle_small", new AspectList().add(Aspect.FLUX, 5).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taint_swarm", new AspectList().add(Aspect.FLUX, 15).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:mind_spider", new AspectList().add(Aspect.FLUX, 5).add(Aspect.FIRE, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:eldritch_guardian", new AspectList().add(Aspect.ELDRITCH, 20).add(Aspect.DEATH, 20).add(Aspect.UNDEAD, 20));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:cultist_knight", new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.MAN, 15).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:cultist_cleric", new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.MAN, 15).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:cultist", new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.MAN, 15).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:cultist_portal_lesser", new AspectList().add(Aspect.ELDRITCH, 15).add(Aspect.DARKNESS, 10).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:cultist_portal_greater", new AspectList().add(Aspect.ELDRITCH, 30).add(Aspect.DARKNESS, 20).add(Aspect.MOTION, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taint_crawler", new AspectList().add(Aspect.FLUX, 10).add(Aspect.BEAST, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:turret_crossbow", new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.MOTION, 5).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:turret_crossbow_advanced", new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.MOTION, 10).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:turret_focus", new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.AURA, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:turret_eldritch", new AspectList().add(Aspect.ELDRITCH, 20).add(Aspect.MECHANISM, 15).add(Aspect.AURA, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:arcane_bore", new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.EARTH, 10).add(Aspect.MOTION, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:eldritch_crab", new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.BEAST, 10).add(Aspect.TRAP, 10));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:inhabited_zombie", new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.UNDEAD, 10).add(Aspect.MAN, 5));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:eldritch_warden", new AspectList().add(Aspect.ELDRITCH, 40).add(Aspect.DEATH, 40).add(Aspect.UNDEAD, 40));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:eldritch_golem", new AspectList().add(Aspect.ELDRITCH, 40).add(Aspect.ENERGY, 40).add(Aspect.MECHANISM, 40));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:cultist_leader", new AspectList().add(Aspect.ELDRITCH, 40).add(Aspect.AVERSION, 40).add(Aspect.MAN, 40));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:taintacle_giant", new AspectList().add(Aspect.ELDRITCH, 40).add(Aspect.BEAST, 40).add(Aspect.FLUX, 40));
        ArcaneresearchApi.registerEntityTag("arcaneresearch:arcaneresearch_golem", new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.MAN, 10).add(Aspect.MOTION, 10));
        for (Aspect tag : Aspect.aspects.values()) {
            ArcaneresearchApi.registerEntityTag("arcaneresearch:wisp", new AspectList().add(tag, 5).add(Aspect.AURA, 5).add(Aspect.FLIGHT, 5), new ArcaneresearchApi.EntityTagsNBT("WispType", tag.getTag()));
        }
        ArcaneresearchApi.registerEntityTag("arcaneresearch:wisp", new AspectList().add(Aspect.AURA, 10).add(Aspect.FLIGHT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:armadillo", new AspectList().add(Aspect.BEAST, 10).add(Aspect.EARTH, 5).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:bogged", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 5).add(Aspect.TRAP, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:breeze", new AspectList().add(Aspect.AIR, 10).add(Aspect.MOTION, 5).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:camel_husk", new AspectList().add(Aspect.BEAST, 15).add(Aspect.UNDEAD, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:copper_golem", new AspectList().add(Aspect.METAL, 15).add(Aspect.MECHANISM, 10).add(Aspect.MAN, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:creaking", new AspectList().add(Aspect.PLANT, 10).add(Aspect.DARKNESS, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:frostbite", new AspectList().add(Aspect.BEAST, 5).add(Aspect.COLD, 10).add(Aspect.FLIGHT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:happy_ghast", new AspectList().add(Aspect.BEAST, 15).add(Aspect.FLIGHT, 10).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:nautilus", new AspectList().add(Aspect.BEAST, 10).add(Aspect.WATER, 10).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:zombie_nautilus", new AspectList().add(Aspect.UNDEAD, 10).add(Aspect.BEAST, 10).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:parched", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:sulfur_cube", new AspectList().add(Aspect.ALCHEMY, 10).add(Aspect.FIRE, 5).add(Aspect.LIFE, 5));
    }
    public static AspectList getPotionAspects(ItemStack itemstack) {
        AspectList tmp = new AspectList();
        boolean didit = false;
        Holder<Potion> potion = itemstack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                .potion().orElse(null);
        if (potion != null && !potion.is(Potions.WATER)) {
            HashSet<ItemStack> hs = new HashSet<>();
            getPotionReagentsRecursive(potion.value(), hs);
            for (ItemStack his : hs) {
                AspectList tmp2 = ArcaneresearchCraftingManager.getObjectTags(his);
                for (Aspect a : tmp2.getAspects()) {
                    tmp.add(a, tmp2.getAmount(a));
                }
                didit = true;
                tmp.add(Aspect.ALCHEMY, 3);
            }
            try {
                for (Aspect a : tmp.getAspects()) {
                    int amt = tmp.getAmount(a);
                    tmp.remove(a, (int) (amt * 0.66D));
                }
            } catch (Exception ignored) {
            }
            if (!didit) {
                tmp.add(Aspect.MAGIC, 5);
                tmp.add(Aspect.ALCHEMY, 5);
            }
        } else {
            tmp.add(Aspect.WATER, 5);
        }
        return tmp;
    }







    public static void registerPotionAspects(net.minecraft.world.item.crafting.RecipeManager recipeManager) {
        if (recipeManager == null) {
            return;
        }
        registerPotionAspects(recipeManager.recipeMap().byType(net.minecraft.world.item.crafting.RecipeType.BREWING));
    }

    public static void registerPotionAspects(
            java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.BrewingRecipe>> brewing) {
        if (brewing == null || brewing.isEmpty()) {
            return;
        }
        brewingRecipes = brewing;
        for (Potion potion : BuiltInRegistries.POTION) {
            Holder<Potion> potionHolder = BuiltInRegistries.POTION.wrapAsHolder(potion);
            registerPotionTags(potionHolder, getPotionAspects(potionHolder, brewing));
        }
    }

    private static void registerPotionTags(Holder<Potion> potionHolder, AspectList aspects) {
        if (aspects == null) {
            aspects = new AspectList();
        }
        ArcaneresearchApi.registerObjectTag(
                PotionContents.createItemStack(Items.POTION, potionHolder),
                aspects.copy().add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(
                PotionContents.createItemStack(Items.TIPPED_ARROW, potionHolder),
                aspects.copy().add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerObjectTag(
                PotionContents.createItemStack(Items.SPLASH_POTION, potionHolder),
                aspects.copy().add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerObjectTag(
                PotionContents.createItemStack(Items.LINGERING_POTION, potionHolder),
                aspects.copy().add(Aspect.TRAP, 5));
    }

    private static AspectList getPotionAspects(Holder<Potion> potion,
                                               java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.BrewingRecipe>> recipes) {
        AspectList tmp = new AspectList();
        if (potion.is(Potions.WATER)) {
            tmp.add(Aspect.WATER, 5);
            return tmp;
        }
        HashSet<ItemStack> hs = new HashSet<>();
        collectPotionReagents(potion, recipes, hs, new HashSet<>());
        if (hs.isEmpty()) {
            tmp.add(Aspect.MAGIC, 5);
            tmp.add(Aspect.ALCHEMY, 5);
            return tmp;
        }
        for (ItemStack his : hs) {
            AspectList tmp2 = ArcaneresearchCraftingManager.getObjectTags(his);
            for (Aspect a : tmp2.getAspects()) {
                tmp.add(a, tmp2.getAmount(a));
            }
            tmp.add(Aspect.ALCHEMY, 3);
        }
        try {
            for (Aspect a : tmp.getAspects()) {
                int amt = tmp.getAmount(a);
                tmp.remove(a, (int) (amt * 0.66D));
            }
        } catch (Exception ignored) {
        }
        return tmp;
    }

    private static void collectPotionReagents(Holder<Potion> potion,
                                              java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.BrewingRecipe>> recipes,
                                              HashSet<ItemStack> out,
                                              java.util.Set<Identifier> visited) {
        Identifier id = potion.unwrapKey().map(net.minecraft.resources.ResourceKey::identifier).orElse(null);
        if (id == null || !visited.add(id)) {
            return;
        }
        for (var holder : recipes) {
            var recipe = holder.value();
            ItemStack output = recipe.getOutput().create();
            Holder<Potion> outputPotion = output.getOrDefault(DataComponents.POTION_CONTENTS,
                    PotionContents.EMPTY).potion().orElse(null);
            if (outputPotion == null || outputPotion.value() != potion.value()) {
                continue;
            }
            Holder<Potion> inputPotion = findBrewingInputPotion(recipe);
            if (inputPotion == null) {
                continue;
            }
            recipe.getReagent().ingredient().items().findFirst()
                    .ifPresent(itemHolder -> out.add(new ItemStack(itemHolder.value())));
            if (!inputPotion.is(Potions.WATER)) {
                collectPotionReagents(inputPotion, recipes, out, visited);
            }
            return;
        }
    }

    @javax.annotation.Nullable
    private static Holder<Potion> findBrewingInputPotion(
            net.minecraft.world.item.crafting.BrewingRecipe recipe) {
        for (Potion candidate : BuiltInRegistries.POTION) {
            Holder<Potion> holder = BuiltInRegistries.POTION.wrapAsHolder(candidate);
            for (net.minecraft.world.item.Item potionItem :
                    new net.minecraft.world.item.Item[]{Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
                if (recipe.getInput().test(PotionContents.createItemStack(potionItem, holder))) {
                    return holder;
                }
            }
        }
        return null;
    }








    public static void getPotionReagentsRecursive(Potion potion, HashSet<ItemStack> hashSet) {
        java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.BrewingRecipe>> recipes =
                brewingRecipes;
        net.minecraft.server.MinecraftServer server =
                net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            recipes = server.getRecipeManager().recipeMap()
                    .byType(net.minecraft.world.item.crafting.RecipeType.BREWING);
        }
        if (recipes.isEmpty()) {
            return;
        }
        collectPotionReagents(BuiltInRegistries.POTION.wrapAsHolder(potion), recipes, hashSet, new HashSet<>());
    }
    private static void registerItemAspects() {
        ArcaneresearchApi.registerObjectTag("c:ores/lapis", new AspectList().add(Aspect.EARTH, 5).add(Aspect.SENSES, 15));
        ArcaneresearchApi.registerObjectTag("c:ores/diamond", new AspectList().add(Aspect.EARTH, 5).add(Aspect.DESIRE, 15).add(Aspect.CRYSTAL, 15));
        ArcaneresearchApi.registerObjectTag("c:gems/diamond", new AspectList().add(Aspect.CRYSTAL, 15).add(Aspect.DESIRE, 15));
        ArcaneresearchApi.registerObjectTag("c:ores/redstone", new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENERGY, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.REDSTONE_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENERGY, 15));
        ArcaneresearchApi.registerObjectTag("c:ores/emerald", new AspectList().add(Aspect.EARTH, 5).add(Aspect.DESIRE, 10).add(Aspect.CRYSTAL, 15));
        ArcaneresearchApi.registerObjectTag("c:gems/emerald", new AspectList().add(Aspect.CRYSTAL, 15).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag("c:ores/quartz", new AspectList().add(Aspect.EARTH, 5).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag("c:gems/quartz", new AspectList().add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag("c:ores/iron", new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 15));
        ArcaneresearchApi.registerObjectTag("c:ingots/iron", new AspectList().add(Aspect.METAL, 15));
        ArcaneresearchApi.registerObjectTag("c:ores/gold", new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag("c:ingots/gold", new AspectList().add(Aspect.METAL, 10).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.COAL_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENERGY, 15).add(Aspect.FIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COAL), new AspectList().add(Aspect.ENERGY, 10).add(Aspect.FIRE, 10));
        ArcaneresearchApi.registerObjectTag("c:dusts/redstone", new AspectList().add(Aspect.ENERGY, 10).add(Aspect.MECHANISM, 1));
        ArcaneresearchApi.registerObjectTag("c:dusts/glowstone", new AspectList().add(Aspect.SENSES, 5).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag("c:ingots/copper", new AspectList().add(Aspect.METAL, 10).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerObjectTag("c:ores/copper", new AspectList().add(Aspect.METAL, 10).add(Aspect.EARTH, 5).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerObjectTag("c:ingots/lead", new AspectList().add(Aspect.METAL, 10).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag("c:ingots/silver", new AspectList().add(Aspect.METAL, 10).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag("c:ingots/tin", new AspectList().add(Aspect.METAL, 10).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag("c:stones", new AspectList().add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag("c:cobblestones", new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENTROPY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BEDROCK), new AspectList().add(Aspect.VOID, 25).add(Aspect.ENTROPY, 25).add(Aspect.EARTH, 25).add(Aspect.DARKNESS, 25));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DIRT), new AspectList().add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PODZOL), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.FARMLAND), new AspectList().add(Aspect.EARTH, 5).add(Aspect.WATER, 2).add(Aspect.ORDER, 2));
        ArcaneresearchApi.registerObjectTag("c:sands", new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.GRASS_BLOCK), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PLANT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DIRT_PATH), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PLANT, 2).add(Aspect.ORDER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.END_STONE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag("c:gravels", new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENTROPY, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.MYCELIUM), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PLANT, 1).add(Aspect.FLUX, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CLAY_BALL), new AspectList().add(Aspect.WATER, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.NETHERRACK), new AspectList().add(Aspect.EARTH, 5).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SOUL_SAND), new AspectList().add(Aspect.EARTH, 3).add(Aspect.TRAP, 1).add(Aspect.SOUL, 3));
        ArcaneresearchApi.registerObjectTag("c:obsidians", new AspectList().add(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag("minecraft:logs", new AspectList().add(Aspect.PLANT, 20));
        ArcaneresearchApi.registerObjectTag("minecraft:saplings", new AspectList().add(Aspect.PLANT, 15).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag("minecraft:leaves", new AspectList().add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ICE), new AspectList().add(Aspect.COLD, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PACKED_ICE), new AspectList().add(Aspect.COLD, 15).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SNOWBALL), new AspectList().add(Aspect.COLD, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SLIME_BALL), new AspectList().add(Aspect.WATER, 5).add(Aspect.LIFE, 5).add(Aspect.ALCHEMY, 1));
        ArcaneresearchApi.registerObjectTag("c:leathers", new AspectList().add(Aspect.BEAST, 5).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ROTTEN_FLESH), new AspectList().add(Aspect.MAN, 5).add(Aspect.LIFE, 5).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.FEATHER), new AspectList().add(Aspect.FLIGHT, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BONE), new AspectList().add(Aspect.DEATH, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.EGG), new AspectList().add(Aspect.LIFE, 5).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GUNPOWDER), new AspectList().add(Aspect.FIRE, 10).add(Aspect.ENTROPY, 10).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag("c:glass_blocks", new AspectList().add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.GLASS), new AspectList().add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.GLASS_PANE), new AspectList().add(Aspect.CRYSTAL, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.MOSSY_COBBLESTONE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PLANT, 3).add(Aspect.ENTROPY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.MOSSY_STONE_BRICKS), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PLANT, 1).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.TALL_GRASS), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AIR, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.FERN), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AIR, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LARGE_FERN), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AIR, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LILY_PAD), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEAD_BUSH), new AspectList().add(Aspect.PLANT, 5).add(Aspect.ENTROPY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.VINE), new AspectList().add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.WHEAT_SEEDS), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MELON_SEEDS), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PUMPKIN_SEEDS), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BEETROOT_SEEDS), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHER_WART), new AspectList().add(Aspect.PLANT, 1).add(Aspect.FLUX, 2).add(Aspect.ALCHEMY, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.WHEAT), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.APPLE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CARROT), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.POTATO), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BEETROOT), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.DESIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BAKED_POTATO), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.POISONOUS_POTATO), new AspectList().add(Aspect.PLANT, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PUMPKIN), new AspectList().add(Aspect.PLANT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MELON_SLICE), new AspectList().add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag("minecraft:small_flowers", new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag("minecraft:tall_flowers", new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.POPPY), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DANDELION), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 1).add(Aspect.SENSES, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BLUE_ORCHID), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 5).add(Aspect.SENSES, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ALLIUM), new AspectList().add(Aspect.PLANT, 5).add(Aspect.MAGIC, 3).add(Aspect.LIFE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.AZURE_BLUET), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AIR, 3).add(Aspect.SENSES, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RED_TULIP), new AspectList().add(Aspect.PLANT, 5).add(Aspect.FIRE, 3).add(Aspect.SENSES, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ORANGE_TULIP), new AspectList().add(Aspect.PLANT, 5).add(Aspect.FIRE, 2).add(Aspect.LIGHT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.WHITE_TULIP), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIGHT, 2).add(Aspect.ORDER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PINK_TULIP), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 2).add(Aspect.SENSES, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.OXEYE_DAISY), new AspectList().add(Aspect.PLANT, 5).add(Aspect.SENSES, 5).add(Aspect.LIFE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CORNFLOWER), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 2).add(Aspect.SENSES, 2).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LILY_OF_THE_VALLEY), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 3).add(Aspect.DEATH, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.WITHER_ROSE), new AspectList().add(Aspect.PLANT, 3).add(Aspect.DEATH, 10).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.TORCHFLOWER), new AspectList().add(Aspect.PLANT, 5).add(Aspect.FIRE, 5).add(Aspect.LIGHT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SUNFLOWER), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIGHT, 10).add(Aspect.LIFE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LILAC), new AspectList().add(Aspect.PLANT, 5).add(Aspect.SENSES, 5).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ROSE_BUSH), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 3).add(Aspect.AVERSION, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PEONY), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.SENSES, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PITCHER_PLANT), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 5).add(Aspect.TRAP, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BROWN_MUSHROOM), new AspectList().add(Aspect.PLANT, 5).add(Aspect.DARKNESS, 2).add(Aspect.EARTH, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RED_MUSHROOM), new AspectList().add(Aspect.PLANT, 5).add(Aspect.DARKNESS, 2).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BROWN_MUSHROOM_BLOCK), new AspectList().add(Aspect.PLANT, 5).add(Aspect.DARKNESS, 2).add(Aspect.EARTH, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RED_MUSHROOM_BLOCK), new AspectList().add(Aspect.PLANT, 5).add(Aspect.DARKNESS, 2).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CACTUS), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 5).add(Aspect.AVERSION, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SUGAR_CANE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 3).add(Aspect.AIR, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SUGAR), new AspectList().add(Aspect.DESIRE, 1).add(Aspect.ENERGY, 1).add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag("minecraft:wool", new AspectList().add(Aspect.BEAST, 15).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE)), new AspectList().add(Aspect.BEAST, 15).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BREAD), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.CRAFT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKIE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.DESIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CAKE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 10).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PUMPKIN_PIE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 5).add(Aspect.DESIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COD), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SALMON), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.TROPICAL_FISH), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.WATER, 5).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PUFFERFISH), new AspectList().add(Aspect.BEAST, 5).add(Aspect.DEATH, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_COD), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_SALMON), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHICKEN), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.AIR, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_CHICKEN), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PORKCHOP), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_PORKCHOP), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BEEF), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_BEEF), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUTTON), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_MUTTON), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RABBIT), new AspectList().add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COOKED_RABBIT), new AspectList().add(Aspect.CRAFT, 1).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RABBIT_HIDE), new AspectList().add(Aspect.BEAST, 5).add(Aspect.PROTECT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RABBIT_FOOT), new AspectList().add(Aspect.BEAST, 5).add(Aspect.PROTECT, 5).add(Aspect.MOTION, 10).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.STRING), new AspectList().add(Aspect.BEAST, 5).add(Aspect.CRAFT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SPIDER_EYE), new AspectList().add(Aspect.SENSES, 5).add(Aspect.BEAST, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.FERMENTED_SPIDER_EYE), new AspectList().add(Aspect.SENSES, 5).add(Aspect.ALCHEMY, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BLAZE_ROD), new AspectList().add(Aspect.FIRE, 15).add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BLAZE_POWDER), new AspectList().add(Aspect.FIRE, 10).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MAGMA_CREAM), new AspectList().add(Aspect.FIRE, 5).add(Aspect.ALCHEMY, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag("c:ender_pearls", new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MOTION, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ENDER_PEARL), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MOTION, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ENDER_EYE), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MOTION, 15).add(Aspect.SENSES, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GHAST_TEAR), new AspectList().add(Aspect.UNDEAD, 5).add(Aspect.SOUL, 10).add(Aspect.ALCHEMY, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PHANTOM_MEMBRANE), new AspectList().add(Aspect.FLIGHT, 10).add(Aspect.UNDEAD, 5).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SKELETON_SKULL), new AspectList().add(Aspect.DEATH, 10).add(Aspect.SOUL, 10).add(Aspect.UNDEAD, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.WITHER_SKELETON_SKULL), new AspectList().add(Aspect.DEATH, 10).add(Aspect.SOUL, 10).add(Aspect.UNDEAD, 10).add(Aspect.ENTROPY, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ZOMBIE_HEAD), new AspectList().add(Aspect.DEATH, 10).add(Aspect.SOUL, 10).add(Aspect.MAN, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PLAYER_HEAD), new AspectList().add(Aspect.DEATH, 10).add(Aspect.SOUL, 10).add(Aspect.MAN, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CREEPER_HEAD), new AspectList().add(Aspect.DEATH, 10).add(Aspect.SOUL, 10).add(Aspect.ENTROPY, 5).add(Aspect.FIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DRAGON_HEAD), new AspectList().add(Aspect.DEATH, 10).add(Aspect.SOUL, 10).add(Aspect.FIRE, 10).add(Aspect.DARKNESS, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DRAGON_BREATH), new AspectList().add(Aspect.DARKNESS, 10).add(Aspect.ENTROPY, 10).add(Aspect.FIRE, 10).add(Aspect.ALCHEMY, 10));
        ArcaneresearchApi.registerObjectTag("c:nether_stars", new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MAGIC, 20).add(Aspect.ORDER, 20).add(Aspect.AURA, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHER_STAR), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MAGIC, 20).add(Aspect.ORDER, 20).add(Aspect.AURA, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.TOTEM_OF_UNDYING), new AspectList().add(Aspect.ORDER, 10).add(Aspect.ENTROPY, 10).add(Aspect.LIFE, 25).add(Aspect.UNDEAD, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CHORUS_FLOWER), new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.SENSES, 5).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CHORUS_PLANT), new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHORUS_FRUIT), new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.SENSES, 5).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.POPPED_CHORUS_FRUIT), new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.SENSES, 5).add(Aspect.PLANT, 4).add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SHULKER_SHELL), new AspectList().add(Aspect.PROTECT, 10).add(Aspect.ELDRITCH, 5).add(Aspect.BEAST, 5).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ELYTRA), new AspectList().add(Aspect.FLIGHT, 20).add(Aspect.MOTION, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.END_ROD), new AspectList().add(Aspect.FIRE, 1).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DRAGON_EGG), new AspectList().add(Aspect.ELDRITCH, 15).add(Aspect.BEAST, 15).add(Aspect.DARKNESS, 15).add(Aspect.MOTION, 15).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.END_PORTAL_FRAME), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.ENERGY, 10).add(Aspect.MOTION, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.GLOWSTONE), new AspectList().add(Aspect.SENSES, 5).add(Aspect.LIGHT, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PRISMARINE_SHARD), new AspectList().add(Aspect.WATER, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PRISMARINE_CRYSTALS), new AspectList().add(Aspect.WATER, 5).add(Aspect.CRYSTAL, 5).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.INK_SAC), new AspectList().add(Aspect.WATER, 2).add(Aspect.BEAST, 2).add(Aspect.DARKNESS, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GLOW_INK_SAC), new AspectList().add(Aspect.WATER, 2).add(Aspect.BEAST, 2).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.EXPERIENCE_BOTTLE), new AspectList().add(Aspect.MIND, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NAME_TAG), new AspectList().add(Aspect.MIND, 10).add(Aspect.BEAST, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SADDLE), new AspectList().add(Aspect.BEAST, 10).add(Aspect.MOTION, 10).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_HORSE_ARMOR), new AspectList().add(Aspect.METAL, 15).add(Aspect.PROTECT, 10).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GOLDEN_HORSE_ARMOR), new AspectList().add(Aspect.METAL, 10).add(Aspect.PROTECT, 15).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DIAMOND_HORSE_ARMOR), new AspectList().add(Aspect.CRYSTAL, 15).add(Aspect.PROTECT, 20).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHAINMAIL_HELMET), new AspectList().add(Aspect.METAL, 42).add(Aspect.PROTECT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHAINMAIL_CHESTPLATE), new AspectList().add(Aspect.METAL, 67).add(Aspect.PROTECT, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHAINMAIL_LEGGINGS), new AspectList().add(Aspect.METAL, 58).add(Aspect.PROTECT, 12));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHAINMAIL_BOOTS), new AspectList().add(Aspect.METAL, 33).add(Aspect.PROTECT, 8));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.FLINT), new AspectList().add(Aspect.EARTH, 5).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.FLINT_AND_STEEL), new AspectList().add(Aspect.FIRE, 10).add(Aspect.TOOL, 5).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COMPASS), new AspectList().add(Aspect.METAL, 5).add(Aspect.SENSES, 10).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CLOCK), new AspectList().add(Aspect.METAL, 5).add(Aspect.SENSES, 5).add(Aspect.MECHANISM, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.FISHING_ROD), new AspectList().add(Aspect.WATER, 10).add(Aspect.TOOL, 5).add(Aspect.BEAST, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.LEAD), new AspectList().add(Aspect.BEAST, 5).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SHIELD), new AspectList().add(Aspect.PROTECT, 20).add(Aspect.PLANT, 5).add(Aspect.METAL, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CHEST), new AspectList().add(Aspect.VOID, 15).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.TRAPPED_CHEST), new AspectList().add(Aspect.VOID, 15).add(Aspect.TRAP, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ENDER_CHEST), new AspectList().add(Aspect.VOID, 20).add(Aspect.EXCHANGE, 10).add(Aspect.MOTION, 10).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.WATER_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.WATER, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.LAVA_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.FIRE, 15).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MILK_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.LIFE, 10).add(Aspect.BEAST, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GLASS_BOTTLE), new AspectList().add(Aspect.VOID, 5).add(Aspect.CRYSTAL, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BOWL), new AspectList().add(Aspect.VOID, 5).add(Aspect.PLANT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.FLOWER_POT), new AspectList().add(Aspect.VOID, 5).add(Aspect.PLANT, 5).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.PAPER), new AspectList().add(Aspect.MIND, 2).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BOOK), new AspectList().add(Aspect.MIND, 8).add(Aspect.BEAST, 5).add(Aspect.PLANT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ENCHANTED_BOOK), new AspectList().add(Aspect.MIND, 8).add(Aspect.MAGIC, 15).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BOOKSHELF), new AspectList().add(Aspect.MIND, 20).add(Aspect.PLANT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.WRITABLE_BOOK), new AspectList().add(Aspect.MIND, 8).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.WRITTEN_BOOK), new AspectList().add(Aspect.MIND, 15).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MAP), new AspectList().add(Aspect.MIND, 5).add(Aspect.SENSES, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LEVER), new AspectList().add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.STONE_BUTTON), new AspectList().add(Aspect.MECHANISM, 5).add(Aspect.EARTH, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PISTON), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.MOTION, 10).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.STICKY_PISTON), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.MOTION, 10).add(Aspect.METAL, 5).add(Aspect.LIFE, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.REPEATER), new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.ENERGY, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COMPARATOR), new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.ORDER, 5).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.HOPPER), new AspectList().add(Aspect.MECHANISM, 5).add(Aspect.EXCHANGE, 10).add(Aspect.VOID, 5).add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DROPPER), new AspectList().add(Aspect.MECHANISM, 5).add(Aspect.EXCHANGE, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DISPENSER), new AspectList().add(Aspect.MECHANISM, 5).add(Aspect.EXCHANGE, 10).add(Aspect.VOID, 5).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.OBSERVER), new AspectList().add(Aspect.MECHANISM, 5).add(Aspect.SENSES, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DAYLIGHT_DETECTOR), new AspectList().add(Aspect.SENSES, 10).add(Aspect.LIGHT, 10).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.TRIPWIRE_HOOK), new AspectList().add(Aspect.SENSES, 5).add(Aspect.MECHANISM, 5).add(Aspect.TRAP, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RAIL), new AspectList().add(Aspect.MOTION, 10).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.POWERED_RAIL), new AspectList().add(Aspect.MOTION, 10).add(Aspect.METAL, 5).add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DETECTOR_RAIL), new AspectList().add(Aspect.MOTION, 10).add(Aspect.METAL, 5).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ACTIVATOR_RAIL), new AspectList().add(Aspect.MOTION, 10).add(Aspect.METAL, 5).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MINECART), new AspectList().add(Aspect.MOTION, 15).add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CRAFTING_TABLE), new AspectList().add(Aspect.CRAFT, 20).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.FURNACE), new AspectList().add(Aspect.FIRE, 10).add(Aspect.CRAFT, 5).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BLAST_FURNACE), new AspectList().add(Aspect.FIRE, 15).add(Aspect.CRAFT, 5).add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SMOKER), new AspectList().add(Aspect.FIRE, 15).add(Aspect.CRAFT, 5).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.BREWING_STAND), new AspectList().add(Aspect.CRAFT, 15).add(Aspect.ALCHEMY, 25).add(Aspect.FIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CAULDRON), new AspectList().add(Aspect.VOID, 10).add(Aspect.ALCHEMY, 15).add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ENCHANTING_TABLE), new AspectList().add(Aspect.MAGIC, 25).add(Aspect.CRAFT, 15).add(Aspect.MIND, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ANVIL), new AspectList().add(Aspect.METAL, 40).add(Aspect.CRAFT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.GRINDSTONE), new AspectList().add(Aspect.CRAFT, 10).add(Aspect.TOOL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SMITHING_TABLE), new AspectList().add(Aspect.CRAFT, 15).add(Aspect.TOOL, 10).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LOOM), new AspectList().add(Aspect.CRAFT, 10).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.STONECUTTER), new AspectList().add(Aspect.CRAFT, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CARTOGRAPHY_TABLE), new AspectList().add(Aspect.CRAFT, 10).add(Aspect.SENSES, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.FLETCHING_TABLE), new AspectList().add(Aspect.CRAFT, 10).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.JUKEBOX), new AspectList().add(Aspect.SENSES, 20).add(Aspect.MECHANISM, 10).add(Aspect.AIR, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.NOTE_BLOCK), new AspectList().add(Aspect.SENSES, 20).add(Aspect.MECHANISM, 10).add(Aspect.AIR, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_13), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.DESIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_CAT), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.BEAST, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_BLOCKS), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.TOOL, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_CHIRP), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.EARTH, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_FAR), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.ELDRITCH, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_MALL), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.MAN, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_MELLOHI), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.CRAFT, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_STAL), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.DARKNESS, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_STRAD), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.ENERGY, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_WARD), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.LIFE, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_11), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.DESIRE, 15).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_WAIT), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.TRAP, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_PIGSTEP), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.FIRE, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ARROW), new AspectList().add(Aspect.AVERSION, 5).add(Aspect.FLIGHT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SPECTRAL_ARROW), new AspectList().add(Aspect.AVERSION, 5).add(Aspect.FLIGHT, 3).add(Aspect.SENSES, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMAL_ARROW_AIR.get()), new AspectList().add(Aspect.AVERSION, 1).add(Aspect.FLIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMAL_ARROW_FIRE.get()), new AspectList().add(Aspect.AVERSION, 1).add(Aspect.FLIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMAL_ARROW_WATER.get()), new AspectList().add(Aspect.AVERSION, 1).add(Aspect.FLIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMAL_ARROW_EARTH.get()), new AspectList().add(Aspect.AVERSION, 1).add(Aspect.FLIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMAL_ARROW_ORDER.get()), new AspectList().add(Aspect.AVERSION, 1).add(Aspect.FLIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMAL_ARROW_ENTROPY.get()), new AspectList().add(Aspect.AVERSION, 1).add(Aspect.FLIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GOLDEN_APPLE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 10).add(Aspect.DESIRE, 15).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 15).add(Aspect.PROTECT, 15).add(Aspect.MAGIC, 10).add(Aspect.DESIRE, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GOLDEN_CARROT), new AspectList().add(Aspect.PLANT, 5).add(Aspect.SENSES, 10).add(Aspect.ALCHEMY, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GLISTERING_MELON_SLICE), new AspectList().add(Aspect.PLANT, 1).add(Aspect.ALCHEMY, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SPONGE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.TRAP, 5).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.WET_SPONGE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.TRAP, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.COBWEB), new AspectList().add(Aspect.TRAP, 5).add(Aspect.BEAST, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.TORCH), new AspectList().add(Aspect.LIGHT, 5).add(Aspect.FIRE, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SOUL_TORCH), new AspectList().add(Aspect.LIGHT, 5).add(Aspect.SOUL, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.LANTERN), new AspectList().add(Aspect.LIGHT, 10).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SOUL_LANTERN), new AspectList().add(Aspect.LIGHT, 10).add(Aspect.METAL, 5).add(Aspect.SOUL, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BEACON), new AspectList().add(Aspect.AURA, 10).add(Aspect.MAGIC, 10).add(Aspect.EXCHANGE, 10).add(Aspect.LIGHT, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.BLACK)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.DARKNESS, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.WHITE)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.LIGHT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.RED)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.BLUE)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.WATER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.YELLOW)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.LIGHT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.GREEN)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.PLANT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.BROWN)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.EARTH, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.CYAN)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.WATER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.PURPLE)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.ORANGE)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.FIRE, 1).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.PINK)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.LIFE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.LIME)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.PLANT, 1).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.MAGENTA)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.MAGIC, 1).add(Aspect.SENSES, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.AIR, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.GRAY)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.ENTROPY, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.LIGHT_GRAY)), new AspectList().add(Aspect.SENSES, 5).add(Aspect.ORDER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHERITE_SCRAP), new AspectList().add(Aspect.METAL, 15).add(Aspect.FIRE, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHERITE_INGOT), new AspectList().add(Aspect.METAL, 25).add(Aspect.FIRE, 15).add(Aspect.VOID, 10).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.NETHERITE_BLOCK), new AspectList().add(Aspect.METAL, 200).add(Aspect.FIRE, 120).add(Aspect.VOID, 80).add(Aspect.DESIRE, 80));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.ANCIENT_DEBRIS), new AspectList().add(Aspect.METAL, 15).add(Aspect.FIRE, 5).add(Aspect.EARTH, 5).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.AMETHYST_SHARD), new AspectList().add(Aspect.CRYSTAL, 10).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.AMETHYST_BLOCK), new AspectList().add(Aspect.CRYSTAL, 25).add(Aspect.AURA, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BUDDING_AMETHYST), new AspectList().add(Aspect.CRYSTAL, 20).add(Aspect.AURA, 10).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.HONEYCOMB), new AspectList().add(Aspect.LIFE, 5).add(Aspect.BEAST, 5).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.HONEY_BOTTLE), new AspectList().add(Aspect.LIFE, 10).add(Aspect.BEAST, 5).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.HONEYCOMB_BLOCK), new AspectList().add(Aspect.LIFE, 15).add(Aspect.BEAST, 15).add(Aspect.ORDER, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.HONEY_BLOCK), new AspectList().add(Aspect.LIFE, 20).add(Aspect.BEAST, 10).add(Aspect.TRAP, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BEE_NEST), new AspectList().add(Aspect.LIFE, 10).add(Aspect.BEAST, 15).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.BEEHIVE), new AspectList().add(Aspect.LIFE, 10).add(Aspect.BEAST, 15).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RAW_COPPER), new AspectList().add(Aspect.METAL, 10).add(Aspect.EARTH, 5).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.COPPER_BLOCK.weathering().pick(net.minecraft.world.level.block.WeatheringCopper.WeatherState.UNAFFECTED)), new AspectList().add(Aspect.METAL, 80).add(Aspect.EXCHANGE, 40));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RAW_COPPER_BLOCK), new AspectList().add(Aspect.METAL, 80).add(Aspect.EARTH, 40).add(Aspect.EXCHANGE, 40));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SPYGLASS), new AspectList().add(Aspect.SENSES, 20).add(Aspect.METAL, 5).add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SCULK), new AspectList().add(Aspect.SOUL, 10).add(Aspect.DARKNESS, 10).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SCULK_SENSOR), new AspectList().add(Aspect.SOUL, 10).add(Aspect.SENSES, 20).add(Aspect.MECHANISM, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SCULK_CATALYST), new AspectList().add(Aspect.SOUL, 20).add(Aspect.LIFE, 10).add(Aspect.DEATH, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SCULK_SHRIEKER), new AspectList().add(Aspect.SOUL, 20).add(Aspect.SENSES, 15).add(Aspect.DARKNESS, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.ECHO_SHARD), new AspectList().add(Aspect.SOUL, 15).add(Aspect.SENSES, 15).add(Aspect.DARKNESS, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RECOVERY_COMPASS), new AspectList().add(Aspect.SOUL, 20).add(Aspect.SENSES, 15).add(Aspect.DEATH, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:camel", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:sniffer", new AspectList().add(Aspect.BEAST, 15).add(Aspect.SENSES, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:warden", new AspectList().add(Aspect.DARKNESS, 50).add(Aspect.SOUL, 50).add(Aspect.DEATH, 30));
        ArcaneresearchApi.registerEntityTag("minecraft:allay", new AspectList().add(Aspect.FLIGHT, 10).add(Aspect.MAGIC, 10).add(Aspect.EXCHANGE, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:frog", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:tadpole", new AspectList().add(Aspect.BEAST, 2).add(Aspect.WATER, 5).add(Aspect.LIFE, 3));
        ArcaneresearchApi.registerEntityTag("minecraft:goat", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EARTH, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:axolotl", new AspectList().add(Aspect.BEAST, 10).add(Aspect.WATER, 10).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:glow_squid", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 10).add(Aspect.LIGHT, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:piglin", new AspectList().add(Aspect.BEAST, 10).add(Aspect.FIRE, 10).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:piglin_brute", new AspectList().add(Aspect.BEAST, 15).add(Aspect.FIRE, 10).add(Aspect.AVERSION, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:hoglin", new AspectList().add(Aspect.BEAST, 20).add(Aspect.FIRE, 10).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:zoglin", new AspectList().add(Aspect.BEAST, 20).add(Aspect.UNDEAD, 15).add(Aspect.AVERSION, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:strider", new AspectList().add(Aspect.BEAST, 10).add(Aspect.FIRE, 15).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:drowned", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 10).add(Aspect.WATER, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:phantom", new AspectList().add(Aspect.UNDEAD, 15).add(Aspect.FLIGHT, 15).add(Aspect.DARKNESS, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:turtle", new AspectList().add(Aspect.BEAST, 10).add(Aspect.WATER, 10).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:dolphin", new AspectList().add(Aspect.BEAST, 15).add(Aspect.WATER, 15).add(Aspect.MOTION, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:panda", new AspectList().add(Aspect.BEAST, 15).add(Aspect.PLANT, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:fox", new AspectList().add(Aspect.BEAST, 10).add(Aspect.EARTH, 5).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:bee", new AspectList().add(Aspect.BEAST, 5).add(Aspect.FLIGHT, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:cat", new AspectList().add(Aspect.BEAST, 10).add(Aspect.ENTROPY, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:ravager", new AspectList().add(Aspect.BEAST, 30).add(Aspect.AVERSION, 20).add(Aspect.MAN, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:pillager", new AspectList().add(Aspect.AVERSION, 10).add(Aspect.MAN, 15));
        ArcaneresearchApi.registerEntityTag("minecraft:wandering_trader", new AspectList().add(Aspect.MAN, 15).add(Aspect.EXCHANGE, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:trader_llama", new AspectList().add(Aspect.BEAST, 15).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:zombie_villager", new AspectList().add(Aspect.UNDEAD, 20).add(Aspect.MAN, 15).add(Aspect.MIND, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:cod", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 10).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:salmon", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 10).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:pufferfish", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 10).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:tropical_fish", new AspectList().add(Aspect.BEAST, 5).add(Aspect.WATER, 10).add(Aspect.LIFE, 5).add(Aspect.SENSES, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COD_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.WATER, 20).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.SALMON_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.WATER, 20).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.TROPICAL_FISH_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.WATER, 20).add(Aspect.BEAST, 5).add(Aspect.LIFE, 5).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.AXOLOTL_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.WATER, 15).add(Aspect.BEAST, 5).add(Aspect.LIFE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.TADPOLE_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.WATER, 15).add(Aspect.BEAST, 3).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.POWDER_SNOW_BUCKET), new AspectList().add(Aspect.VOID, 5).add(Aspect.METAL, 5).add(Aspect.COLD, 20));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GOAT_HORN), new AspectList().add(Aspect.SENSES, 10).add(Aspect.AIR, 10).add(Aspect.BEAST, 10).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NAUTILUS_SHELL), new AspectList().add(Aspect.WATER, 10).add(Aspect.EARTH, 5).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.TURTLE_SCUTE), new AspectList().add(Aspect.PROTECT, 10).add(Aspect.BEAST, 5).add(Aspect.WATER, 3));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DIAMOND), new AspectList().add(Aspect.CRYSTAL, 15).add(Aspect.DESIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.LAPIS_LAZULI), new AspectList().add(Aspect.SENSES, 15).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.EMERALD), new AspectList().add(Aspect.CRYSTAL, 15).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.CHARCOAL), new AspectList().add(Aspect.ENERGY, 10).add(Aspect.FIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_NUGGET), new AspectList().add(Aspect.METAL, 1).add(Aspect.TOOL, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GOLD_NUGGET), new AspectList().add(Aspect.METAL, 1).add(Aspect.DESIRE, 1));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_COAL_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENERGY, 15).add(Aspect.FIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_IRON_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_COPPER_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_GOLD_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_REDSTONE_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENERGY, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_EMERALD_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.DESIRE, 10).add(Aspect.CRYSTAL, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_LAPIS_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.SENSES, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DEEPSLATE_DIAMOND_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.DESIRE, 15).add(Aspect.CRYSTAL, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.NETHER_GOLD_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.DESIRE, 10).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.NETHER_QUARTZ_ORE), new AspectList().add(Aspect.EARTH, 5).add(Aspect.CRYSTAL, 10).add(Aspect.FIRE, 2));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RAW_IRON), new AspectList().add(Aspect.METAL, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.RAW_GOLD), new AspectList().add(Aspect.METAL, 10).add(Aspect.EARTH, 5).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RAW_IRON_BLOCK), new AspectList().add(Aspect.METAL, 80).add(Aspect.EARTH, 40));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.RAW_GOLD_BLOCK), new AspectList().add(Aspect.METAL, 80).add(Aspect.EARTH, 40).add(Aspect.DESIRE, 40));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_5), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.ELDRITCH, 5).add(Aspect.DARKNESS, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.MUSIC_DISC_RELIC), new AspectList().add(Aspect.SENSES, 15).add(Aspect.AIR, 5).add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5).add(Aspect.DESIRE, 10));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.TERRACOTTA), new AspectList().add(Aspect.EARTH, 4).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.WHITE)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.LIGHT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.ORANGE)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.MAGENTA)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.AIR, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.YELLOW)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.LIGHT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.LIME)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.PLANT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.PINK)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.LIFE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.GRAY)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.ENTROPY, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.LIGHT_GRAY)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.ORDER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.CYAN)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.WATER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.PURPLE)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.BLUE)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.WATER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.BROWN)), new AspectList().add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.GREEN)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.PLANT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.RED)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.FIRE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.BLACK)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.DARKNESS, 2));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.WHITE)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.ORANGE)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.MAGENTA)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.AIR, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.YELLOW)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.LIME)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.PINK)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.GRAY)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.LIGHT_GRAY)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.CYAN)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.PURPLE)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.BLUE)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.BROWN)), new AspectList().add(Aspect.EARTH, 4).add(Aspect.ENTROPY, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.GREEN)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.RED)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.CONCRETE_POWDER.pick(net.minecraft.world.item.DyeColor.BLACK)), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 2).add(Aspect.DARKNESS, 1));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SHULKER_BOX), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.WHITE)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.ORANGE)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.MAGENTA)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.AIR, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.YELLOW)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.LIME)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.PINK)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.GRAY)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.ENTROPY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.LIGHT_GRAY)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.CYAN)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.PURPLE)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.BLUE)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.BROWN)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.EARTH, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.GREEN)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.RED)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.DYED_SHULKER_BOX.pick(net.minecraft.world.item.DyeColor.BLACK)), new AspectList().add(Aspect.VOID, 10).add(Aspect.PROTECT, 5).add(Aspect.ELDRITCH, 3).add(Aspect.DARKNESS, 1));

        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.SPORE_BLOSSOM), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AIR, 3).add(Aspect.SENSES, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.AZALEA), new AspectList().add(Aspect.PLANT, 10).add(Aspect.LIFE, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.FLOWERING_AZALEA), new AspectList().add(Aspect.PLANT, 10).add(Aspect.LIFE, 3).add(Aspect.SENSES, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.PINK_PETALS), new AspectList().add(Aspect.PLANT, 3).add(Aspect.LIFE, 1).add(Aspect.SENSES, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Blocks.MANGROVE_PROPAGULE), new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 2).add(Aspect.LIFE, 1));

        for (Potion potion : BuiltInRegistries.POTION) {
            Holder<Potion> potionHolder = BuiltInRegistries.POTION.wrapAsHolder(potion);
            registerPotionTags(potionHolder,
                    getPotionAspects(PotionContents.createItemStack(Items.POTION, potionHolder)));
        }

        registerMinecraftFamily(new String[]{"sulfur", "potent_sulfur", "sulfur_slab", "sulfur_stairs",
                "sulfur_wall", "polished_sulfur", "polished_sulfur_slab", "polished_sulfur_stairs",
                "polished_sulfur_wall", "sulfur_bricks", "sulfur_brick_slab", "sulfur_brick_stairs",
                "sulfur_brick_wall", "chiseled_sulfur", "sulfur_spike"},
                new AspectList().add(Aspect.FIRE, 5).add(Aspect.ALCHEMY, 5).add(Aspect.EARTH, 5));
        registerMinecraftFamily(new String[]{"cinnabar", "cinnabar_slab", "cinnabar_stairs", "cinnabar_wall",
                "polished_cinnabar", "polished_cinnabar_slab", "polished_cinnabar_stairs", "polished_cinnabar_wall",
                "cinnabar_bricks", "cinnabar_brick_slab", "cinnabar_brick_stairs", "cinnabar_brick_wall",
                "chiseled_cinnabar"},
                new AspectList().add(Aspect.METAL, 5).add(Aspect.ALCHEMY, 5).add(Aspect.EARTH, 5));
        registerMinecraftFamily(new String[]{"polished_calcite_brick_slab", "tuff_brick_slab",
                "chiseled_tuff_bricks", "deepslate_tile_wall", "deepslate_brick_slab"},
                new AspectList().add(Aspect.EARTH, 5));
        registerMinecraftFamily(new String[]{"snow_brick_slab"},
                new AspectList().add(Aspect.COLD, 5).add(Aspect.EARTH, 2));
        registerMinecraftFamily(new String[]{"heavy_core"},
                new AspectList().add(Aspect.METAL, 15).add(Aspect.PROTECT, 10));
        registerMinecraftFamily(new String[]{"short_grass", "bush", "red_shrub", "firefly_bush",
                "short_dry_grass", "tall_dry_grass", "shelf_mushroom", "wildflowers", "leaf_litter",
                "cactus_flower", "pale_hanging_moss", "pale_moss_carpet"},
                new AspectList().add(Aspect.PLANT, 5).add(Aspect.EARTH, 2).add(Aspect.LIFE, 1));
        registerMinecraftFamily(new String[]{"pale_moss_block"},
                new AspectList().add(Aspect.PLANT, 5).add(Aspect.WATER, 2));
        registerMinecraftFamily(new String[]{"infested_stone", "infested_deepslate"},
                new AspectList().add(Aspect.EARTH, 5).add(Aspect.TRAP, 3));
        registerMinecraftFamily(new String[]{"resin_clump", "resin_block", "resin_bricks",
                "resin_brick_stairs", "resin_brick_slab", "resin_brick_wall", "chiseled_resin_bricks",
                "resin_brick"},
                new AspectList().add(Aspect.PLANT, 3).add(Aspect.PROTECT, 1));
        registerMinecraftFamily(new String[]{"exposed_copper_bars", "weathered_copper_bars",
                "oxidized_copper_bars", "exposed_copper_chain", "weathered_copper_chain",
                "oxidized_copper_chain", "exposed_lightning_rod", "weathered_lightning_rod",
                "oxidized_lightning_rod", "exposed_copper_door", "weathered_copper_door",
                "oxidized_copper_door", "exposed_copper_trapdoor", "weathered_copper_trapdoor",
                "oxidized_copper_trapdoor", "exposed_copper_lantern", "weathered_copper_lantern",
                "oxidized_copper_lantern", "exposed_copper_chest", "weathered_copper_chest",
                "oxidized_copper_chest", "copper_golem_statue", "exposed_copper_golem_statue",
                "weathered_copper_golem_statue", "oxidized_copper_golem_statue"},
                new AspectList().add(Aspect.METAL, 5).add(Aspect.MECHANISM, 2));
        registerMinecraftFamily(new String[]{"brittle_ice", "ice_crystal", "icicle"},
                new AspectList().add(Aspect.COLD, 5).add(Aspect.EARTH, 2));
        registerMinecraftFamily(new String[]{"test_block", "test_instance_block"},
                new AspectList().add(Aspect.MECHANISM, 1));
        registerMinecraftFamily(new String[]{"armadillo_scute"},
                new AspectList().add(Aspect.BEAST, 3).add(Aspect.PROTECT, 3));
        registerMinecraftFamily(new String[]{"ice_ball"},
                new AspectList().add(Aspect.COLD, 2).add(Aspect.WATER, 2));
        registerMinecraftFamily(new String[]{"sulfur_cube_bucket"},
                new AspectList().add(Aspect.ALCHEMY, 5).add(Aspect.FIRE, 5));
        registerMinecraftFamily(new String[]{"blue_egg", "brown_egg"},
                new AspectList().add(Aspect.BEAST, 2).add(Aspect.LIFE, 2));
        registerMinecraftFamily(new String[]{"white_bundle", "orange_bundle", "magenta_bundle",
                "light_blue_bundle", "yellow_bundle", "lime_bundle", "pink_bundle", "gray_bundle",
                "light_gray_bundle", "cyan_bundle", "purple_bundle", "blue_bundle", "brown_bundle",
                "green_bundle", "red_bundle", "black_bundle"},
                new AspectList().add(Aspect.EXCHANGE, 2).add(Aspect.PROTECT, 1));
        registerMinecraftFamily(new String[]{"ocean_monument_map", "woodland_mansion_map",
                "buried_trial_chambers_map", "jungle_pyramid_map", "swamp_hut_map", "desert_village_map",
                "plains_village_map", "savanna_village_map", "snowy_village_map", "taiga_village_map",
                "buried_treasure_map", "buried_ancient_city_map", "buried_mineshaft_map",
                "desert_pyramid_map", "abandoned_camp_map", "warm_ocean_ruins_map"},
                new AspectList().add(Aspect.SENSES, 5).add(Aspect.DESIRE, 2));
        registerMinecraftFamily(new String[]{"wind_charge", "breeze_rod"},
                new AspectList().add(Aspect.AIR, 5).add(Aspect.AVERSION, 3));
        registerMinecraftFamily(new String[]{"music_disc_bounce", "music_disc_creator",
                "music_disc_creator_music_box", "music_disc_flurry", "music_disc_lava_chicken",
                "music_disc_precipice", "music_disc_tears"},
                new AspectList().add(Aspect.SENSES, 5).add(Aspect.DESIRE, 2));
        registerMinecraftFamily(new String[]{"flow_banner_pattern", "guster_banner_pattern"},
                new AspectList().add(Aspect.SENSES, 3));
        registerMinecraftFamily(new String[]{"flow_pottery_sherd", "guster_pottery_sherd",
                "scrape_pottery_sherd"},
                new AspectList().add(Aspect.EARTH, 2).add(Aspect.SENSES, 3));
        registerMinecraftFamily(new String[]{"trial_spawner", "trial_key", "ominous_trial_key", "vault",
                "ominous_bottle"},
                new AspectList().add(Aspect.MECHANISM, 5).add(Aspect.MAGIC, 5).add(Aspect.DESIRE, 3));
        registerMinecraftFamily(new String[]{"chiseled_soulshale"},
                new AspectList().add(Aspect.EARTH, 5).add(Aspect.DARKNESS, 2));
    }

    private static void registerMinecraftFamily(String[] ids, AspectList aspects) {
        for (String id : ids) {
            ArcaneresearchApi.registerObjectTag(Identifier.fromNamespaceAndPath("minecraft", id), aspects.copy());
        }
    }
    private static void registerArcaneresearchItems() {
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_AIR.get()), new AspectList().add(Aspect.AIR, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_FIRE.get()), new AspectList().add(Aspect.FIRE, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_WATER.get()), new AspectList().add(Aspect.WATER, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_EARTH.get()), new AspectList().add(Aspect.EARTH, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_ORDER.get()), new AspectList().add(Aspect.ORDER, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_ENTROPY.get()), new AspectList().add(Aspect.ENTROPY, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_FLUX.get()), new AspectList().add(Aspect.FLUX, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_NETHER.get()), new AspectList().add(Aspect.FIRE, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRYSTAL_ENDER.get()), new AspectList().add(Aspect.ELDRITCH, 15).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag("arcaneresearch:ores/cinnabar", new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.ALCHEMY, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag("arcaneresearch:ores/amber", new AspectList().add(Aspect.EARTH, 5).add(Aspect.TRAP, 10).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CINNABAR_ORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.ALCHEMY, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.AMBER_ORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.TRAP, 10).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.QUARTZ_ORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.DEEPSLATE_CINNABAR_ORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.ALCHEMY, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.DEEPSLATE_AMBER_ORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.TRAP, 10).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.DEEPSLATE_QUARTZ_ORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.QUICKSILVER.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.DEATH, 5).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.AMBER.get()), new AspectList().add(Aspect.TRAP, 10).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.common.items.resources.DimensionShards.netherShard()), new AspectList().add(Aspect.FIRE, 10).add(Aspect.CRYSTAL, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.common.items.resources.DimensionShards.enderShard()), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.CRYSTAL, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_INGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.MAGIC, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_METAL_INGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.VOID, 10).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BRASS_INGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SALIS_MUNDUS.get()), new AspectList().add(Aspect.MAGIC, 5).add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TALLOW.get()), new AspectList().add(Aspect.LIFE, 5).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.ALUMENTUM.get()), new AspectList().add(Aspect.FIRE, 15).add(Aspect.ENERGY, 15).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PLATE_BRASS.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.TOOL, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PLATE_IRON.get()), new AspectList().add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PLATE_THAUMIUM.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PLATE_VOID.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_METAL_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.VOID, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BRASS_NUGGET.get()), new AspectList().add(Aspect.METAL, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMONOMICON.get()), new AspectList().add(Aspect.MIND, 20).add(Aspect.MAGIC, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMOMETER.get()), new AspectList().add(Aspect.SENSES, 10).add(Aspect.AURA, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SCRIBING_TOOLS.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.KNOWLEDGE_FRAGMENT.get()), new AspectList().add(Aspect.MIND, 8));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_KNOWLEDGE.get()), new AspectList().add(Aspect.MIND, 10).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_ARCANE.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_PRESERVED.get()), new AspectList().add(Aspect.LIFE, 10).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_ANCIENT.get()), new AspectList().add(Aspect.EARTH, 10).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_ELDRITCH.get()), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_KNOWLEDGE.get()), new AspectList().add(Aspect.MIND, 15).add(Aspect.SENSES, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_TWISTED.get()), new AspectList().add(Aspect.ENTROPY, 10).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIO_RITES.get()), new AspectList().add(Aspect.DEATH, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TAINT_SLIME.get()), new AspectList().add(Aspect.FLUX, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TAINT_TENDRIL.get()), new AspectList().add(Aspect.FLUX, 5).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModFluids.PURIFYING_FLUID_BUCKET.get()), new AspectList(new ItemStack(Items.BUCKET)).add(Aspect.MIND, 15).add(Aspect.ORDER, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PECH_WAND.get()), new AspectList().add(Aspect.MAN, 5).add(Aspect.MAGIC, 10).add(Aspect.TOOL, 5));


        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_SUN.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_STARS_1.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_STARS_2.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_STARS_3.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_STARS_4.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_1.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_2.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_3.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_4.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_5.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_6.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_7.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CELESTIAL_NOTES_MOON_8.get()), new AspectList().add(Aspect.MIND, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_CAP.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.FOCUS_POUCH.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_FIRE.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.FIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_FROST.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.COLD, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_SHOCK.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.ENERGY, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_EXCAVATION.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.EARTH, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_BUILDER.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.CRAFT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_TRADE.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.EXCHANGE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_HOLE.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.MOTION, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_GRAPPLE.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.MOTION, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_SHARD.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_PRIMAL.get()), new AspectList().add(Aspect.MAGIC, 15).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_HELLBAT.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.FIRE, 10).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_PECH.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.EXCHANGE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_FOCUS_WARDING.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.PROTECT, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(WandItems.WAND_PECH_BLAST.get()), new AspectList().add(Aspect.ENERGY, 10).add(Aspect.ENTROPY, 5));
        // Infusion-only foci: the infusion catalog never feeds the aspect
        // fallback, so these need explicit entries. MAGIC + effect mirrors the
        // older wand focus siblings above.
        modItem("wand_focus_flight", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.FLIGHT, 10).add(Aspect.AIR, 5));
        modItem("wand_focus_dislocation", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.MOTION, 10).add(Aspect.EXCHANGE, 5));
        modItem("wand_focus_telekinesis", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.MOTION, 10).add(Aspect.AIR, 3));
        modItem("wand_focus_smelt", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.FIRE, 10));
        modItem("wand_focus_heal", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.LIFE, 10));
        modItem("wand_focus_ender_chest", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.VOID, 10).add(Aspect.EXCHANGE, 5));
        modItem("wand_focus_deflect", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.PROTECT, 10).add(Aspect.MOTION, 5));
        modItem("wand_focus_xp_drain", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.MIND, 10));
        modItem("wand_focus_shadowbeam", new AspectList().add(Aspect.MAGIC, 10).add(Aspect.DARKNESS, 10));
        try {
            if (arcaneresearch.discovered.note.DiscoveredNoteSetup.getNoteItem() != null) {
                ArcaneresearchApi.registerObjectTag(
                        new ItemStack(arcaneresearch.discovered.note.DiscoveredNoteSetup.getNoteItem()),
                        new AspectList().add(Aspect.MAGIC, 5).add(Aspect.MIND, 10));
            }
        } catch (Exception ignored) {
        }
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PHIAL_EMPTY.get()), new AspectList().add(Aspect.VOID, 3).add(Aspect.CRYSTAL, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.WISP_ESSENCE.get()), new AspectList().add(Aspect.AURA, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LOOT_BAG_COMMON.get()), new AspectList().add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LOOT_BAG_UNCOMMON.get()), new AspectList().add(Aspect.DESIRE, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LOOT_BAG_RARE.get()), new AspectList().add(Aspect.DESIRE, 30));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PRIMORDIAL_PEARL.get()), new AspectList()
                .add(Aspect.AIR, 10).add(Aspect.FIRE, 10).add(Aspect.WATER, 10)
                .add(Aspect.EARTH, 10).add(Aspect.ORDER, 10).add(Aspect.ENTROPY, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TRIPLE_MEAT_TREAT.get()), new AspectList().add(Aspect.LIFE, 10).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.ZOMBIE_BRAIN.get()), new AspectList().add(Aspect.LIFE, 5).add(Aspect.MIND, 20).add(Aspect.UNDEAD, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_FIBRE.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.FLUX, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GREATWOOD_LOG.get()), new AspectList().add(Aspect.PLANT, 20).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SILVERWOOD_LOG.get()), new AspectList().add(Aspect.PLANT, 20).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_LOG.get()), new AspectList().add(Aspect.PLANT, 20).add(Aspect.FLUX, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GREATWOOD_LEAVES.get()), new AspectList().add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SILVERWOOD_LEAVES.get()), new AspectList().add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_LEAVES.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.FLUX, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GREATWOOD_SAPLING.get()), new AspectList().add(Aspect.PLANT, 15).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SILVERWOOD_SAPLING.get()), new AspectList().add(Aspect.PLANT, 15).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_SAPLING.get()), new AspectList().add(Aspect.PLANT, 15).add(Aspect.FLUX, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GREATWOOD_PLANKS.get()), new AspectList().add(Aspect.PLANT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SILVERWOOD_PLANKS.get()), new AspectList().add(Aspect.PLANT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_PLANKS.get()), new AspectList().add(Aspect.PLANT, 3).add(Aspect.FLUX, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GREATWOOD_WOOD.get()), new AspectList().add(Aspect.PLANT, 20).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SILVERWOOD_WOOD.get()), new AspectList().add(Aspect.PLANT, 20).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_WOOD.get()), new AspectList().add(Aspect.PLANT, 20).add(Aspect.FLUX, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SHIMMERLEAF.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AURA, 10).add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CINDERPEARL.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.AURA, 5).add(Aspect.FIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.VISHROOM.get()), new AspectList().add(Aspect.PLANT, 2).add(Aspect.DEATH, 1).add(Aspect.MAGIC, 1).add(Aspect.ENTROPY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.NIGHTSHADE_BUSH.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.DEATH, 5).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.INFUSED_FARMLAND.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.WATER, 2).add(Aspect.MAGIC, 2).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.INFUSED_GRAIN.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.LIFE, 2).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ANCIENT_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ANCIENT_STONE_TILE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ANCIENT_STONE_ROCK.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ANCIENT_STONE_DOORWAY.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.ELDRITCH, 5).add(Aspect.TRAP, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ANCIENT_STONE_GLYPHED.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.ELDRITCH, 5).add(Aspect.MIND, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ELDRITCH_STONE_TILE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ARCANE_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ARCANE_STONE_BRICK.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.MAGIC, 3).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.THAUMIUM_BLOCK.get()), new AspectList().add(Aspect.METAL, 80).add(Aspect.MAGIC, 80));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.VOID_METAL_BLOCK.get()), new AspectList().add(Aspect.METAL, 80).add(Aspect.VOID, 80).add(Aspect.DARKNESS, 40));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BRASS_BLOCK.get()), new AspectList().add(Aspect.METAL, 80).add(Aspect.TOOL, 40));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.POROUS_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ARCANE_WORKBENCH.get()), new AspectList().add(Aspect.CRAFT, 20).add(Aspect.MAGIC, 5).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRUCIBLE.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.CRAFT, 20).add(Aspect.ALCHEMY, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.RESEARCH_TABLE.get()), new AspectList().add(Aspect.MIND, 10).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.INFUSION_MATRIX.get()), new AspectList().add(Aspect.MAGIC, 20).add(Aspect.CRAFT, 15).add(Aspect.ELDRITCH, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PEDESTAL_ARCANE.get()), new AspectList().add(Aspect.MAGIC, 3).add(Aspect.AIR, 3).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PEDESTAL_ANCIENT.get()), new AspectList().add(Aspect.MAGIC, 3).add(Aspect.ELDRITCH, 3).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PEDESTAL_ELDRITCH.get()), new AspectList().add(Aspect.MAGIC, 3).add(Aspect.ELDRITCH, 5).add(Aspect.VOID, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.GOGGLES.get()), new AspectList().add(Aspect.SENSES, 10).add(Aspect.AURA, 10).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_HELM.get()), new AspectList().add(Aspect.METAL, 20).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_CHEST.get()), new AspectList().add(Aspect.METAL, 35).add(Aspect.MAGIC, 35).add(Aspect.PROTECT, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_LEGS.get()), new AspectList().add(Aspect.METAL, 30).add(Aspect.MAGIC, 30).add(Aspect.PROTECT, 12));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_BOOTS.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.MAGIC, 15).add(Aspect.PROTECT, 8));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_HELM.get()), new AspectList().add(Aspect.METAL, 20).add(Aspect.VOID, 20).add(Aspect.PROTECT, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_CHEST.get()), new AspectList().add(Aspect.METAL, 35).add(Aspect.VOID, 35).add(Aspect.PROTECT, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_LEGS.get()), new AspectList().add(Aspect.METAL, 30).add(Aspect.VOID, 30).add(Aspect.PROTECT, 18));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_BOOTS.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.VOID, 15).add(Aspect.PROTECT, 12));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_SWORD.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.MAGIC, 10).add(Aspect.AVERSION, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_PICK.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.MAGIC, 15).add(Aspect.TOOL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_AXE.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.MAGIC, 15).add(Aspect.TOOL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_SHOVEL.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 5).add(Aspect.TOOL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_HOE.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.MAGIC, 10).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_SWORD.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.VOID, 10).add(Aspect.AVERSION, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_PICK.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.VOID, 15).add(Aspect.TOOL, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_AXE.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.VOID, 15).add(Aspect.TOOL, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_SHOVEL.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.VOID, 5).add(Aspect.TOOL, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_HOE.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.VOID, 10).add(Aspect.TOOL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_BLADE.get()), new AspectList().add(Aspect.METAL,
                15).add(Aspect.ELDRITCH, 10).add(Aspect.DEATH, 10).add(Aspect.AVERSION, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_HELMET), new AspectList().add(Aspect.METAL, 42));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_CHESTPLATE), new AspectList().add(Aspect.METAL, 67));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_LEGGINGS), new AspectList().add(Aspect.METAL, 58));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_BOOTS), new AspectList().add(Aspect.METAL, 33));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_PLATE_CHEST.get()), new AspectList().add(Aspect.METAL, 67).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_PRAETOR_CHEST.get()), new AspectList().add(Aspect.METAL, 67).add(Aspect.ELDRITCH, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_ROBE_CHEST.get()), new AspectList().add(Aspect.BEAST, 22).add(Aspect.PROTECT, 22).add(Aspect.MAGIC, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_PLATE_LEGS.get()), new AspectList().add(Aspect.METAL, 58).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_PRAETOR_LEGS.get()), new AspectList().add(Aspect.METAL, 58).add(Aspect.ELDRITCH, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_ROBE_LEGS.get()), new AspectList().add(Aspect.BEAST, 20).add(Aspect.PROTECT, 20).add(Aspect.MAGIC, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_PLATE_HELM.get()), new AspectList().add(Aspect.METAL, 42).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_PRAETOR_HELM.get()), new AspectList().add(Aspect.METAL, 42).add(Aspect.ELDRITCH, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_ROBE_HELM.get()), new AspectList().add(Aspect.BEAST, 14).add(Aspect.PROTECT, 14).add(Aspect.MAGIC, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_BOOTS.get()), new AspectList().add(Aspect.METAL, 33).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CASTER_BASIC.get()), new AspectList().add(Aspect.MAGIC, 20).add(Aspect.AURA, 10).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.FOCUS_BLANK.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.FOCUS_ADVANCED.get()), new AspectList().add(Aspect.MAGIC, 20).add(Aspect.AURA, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.FOCUS_1.get()), new AspectList().add(Aspect.MAGIC, 15).add(Aspect.AURA, 5).add(Aspect.AVERSION, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.AMULET_VIS_FOUND.get()), new AspectList().add(Aspect.AURA, 20).add(Aspect.METAL, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.AMULET_VIS_CRAFTED.get()), new AspectList().add(Aspect.AURA, 20).add(Aspect.METAL, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIOS_RING_APPRENTICE.get()), new AspectList().add(Aspect.AURA, 5).add(Aspect.METAL, 5).add(Aspect.MAGIC, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLOUD_RING.get()), new AspectList().add(Aspect.FLIGHT, 15).add(Aspect.AIR, 15).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.common.items.tainted.TaintedItems.LUMOS_RING.get()), new AspectList().add(Aspect.LIGHT, 35).add(Aspect.SENSES, 25).add(Aspect.AURA, 10).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.JAR_NORMAL.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.JAR_GOLD.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.CRYSTAL, 5).add(Aspect.METAL, 5).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.JAR_BRASS.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.CRYSTAL, 5).add(Aspect.METAL, 5).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.JAR_THAUMIUM.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.CRYSTAL, 5).add(Aspect.METAL, 5).add(Aspect.MAGIC, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.JAR_VOID.get()), new AspectList().add(Aspect.VOID, 20).add(Aspect.CRYSTAL, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.JAR_BRAIN.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.CRYSTAL, 5).add(Aspect.MIND, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.RIFT_JAR.get()), new AspectList().add(Aspect.VOID, 20).add(Aspect.ELDRITCH, 5).add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.RIFT_MOVER_INPUT.get()),
                new AspectList().add(Aspect.ELDRITCH, 20).add(Aspect.MECHANISM, 20)
                        .add(Aspect.METAL, 10).add(Aspect.VOID, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.RIFT_MOVER_OUTPUT.get()),
                new AspectList().add(Aspect.ELDRITCH, 20).add(Aspect.MECHANISM, 20)
                        .add(Aspect.ENERGY, 10).add(Aspect.VOID, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ALEMBIC.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.ALCHEMY, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CENTRIFUGE.get()), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.ALCHEMY, 10).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TUBE_NORMAL.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.VOID, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.SMELTER.get()), new AspectList().add(Aspect.FIRE, 15).add(Aspect.METAL, 10).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.HUNGRY_CHEST.get()), new AspectList().add(Aspect.VOID, 20).add(Aspect.DESIRE, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ARCANE_EAR.get()), new AspectList().add(Aspect.SENSES, 20).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BELLOWS.get()), new AspectList().add(Aspect.AIR, 10).add(Aspect.MECHANISM, 5).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_IRON.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_GOLD.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5).add(Aspect.DESIRE, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_COPPER.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_CINNABAR.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5).add(Aspect.ALCHEMY, 5).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_QUARTZ.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.CRYSTAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.ENCHANTED_FABRIC.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.MAGIC, 5).add(Aspect.BEAST, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.MIRRORED_GLASS.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.MOTION, 5).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_SEED.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.ELDRITCH, 5).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.FILTER.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.VOID, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.MORPHIC_RESONATOR.get()), new AspectList().add(Aspect.AURA, 5).add(Aspect.EXCHANGE, 5).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VIS_RESONATOR.get()), new AspectList().add(Aspect.AURA, 10).add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.JAR_BRACE.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.MECHANISM_SIMPLE.get()), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.MECHANISM_COMPLEX.get()), new AspectList().add(Aspect.MECHANISM, 20).add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BRAIN_CLOCKWORK.get()), new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.MIND, 20).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BRAIN_CURIOUS.get()), new AspectList().add(Aspect.LIFE, 5).add(Aspect.MIND, 25).add(Aspect.SENSES, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LOOT_CRATE_COMMON.get()), new AspectList().add(Aspect.DESIRE, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LOOT_CRATE_UNCOMMON.get()), new AspectList().add(Aspect.DESIRE, 20).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LOOT_CRATE_RARE.get()), new AspectList().add(Aspect.DESIRE, 30).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LOOT_URN_COMMON.get()), new AspectList().add(Aspect.DESIRE, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LOOT_URN_UNCOMMON.get()), new AspectList().add(Aspect.DESIRE, 20).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LOOT_URN_RARE.get()), new AspectList().add(Aspect.DESIRE, 30).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModFluids.LIQUID_DEATH_BUCKET.get()), new AspectList(new ItemStack(Items.BUCKET)).add(Aspect.DEATH, 15).add(Aspect.ENTROPY, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PURIFYING_FLUID.get()), new AspectList().add(Aspect.LIFE, 20).add(Aspect.WATER, 10).add(Aspect.MAGIC, 10).add(Aspect.ORDER, 5));
        AspectList bannerAspects = new AspectList().add(Aspect.CRAFT, 5).add(Aspect.SENSES, 5).add(Aspect.BEAST, 3);
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_WHITE.get()), bannerAspects.copy().add(Aspect.LIGHT, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_ORANGE.get()), bannerAspects.copy().add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_MAGENTA.get()), bannerAspects.copy().add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_LIGHT_BLUE.get()), bannerAspects.copy().add(Aspect.AIR, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_YELLOW.get()), bannerAspects.copy().add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_LIME.get()), bannerAspects.copy().add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_PINK.get()), bannerAspects.copy().add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_GRAY.get()), bannerAspects.copy().add(Aspect.ENTROPY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_LIGHT_GRAY.get()), bannerAspects.copy().add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_CYAN.get()), bannerAspects.copy().add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_PURPLE.get()), bannerAspects.copy().add(Aspect.MAGIC, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_BLUE.get()), bannerAspects.copy().add(Aspect.WATER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_BROWN.get()), bannerAspects.copy().add(Aspect.EARTH, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_GREEN.get()), bannerAspects.copy().add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_RED.get()), bannerAspects.copy().add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_BLACK.get()), bannerAspects.copy().add(Aspect.DARKNESS, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.BANNER_CRIMSON_CULT.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.SENSES, 5).add(Aspect.ELDRITCH, 10).add(Aspect.DARKNESS, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.VISNERITEORE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.METAL, 10).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VISNERITEINGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.ELDRITCH, 5).add(Aspect.AURA, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VISNERITESCRAP.get()), new AspectList().add(Aspect.METAL, 3).add(Aspect.ENTROPY, 5).add(Aspect.ELDRITCH, 2));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ELDRITCH_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ELDRITCH_STONE_SLAB.get()), new AspectList().add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ELDRITCH_PILLAR.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.ELDRITCH_STAIRS_ITEM.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.ELDRITCH_ALTAR_ITEM.get()), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MAGIC, 5).add(Aspect.AURA, 5).add(Aspect.DARKNESS, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.ELDRITCH_CAP_ITEM.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5).add(Aspect.VOID, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.ELDRITCH_TRAP_ITEM.get()), new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.TRAP, 15).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.ELDRITCH_CRAB_ITEM.get()), new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.TRAP, 10).add(Aspect.BEAST, 10));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.AMBER_BRICK.get()), new AspectList().add(Aspect.TRAP, 5).add(Aspect.CRYSTAL, 10).add(Aspect.ORDER, 2));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_SOIL.get()), new AspectList().add(Aspect.FLUX, 10).add(Aspect.PLANT, 5).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_ROCK.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.FLUX, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_CRUST.get()), new AspectList().add(Aspect.FLUX, 10).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_GEYSER.get()), new AspectList().add(Aspect.FLUX, 15).add(Aspect.FIRE, 5).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_LOG.get()), new AspectList().add(Aspect.PLANT, 10).add(Aspect.FLUX, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TAINT_FEATURE.get()), new AspectList().add(Aspect.FLUX, 10).add(Aspect.PLANT, 5).add(Aspect.ELDRITCH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GRASS_AMBIENT.get()), new AspectList().add(Aspect.PLANT, 5).add(Aspect.EARTH, 3).add(Aspect.AURA, 3));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PAVING_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ORDER, 3).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PAVING_STONE_TRAVEL.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.MOTION, 10).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PAVING_STONE_BARRIER.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.PROTECT, 10).add(Aspect.TRAP, 5).add(Aspect.MAGIC, 3));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LAMP_ARCANE.get()), new AspectList().add(Aspect.MAGIC, 10).add(Aspect.LIGHT, 5).add(Aspect.MOTION, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LAMP_GROWTH.get()), new AspectList().add(Aspect.PLANT, 10).add(Aspect.LIFE, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.LAMP_FERTILITY.get()), new AspectList().add(Aspect.LIFE, 10).add(Aspect.PLANT, 5).add(Aspect.MAGIC, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.STABILIZER_ADVANCED_ITEM.get()), new AspectList().add(Aspect.AURA, 15).add(Aspect.MAGIC, 10).add(Aspect.ORDER, 5).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.OBSIDIAN_TOTEM_ITEM.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5).add(Aspect.PROTECT, 10).add(Aspect.DARKNESS, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.EVERFULL_URN.get()), new AspectList().add(Aspect.WATER, 15).add(Aspect.DESIRE, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.MIRROR_ITEM.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.MOTION, 5).add(Aspect.VOID, 5).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.MIRROR_ESSENTIA.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.ALCHEMY, 5).add(Aspect.VOID, 5).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.FORTIFIED_GLASS.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.PROTECT, 5).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.FORTIFIED_GLASS_PANE.get()), new AspectList().add(Aspect.CRYSTAL, 3).add(Aspect.PROTECT, 3).add(Aspect.MAGIC, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.STARFIELD_GLASS_RIFT.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.VOID, 5).add(Aspect.ELDRITCH, 3).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.STARFIELD_GLASS_FRACTURE.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.VOID, 8).add(Aspect.ELDRITCH, 3).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.STARFIELD_GLASS_MIRROR.get()), new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.VOID, 5).add(Aspect.EXCHANGE, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CONDENSER_LATTICE.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.VOID, 5).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CONDENSER_LATTICE_DIRTY.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.VOID, 5).add(Aspect.FLUX, 5).add(Aspect.ENTROPY, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.VOID_SIPHON.get()), new AspectList().add(Aspect.VOID, 15).add(Aspect.DARKNESS, 5).add(Aspect.MOTION, 5).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ESSENTIA_RESERVOIR.get()), new AspectList().add(Aspect.VOID, 15).add(Aspect.CRYSTAL, 5).add(Aspect.ORDER, 5).add(Aspect.ALCHEMY, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.FLUX_SCRUBBER.get()), new AspectList().add(Aspect.FLUX, 10).add(Aspect.ORDER, 10).add(Aspect.MECHANISM, 5).add(Aspect.MAGIC, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.COPPER_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.EXCHANGE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TIN_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SILVER_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.LIGHT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LEAD_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.DEATH, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RAREEARTH_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.ENERGY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.QUICKSILVER_NUGGET.get()), new AspectList().add(Aspect.METAL, 1).add(Aspect.DEATH, 1).add(Aspect.ALCHEMY, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.QUARTZ_NUGGET.get()), new AspectList().add(Aspect.CRYSTAL, 1));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TIN_INGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.ORDER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SILVER_INGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LEAD_INGOT.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.DEATH, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_TIN.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5).add(Aspect.EXCHANGE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_SILVER.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5).add(Aspect.LIGHT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CLUSTER_LEAD.get()), new AspectList().add(Aspect.ORDER, 5).add(Aspect.METAL, 15).add(Aspect.EARTH, 5).add(Aspect.DEATH, 3));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BOTTLE_TAINT.get()), new AspectList().add(Aspect.FLUX, 10).add(Aspect.VOID, 5).add(Aspect.ALCHEMY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SANITY_SOAP.get()), new AspectList().add(Aspect.ORDER, 10).add(Aspect.ALCHEMY, 5).add(Aspect.LIFE, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BATH_SALTS.get()), new AspectList().add(Aspect.WATER, 10).add(Aspect.LIFE, 10).add(Aspect.MAGIC, 5).add(Aspect.SENSES, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.TURRET_PLACER_BORE.get()), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.TOOL, 10).add(Aspect.MOTION, 5).add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CAUSALITY_COLLAPSER.get()), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.ENTROPY, 10).add(Aspect.VOID, 5).add(Aspect.MOTION, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.HAND_MIRROR.get()), new AspectList().add(Aspect.SENSES, 10).add(Aspect.CRYSTAL, 5).add(Aspect.MOTION, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_AMULET.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_AMULET_EMERGENCY.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 25).add(Aspect.SOUL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_RING_LESSER.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 10).add(Aspect.PROTECT, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_RING.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 20));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_RING_CHARGED.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 25).add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_RING_REGEN.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 20).add(Aspect.LIFE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_GIRDLE.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 25));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNIC_GIRDLE_KINETIC.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.MAGIC, 20).add(Aspect.PROTECT, 20).add(Aspect.MOTION, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VERDANT_CHARM.get()), new AspectList().add(Aspect.LIFE, 15).add(Aspect.PLANT, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VERDANT_CHARM_LIFE.get()), new AspectList().add(Aspect.LIFE, 20).add(Aspect.PLANT, 10).add(Aspect.MAGIC, 5).add(Aspect.AURA, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VERDANT_CHARM_SUSTAIN.get()), new AspectList().add(Aspect.LIFE, 10).add(Aspect.PLANT, 5).add(Aspect.DESIRE, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIOS_RING_FANCY.get()), new AspectList().add(Aspect.AURA, 5).add(Aspect.METAL, 5).add(Aspect.DESIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIOSITY_BAND.get()), new AspectList().add(Aspect.MIND, 20).add(Aspect.SENSES, 10).add(Aspect.DESIRE, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOIDSEER_CHARM.get()), new AspectList().add(Aspect.VOID, 10).add(Aspect.SENSES, 15).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHARM_UNDYING.get()), new AspectList().add(Aspect.LIFE, 20).add(Aspect.SOUL, 15).add(Aspect.PROTECT, 10).add(Aspect.UNDEAD, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.GOLEM_PLACER.get()), new AspectList().add(Aspect.MECHANISM, 15).add(Aspect.METAL, 10).add(Aspect.SOUL, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BLANK_SEAL.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_BLANK.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.ORDER, 3).add(Aspect.VOID, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_PICKUP.get()), new AspectList().add(Aspect.EXCHANGE, 5).add(Aspect.MOTION, 5).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_PICKUP_ADVANCED.get()), new AspectList().add(Aspect.EXCHANGE, 10).add(Aspect.MOTION, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_EMPTY.get()), new AspectList().add(Aspect.EXCHANGE, 5).add(Aspect.ENTROPY, 5).add(Aspect.VOID, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_EMPTY_ADVANCED.get()), new AspectList().add(Aspect.EXCHANGE, 10).add(Aspect.ENTROPY, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_FILL.get()), new AspectList().add(Aspect.EXCHANGE, 5).add(Aspect.ALCHEMY, 5).add(Aspect.CRAFT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_FILL_ADVANCED.get()), new AspectList().add(Aspect.EXCHANGE, 10).add(Aspect.ALCHEMY, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_GUARD.get()), new AspectList().add(Aspect.PROTECT, 10).add(Aspect.AVERSION, 5).add(Aspect.MECHANISM, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_GUARD_ADVANCED.get()), new AspectList().add(Aspect.PROTECT, 15).add(Aspect.AVERSION, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_BUTCHER.get()), new AspectList().add(Aspect.DEATH, 10).add(Aspect.BEAST, 5).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_HARVEST.get()), new AspectList().add(Aspect.PLANT, 10).add(Aspect.TOOL, 5).add(Aspect.LIFE, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_LUMBER.get()), new AspectList().add(Aspect.PLANT, 10).add(Aspect.TOOL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_BREAKER.get()), new AspectList().add(Aspect.TOOL, 10).add(Aspect.EARTH, 5).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_BREAKER_ADVANCED.get()), new AspectList().add(Aspect.TOOL, 15).add(Aspect.EARTH, 10).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_PROVIDE.get()), new AspectList().add(Aspect.EXCHANGE, 5).add(Aspect.DESIRE, 3).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_STOCK.get()), new AspectList().add(Aspect.ORDER, 10).add(Aspect.MIND, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.SEAL_USE.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.TOOL, 5).add(Aspect.MECHANISM, 3));


        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_CULT_AMULET.get()),
                new AspectList().add(Aspect.ELDRITCH, 15).add(Aspect.DARKNESS, 10)
                        .add(Aspect.MAGIC, 10).add(Aspect.AVERSION, 5));
        registerFilledLabelAspects();
    }







    private static void registerFilledLabelAspects() {
        for (Aspect aspect : Aspect.aspects.values()) {
            if (aspect == null) {
                continue;
            }
            ItemStack label = new ItemStack(ModItems.LABEL_FILLED.get());
            net.minecraft.world.item.component.CustomData.update(
                    net.minecraft.core.component.DataComponents.CUSTOM_DATA, label,
                    tag -> tag.putString("aspect", aspect.getTag()));
            ArcaneresearchApi.registerObjectTag(label, new AspectList().add(aspect, 1));
        }
    }










    private static void registerNewContentAspects() {
        registerUtilityEntities();
        registerNewItems();
        registerSpawnEggs();
    }







    private static void registerUtilityEntities() {

        ArcaneresearchApi.registerEntityTag("minecraft:arrow",
                new AspectList().add(Aspect.MOTION, 5).add(Aspect.METAL, 1).add(Aspect.TOOL, 1));
        ArcaneresearchApi.registerEntityTag("minecraft:spectral_arrow",
                new AspectList().add(Aspect.MOTION, 5).add(Aspect.MAGIC, 5).add(Aspect.SOUL, 3));
        ArcaneresearchApi.registerEntityTag("minecraft:trident",
                new AspectList().add(Aspect.METAL, 10).add(Aspect.MOTION, 10)
                        .add(Aspect.WATER, 5).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:snowball",
                new AspectList().add(Aspect.COLD, 5).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:egg",
                new AspectList().add(Aspect.LIFE, 5).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:ender_pearl",
                new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MOTION, 10).add(Aspect.EXCHANGE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:eye_of_ender",
                new AspectList().add(Aspect.ELDRITCH, 15).add(Aspect.SENSES, 10).add(Aspect.MOTION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:potion",
                new AspectList().add(Aspect.ALCHEMY, 10).add(Aspect.WATER, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:experience_bottle",
                new AspectList().add(Aspect.MIND, 10).add(Aspect.ALCHEMY, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:firework_rocket",
                new AspectList().add(Aspect.FIRE, 10).add(Aspect.MOTION, 10).add(Aspect.ENERGY, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:fireball",
                new AspectList().add(Aspect.FIRE, 15).add(Aspect.MOTION, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:small_fireball",
                new AspectList().add(Aspect.FIRE, 10).add(Aspect.MOTION, 8).add(Aspect.MAGIC, 3));
        ArcaneresearchApi.registerEntityTag("minecraft:dragon_fireball",
                new AspectList().add(Aspect.FIRE, 20).add(Aspect.MOTION, 10).add(Aspect.ELDRITCH, 10));
        ArcaneresearchApi.registerEntityTag("minecraft:wither_skull",
                new AspectList().add(Aspect.UNDEAD, 15).add(Aspect.DEATH, 10).add(Aspect.FIRE, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:shulker_bullet",
                new AspectList().add(Aspect.ELDRITCH, 5).add(Aspect.MOTION, 5).add(Aspect.FLIGHT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:llama_spit",
                new AspectList().add(Aspect.BEAST, 5).add(Aspect.MOTION, 5).add(Aspect.AVERSION, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:evoker_fangs",
                new AspectList().add(Aspect.MAGIC, 10).add(Aspect.EARTH, 5).add(Aspect.TRAP, 5));


        ArcaneresearchApi.registerEntityTag("minecraft:boat",
                new AspectList().add(Aspect.PLANT, 10).add(Aspect.WATER, 5).add(Aspect.TOOL, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:chest_boat",
                new AspectList().add(Aspect.PLANT, 10).add(Aspect.WATER, 5)
                        .add(Aspect.TOOL, 5).add(Aspect.CRAFT, 3));
        for (String id : new String[]{"minecraft:minecart", "minecraft:chest_minecart",
                "minecraft:furnace_minecart", "minecraft:hopper_minecart",
                "minecraft:tnt_minecart", "minecraft:spawner_minecart",
                "minecraft:command_block_minecart"}) {
            ArcaneresearchApi.registerEntityTag(id,
                    new AspectList().add(Aspect.METAL, 10).add(Aspect.MECHANISM, 10).add(Aspect.MOTION, 5));
        }
        ArcaneresearchApi.registerEntityTag("minecraft:tnt",
                new AspectList().add(Aspect.FIRE, 15).add(Aspect.ENERGY, 10).add(Aspect.ENTROPY, 10));


        ArcaneresearchApi.registerEntityTag("minecraft:armor_stand",
                new AspectList().add(Aspect.MAN, 5).add(Aspect.MECHANISM, 5).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:item_frame",
                new AspectList().add(Aspect.CRAFT, 5).add(Aspect.MAN, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:glow_item_frame",
                new AspectList().add(Aspect.CRAFT, 5).add(Aspect.MAN, 5).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerEntityTag("minecraft:painting",
                new AspectList().add(Aspect.CRAFT, 5).add(Aspect.SENSES, 5).add(Aspect.PLANT, 3));
        ArcaneresearchApi.registerEntityTag("minecraft:leash_knot",
                new AspectList().add(Aspect.TRAP, 5).add(Aspect.PLANT, 5).add(Aspect.MOTION, 3));
    }

     
    private static void item(String path, AspectList aspects) {
        ArcaneresearchApi.registerObjectTag(Identifier.parse("minecraft:" + path), aspects);
    }

    /** Registers one mod item by id (not an item tag). */
    private static void modItem(String path, AspectList aspects) {
        ArcaneresearchApi.registerObjectTag(Identifier.parse("arcaneresearch:" + path), aspects);
    }

     
    private static AspectList a(Aspect aspect, int amount) {
        return new AspectList().add(aspect, amount);
    }







    private static void registerNewItems() {

        for (String stage : new String[]{"exposed", "weathered", "oxidized"}) {
            item(stage + "_copper", a(Aspect.METAL, 10).add(Aspect.EXCHANGE, 5));
            item(stage + "_cut_copper", a(Aspect.METAL, 10).add(Aspect.EXCHANGE, 5).add(Aspect.ORDER, 2));
            item(stage + "_cut_copper_stairs", a(Aspect.METAL, 5).add(Aspect.EXCHANGE, 3));
            item(stage + "_cut_copper_slab", a(Aspect.METAL, 5).add(Aspect.EXCHANGE, 3));
        }


        item("calcite", a(Aspect.EARTH, 5).add(Aspect.CRYSTAL, 3).add(Aspect.ORDER, 2));
        item("smooth_stone", a(Aspect.EARTH, 5).add(Aspect.ORDER, 2));
        item("smooth_stone_slab", a(Aspect.EARTH, 3).add(Aspect.ORDER, 1));
        item("dripstone_block", a(Aspect.EARTH, 5).add(Aspect.WATER, 3));
        item("pointed_dripstone", a(Aspect.EARTH, 3).add(Aspect.WATER, 3));
        item("mud", a(Aspect.EARTH, 5).add(Aspect.WATER, 3));
        item("mud_brick_slab", a(Aspect.EARTH, 3).add(Aspect.WATER, 2));
        item("rooted_dirt", a(Aspect.EARTH, 5).add(Aspect.PLANT, 2));
        item("soul_soil", a(Aspect.EARTH, 3).add(Aspect.SOUL, 5));
        item("basalt", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5));
        item("polished_basalt", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.ORDER, 2));
        item("smooth_basalt", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.ORDER, 2));


        item("crimson_nylium", a(Aspect.EARTH, 5).add(Aspect.PLANT, 3).add(Aspect.FIRE, 3));
        item("warped_nylium", a(Aspect.EARTH, 5).add(Aspect.PLANT, 3).add(Aspect.SOUL, 3));
        item("blackstone", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.DARKNESS, 3));
        item("blackstone_slab", a(Aspect.EARTH, 3).add(Aspect.FIRE, 3).add(Aspect.DARKNESS, 2));
        item("blackstone_stairs", a(Aspect.EARTH, 3).add(Aspect.FIRE, 3).add(Aspect.DARKNESS, 2));
        item("blackstone_wall", a(Aspect.EARTH, 3).add(Aspect.FIRE, 3).add(Aspect.DARKNESS, 2));
        item("gilded_blackstone", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.METAL, 5));
        for (String id : new String[]{"polished_blackstone", "polished_blackstone_slab",
                "polished_blackstone_stairs", "polished_blackstone_wall"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.ORDER, 2));
        }
        for (String id : new String[]{"polished_blackstone_bricks", "polished_blackstone_brick_slab",
                "polished_blackstone_brick_stairs", "polished_blackstone_brick_wall"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.ORDER, 3));
        }
        item("chiseled_polished_blackstone", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.ORDER, 5));
        item("cracked_polished_blackstone_bricks", a(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.ENTROPY, 3));
        for (String id : new String[]{"cracked_deepslate_bricks", "cracked_deepslate_tiles",
                "deepslate_tile_slab", "reinforced_deepslate"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.DARKNESS, 3).add(Aspect.ORDER, 2));
        }
        for (String id : new String[]{"infested_stone_bricks", "infested_mossy_stone_bricks",
                "infested_cracked_stone_bricks", "infested_chiseled_stone_bricks"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.TRAP, 5));
        }
        item("sculk_vein", a(Aspect.SOUL, 10).add(Aspect.DARKNESS, 5));


        for (String id : new String[]{"nether_brick", "nether_bricks", "cracked_nether_bricks",
                "chiseled_nether_bricks", "nether_brick_slab", "nether_brick_stairs",
                "nether_brick_wall", "nether_brick_fence"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.FIRE, 2));
        }


        for (String id : new String[]{"brick", "bricks", "brick_slab", "brick_stairs", "brick_wall"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.ORDER, 3));
        }
        for (String id : new String[]{"smooth_quartz", "chiseled_quartz_block",
                "quartz_slab", "quartz_stairs", "smooth_quartz_slab", "smooth_quartz_stairs"}) {
            item(id, a(Aspect.CRYSTAL, 5).add(Aspect.EARTH, 3));
        }
        for (String id : new String[]{"smooth_sandstone", "smooth_red_sandstone",
                "smooth_sandstone_slab", "smooth_sandstone_stairs",
                "smooth_red_sandstone_slab", "smooth_red_sandstone_stairs"}) {
            item(id, a(Aspect.EARTH, 5).add(Aspect.ORDER, 2));
        }
        item("petrified_oak_slab", a(Aspect.PLANT, 5).add(Aspect.EARTH, 3).add(Aspect.ENTROPY, 3));


        item("chipped_anvil", a(Aspect.METAL, 15).add(Aspect.TOOL, 5).add(Aspect.ENTROPY, 2));
        item("damaged_anvil", a(Aspect.METAL, 15).add(Aspect.TOOL, 5).add(Aspect.ENTROPY, 4));


        for (String color : new String[]{"white", "orange", "magenta", "light_blue", "yellow",
                "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
                "brown", "green", "red", "black"}) {
            item(color + "_concrete", a(Aspect.EARTH, 5).add(Aspect.ORDER, 3));
            item(color + "_glazed_terracotta", a(Aspect.EARTH, 5).add(Aspect.ORDER, 3));
        }


        for (String id : new String[]{"bamboo", "bamboo_planks", "bamboo_mosaic",
                "bamboo_block", "stripped_bamboo_block", "bamboo_slab", "bamboo_mosaic_slab",
                "bamboo_fence", "bamboo_stairs", "bamboo_mosaic_stairs", "bamboo_button",
                "bamboo_pressure_plate", "bamboo_door", "bamboo_trapdoor", "bamboo_raft",
                "bamboo_sign"}) {
            item(id, a(Aspect.PLANT, 10).add(Aspect.LIFE, 3));
        }
        for (String id : new String[]{"grass", "seagrass", "sea_pickle", "crimson_fungus",
                "warped_fungus", "crimson_roots", "warped_roots", "nether_sprouts",
                "weeping_vines", "twisting_vines", "moss_carpet", "moss_block",
                "hanging_roots", "big_dripleaf", "small_dripleaf", "kelp",
                "torchflower_seeds", "pitcher_pod", "cocoa_beans", "mushroom_stem",
                "mangrove_roots", "muddy_mangrove_roots"}) {
            item(id, a(Aspect.PLANT, 5).add(Aspect.LIFE, 2));
        }
        item("glow_lichen", a(Aspect.PLANT, 5).add(Aspect.LIGHT, 5));
        item("warped_wart_block", a(Aspect.PLANT, 10).add(Aspect.FIRE, 3));
        item("shroomlight", a(Aspect.PLANT, 5).add(Aspect.LIGHT, 10));
        item("carved_pumpkin", a(Aspect.PLANT, 10).add(Aspect.CRAFT, 2));


        for (String kind : new String[]{"tube", "brain", "bubble", "fire", "horn"}) {
            item(kind + "_coral_block", a(Aspect.LIFE, 5).add(Aspect.WATER, 5));
            item(kind + "_coral", a(Aspect.LIFE, 5).add(Aspect.WATER, 5));
            item(kind + "_coral_fan", a(Aspect.LIFE, 5).add(Aspect.WATER, 5));
            item("dead_" + kind + "_coral_block", a(Aspect.DEATH, 5).add(Aspect.WATER, 3));
            item("dead_" + kind + "_coral", a(Aspect.DEATH, 5).add(Aspect.WATER, 3));
            item("dead_" + kind + "_coral_fan", a(Aspect.DEATH, 5).add(Aspect.WATER, 3));
        }


        for (String id : new String[]{"small_amethyst_bud", "medium_amethyst_bud",
                "large_amethyst_bud", "amethyst_cluster"}) {
            item(id, a(Aspect.CRYSTAL, 10).add(Aspect.EARTH, 3));
        }
        for (String id : new String[]{"ochre_froglight", "verdant_froglight", "pearlescent_froglight"}) {
            item(id, a(Aspect.LIGHT, 15).add(Aspect.LIFE, 5));
        }
        item("crying_obsidian", a(Aspect.DARKNESS, 10).add(Aspect.ELDRITCH, 10).add(Aspect.WATER, 5));


        item("turtle_egg", a(Aspect.LIFE, 5).add(Aspect.BEAST, 5).add(Aspect.EARTH, 3));
        item("sniffer_egg", a(Aspect.LIFE, 5).add(Aspect.BEAST, 10).add(Aspect.SENSES, 5));
        item("frogspawn", a(Aspect.LIFE, 5).add(Aspect.WATER, 5));


        item("suspicious_sand", a(Aspect.EARTH, 5).add(Aspect.SENSES, 3));
        item("suspicious_gravel", a(Aspect.EARTH, 5).add(Aspect.ENTROPY, 2).add(Aspect.SENSES, 3));
        item("decorated_pot", a(Aspect.EARTH, 5).add(Aspect.CRAFT, 5));
        for (String pattern : new String[]{"angler", "archer", "arms_up", "blade", "brewer",
                "burn", "danger", "explorer", "friend", "heart", "heartbreak", "howl",
                "miner", "mourner", "plenty", "prize", "sheaf", "shelter", "skull", "snort"}) {
            item(pattern + "_pottery_sherd", a(Aspect.EARTH, 3).add(Aspect.CRAFT, 3).add(Aspect.SENSES, 3));
        }


        item("scaffolding", a(Aspect.PLANT, 5).add(Aspect.CRAFT, 5).add(Aspect.MECHANISM, 3));
        item("trident", a(Aspect.METAL, 10).add(Aspect.MOTION, 10).add(Aspect.WATER, 5).add(Aspect.TOOL, 5));
        item("heart_of_the_sea", a(Aspect.LIFE, 10).add(Aspect.WATER, 10).add(Aspect.MAGIC, 5));
        item("bell", a(Aspect.METAL, 15).add(Aspect.SENSES, 10).add(Aspect.MAGIC, 5));
        item("piglin_head", a(Aspect.BEAST, 10).add(Aspect.DEATH, 10).add(Aspect.UNDEAD, 5));
        item("pufferfish_bucket", a(Aspect.METAL, 5).add(Aspect.WATER, 10).add(Aspect.DEATH, 5));
        item("bundle", a(Aspect.CRAFT, 5).add(Aspect.PLANT, 5));
        item("firework_star", a(Aspect.FIRE, 10).add(Aspect.ALCHEMY, 5).add(Aspect.ENERGY, 5));
        item("filled_map", a(Aspect.SENSES, 10).add(Aspect.MIND, 5).add(Aspect.CRAFT, 3));
        item("disc_fragment_5", a(Aspect.SENSES, 10).add(Aspect.MAGIC, 5));
        item("music_disc_otherside", a(Aspect.SENSES, 15).add(Aspect.MAGIC, 5));
        for (String id : new String[]{"globe_banner_pattern", "piglin_banner_pattern"}) {
            item(id, a(Aspect.CRAFT, 5).add(Aspect.SENSES, 3));
        }


        item("cracked_stone_bricks", a(Aspect.EARTH, 5).add(Aspect.ENTROPY, 3));


        item("spawner", a(Aspect.EARTH, 10).add(Aspect.TRAP, 10).add(Aspect.MAGIC, 5));
        for (String id : new String[]{"command_block", "repeating_command_block",
                "chain_command_block", "command_block_minecart"}) {
            item(id, a(Aspect.MAGIC, 20).add(Aspect.MIND, 10).add(Aspect.MECHANISM, 10));
        }
        for (String id : new String[]{"barrier", "structure_void"}) {
            item(id, a(Aspect.VOID, 10).add(Aspect.ORDER, 5));
        }
        item("light", a(Aspect.LIGHT, 20).add(Aspect.MAGIC, 5));
        for (String id : new String[]{"structure_block", "jigsaw"}) {
            item(id, a(Aspect.CRAFT, 10).add(Aspect.MECHANISM, 10).add(Aspect.MAGIC, 5));
        }
        item("knowledge_book", a(Aspect.MIND, 15).add(Aspect.MAGIC, 10).add(Aspect.CRAFT, 5));
        item("debug_stick", a(Aspect.TOOL, 10).add(Aspect.MECHANISM, 5).add(Aspect.EXCHANGE, 5));
    }






    /**
     * Content items that are neither tag-registered nor produced by a recipe,
     * so nothing else would give them aspects. Values mirror the closest
     * existing entries (stone family, obsidian, buckets, node devices...).
     */
    private static void registerMissingModAspects() {
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ARCANE_PILLAR.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_SLAB.get()), new AspectList().add(Aspect.PLANT, 2).add(Aspect.FLUX, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.WARPWOOD_STAIRS.get()), new AspectList().add(Aspect.PLANT, 3).add(Aspect.FLUX, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PLACEHOLDER_ANVIL.get()), new AspectList().add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PLACEHOLDER_BARS.get()), new AspectList().add(Aspect.METAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PLACEHOLDER_NETHERBRICK.get()), new AspectList().add(Aspect.EARTH, 3).add(Aspect.FIRE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PLACEHOLDER_OBSIDIAN.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.DARKNESS, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PLACEHOLDER_CAULDRON.get()), new AspectList().add(Aspect.METAL, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.PLACEHOLDER_TABLE.get()), new AspectList().add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GOLEM_BUILDER.get()), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.CRAFT, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.INFERNAL_FURNACE.get()), new AspectList().add(Aspect.FIRE, 15).add(Aspect.MECHANISM, 10).add(Aspect.EARTH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.THAUMATORIUM.get()), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.ALCHEMY, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.THAUMATORIUM_TOP.get()), new AspectList().add(Aspect.MECHANISM, 10).add(Aspect.ALCHEMY, 10).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.AURA_NODE_ITEM.get()), new AspectList().add(Aspect.AURA, 20).add(Aspect.MAGIC, 10).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.JAR_NODE_ITEM.get()), new AspectList().add(Aspect.AURA, 15).add(Aspect.VOID, 10).add(Aspect.CRYSTAL, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.ELDRITCH_PORTAL_ITEM.get()), new AspectList().add(Aspect.ELDRITCH, 30).add(Aspect.DARKNESS, 15).add(Aspect.MOTION, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModFluids.LIQUID_ASPECT_BUCKET.get()), new AspectList().add(Aspect.METAL, 15).add(Aspect.VOID, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.ELDRITCH_OBELISK_PLACER.get()), new AspectList().add(Aspect.ELDRITCH, 10).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.ENCHANTED_PLACEHOLDER.get()), new AspectList().add(Aspect.MAGIC, 5).add(Aspect.CRAFT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CREATIVE_FLUX_SPONGE.get()), new AspectList().add(Aspect.FLUX, 20).add(Aspect.VOID, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CREATIVE_PLACER.get()), new AspectList().add(Aspect.CRAFT, 10).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.RUNED_TABLET.get()), new AspectList().add(Aspect.EARTH, 10).add(Aspect.MIND, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CRIMSON_RITES.get()), new AspectList().add(Aspect.MIND, 10).add(Aspect.MAGIC, 10).add(Aspect.ELDRITCH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMONOMICON_CHEAT.get()), new AspectList().add(Aspect.MIND, 20).add(Aspect.MAGIC, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMONOMICON_CREATIVE.get()), new AspectList().add(Aspect.MIND, 20).add(Aspect.MAGIC, 10).add(Aspect.PLANT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.NIGHTSHADE_BERRIES.get()), new AspectList().add(Aspect.PLANT, 3).add(Aspect.DEATH, 2).add(Aspect.MAGIC, 1));
        registerRemainingModAspects();
    }

    /**
     * Remaining mod items that no direct, tag or recipe entry covers in both
     * trees (or that only one tree's recipes cover). Values follow the existing
     * siblings: quartz for dark quartz, jars for the rift jar, thaumium/void
     * gear for the shields, raw meat for the chunks and tallow candles for the
     * candle/nitor colour families (registered through their item tags).
     */
    private static void registerRemainingModAspects() {
        ArcaneresearchApi.registerObjectTag("arcaneresearch:candles", new AspectList().add(Aspect.LIGHT, 5).add(Aspect.FIRE, 2).add(Aspect.BEAST, 1));
        ArcaneresearchApi.registerObjectTag("arcaneresearch:nitor", new AspectList().add(Aspect.LIGHT, 10).add(Aspect.FIRE, 5).add(Aspect.ENERGY, 5).add(Aspect.MOTION, 2));

        modItem("dark_quartz", new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.DARKNESS, 1));
        modItem("dark_quartz_block", new AspectList().add(Aspect.CRYSTAL, 10).add(Aspect.EARTH, 3).add(Aspect.DARKNESS, 2));
        modItem("chiseled_dark_quartz_block", new AspectList().add(Aspect.CRYSTAL, 10).add(Aspect.ORDER, 2).add(Aspect.DARKNESS, 2));
        modItem("dark_quartz_pillar", new AspectList().add(Aspect.CRYSTAL, 10).add(Aspect.ORDER, 3).add(Aspect.DARKNESS, 2));
        modItem("dark_quartz_slab", new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.EARTH, 2).add(Aspect.DARKNESS, 1));
        modItem("dark_quartz_stairs", new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.EARTH, 2).add(Aspect.DARKNESS, 1));
        modItem("dark_quartz_fence", new AspectList().add(Aspect.CRYSTAL, 5).add(Aspect.EARTH, 2).add(Aspect.DARKNESS, 1));
        modItem("dark_quartz_pressure_plate", new AspectList().add(Aspect.CRYSTAL, 3).add(Aspect.MECHANISM, 2).add(Aspect.DARKNESS, 1));
        modItem("dark_quartz_button", new AspectList().add(Aspect.CRYSTAL, 2).add(Aspect.MECHANISM, 2).add(Aspect.DARKNESS, 1));
        modItem("ichorium_nugget", new AspectList().add(Aspect.METAL, 1).add(Aspect.MAGIC, 1).add(Aspect.LIFE, 1));
        modItem("necromancy_tablet", new AspectList().add(Aspect.SOUL, 10).add(Aspect.UNDEAD, 5).add(Aspect.MAGIC, 5).add(Aspect.EARTH, 3));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ACTIVATOR_RAIL.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.MOTION, 3).add(Aspect.MECHANISM, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.ANCIENT_PILLAR.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ELDRITCH, 5).add(Aspect.ORDER, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.CRUSTED_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.ENTROPY, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.GLOWING_CRUSTED_STONE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.LIGHT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.FLESH_BLOCK.get()), new AspectList().add(Aspect.MAN, 5).add(Aspect.LIFE, 5).add(Aspect.ENTROPY, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.INLAY.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.MAGIC, 3).add(Aspect.ORDER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.OBSIDIAN_TILE.get()), new AspectList().add(Aspect.EARTH, 5).add(Aspect.FIRE, 5).add(Aspect.DARKNESS, 5).add(Aspect.ORDER, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TABLE_STONE.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModBlocks.TABLE_WOOD.get()), new AspectList().add(Aspect.CRAFT, 5).add(Aspect.PLANT, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(AuraBlocks.VIS_RELAY_ITEM.get()), new AspectList().add(Aspect.AURA, 10).add(Aspect.MAGIC, 5).add(Aspect.MECHANISM, 5));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIOS_AMULET_FANCY.get()), new AspectList().add(Aspect.AURA, 5).add(Aspect.METAL, 5).add(Aspect.DESIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CURIOS_GIRDLE_FANCY.get()), new AspectList().add(Aspect.AURA, 5).add(Aspect.METAL, 5).add(Aspect.DESIRE, 15));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.BONE_BOW.get()), new AspectList().add(Aspect.TOOL, 5).add(Aspect.AVERSION, 10).add(Aspect.DEATH, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.GOLEM_BELL.get()), new AspectList().add(Aspect.TOOL, 10).add(Aspect.METAL, 5).add(Aspect.MOTION, 5).add(Aspect.MECHANISM, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.PORTAL_SCROLL.get()), new AspectList().add(Aspect.MOTION, 10).add(Aspect.ELDRITCH, 5).add(Aspect.MAGIC, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LABEL_BLANK.get()), new AspectList().add(Aspect.MIND, 2).add(Aspect.SENSES, 1).add(Aspect.PLANT, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.LABEL_FILLED.get()), new AspectList().add(Aspect.MIND, 2).add(Aspect.SENSES, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.THAUMIUM_SHIELD.get()), new AspectList().add(Aspect.PROTECT, 20).add(Aspect.METAL, 10).add(Aspect.MAGIC, 10));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.VOID_SHIELD.get()), new AspectList().add(Aspect.PROTECT, 20).add(Aspect.METAL, 10).add(Aspect.VOID, 10));

        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHUNKS_BEEF.get()), new AspectList().add(Aspect.BEAST, 3).add(Aspect.LIFE, 3).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHUNKS_CHICKEN.get()), new AspectList().add(Aspect.BEAST, 3).add(Aspect.LIFE, 3).add(Aspect.AIR, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHUNKS_FISH.get()), new AspectList().add(Aspect.BEAST, 3).add(Aspect.LIFE, 3).add(Aspect.WATER, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHUNKS_MUTTON.get()), new AspectList().add(Aspect.BEAST, 3).add(Aspect.LIFE, 3).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHUNKS_PORK.get()), new AspectList().add(Aspect.BEAST, 3).add(Aspect.LIFE, 3).add(Aspect.EARTH, 3));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.CHUNKS_RABBIT.get()), new AspectList().add(Aspect.BEAST, 3).add(Aspect.LIFE, 3).add(Aspect.EARTH, 3));

        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.common.items.tainted.TaintedItems.CRIMSON_BLOOD.get()), new AspectList().add(Aspect.LIFE, 5).add(Aspect.AVERSION, 5).add(Aspect.ELDRITCH, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.common.items.tainted.TaintedItems.CRIMSON_PLATING.get()), new AspectList().add(Aspect.METAL, 10).add(Aspect.ELDRITCH, 5).add(Aspect.PROTECT, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.common.items.tainted.TaintedItems.HOLLOW_DAGGER.get()), new AspectList().add(Aspect.METAL, 5).add(Aspect.AVERSION, 10).add(Aspect.DEATH, 5));
    }

    /**
     * Vanilla equipment added in 26.4 that has no aspect-bearing tag and, for
     * the animal armour and the netherite spear, only smithing recipes (which
     * the aspect generator does not derive from). Values mirror the existing
     * horse-armour entries and the matching material aspects.
     */
    private static void registerNewVanillaEquipmentAspects() {
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COPPER_HORSE_ARMOR), new AspectList().add(Aspect.METAL, 10).add(Aspect.PROTECT, 10).add(Aspect.BEAST, 5).add(Aspect.EXCHANGE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHERITE_HORSE_ARMOR), new AspectList().add(Aspect.METAL, 20).add(Aspect.FIRE, 10).add(Aspect.VOID, 10).add(Aspect.PROTECT, 20).add(Aspect.BEAST, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.COPPER_NAUTILUS_ARMOR), new AspectList().add(Aspect.METAL, 10).add(Aspect.PROTECT, 10).add(Aspect.BEAST, 5).add(Aspect.WATER, 5).add(Aspect.EXCHANGE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.IRON_NAUTILUS_ARMOR), new AspectList().add(Aspect.METAL, 15).add(Aspect.PROTECT, 10).add(Aspect.BEAST, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.GOLDEN_NAUTILUS_ARMOR), new AspectList().add(Aspect.METAL, 10).add(Aspect.PROTECT, 15).add(Aspect.BEAST, 5).add(Aspect.DESIRE, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.DIAMOND_NAUTILUS_ARMOR), new AspectList().add(Aspect.CRYSTAL, 15).add(Aspect.PROTECT, 20).add(Aspect.BEAST, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHERITE_NAUTILUS_ARMOR), new AspectList().add(Aspect.METAL, 20).add(Aspect.FIRE, 10).add(Aspect.VOID, 10).add(Aspect.PROTECT, 20).add(Aspect.BEAST, 5).add(Aspect.WATER, 5));
        ArcaneresearchApi.registerObjectTag(new ItemStack(Items.NETHERITE_SPEAR), new AspectList().add(Aspect.METAL, 20).add(Aspect.FIRE, 10).add(Aspect.VOID, 10).add(Aspect.AVERSION, 20));
    }

    private static void registerSpawnEggs() {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            // The mod's own eggs were skipped when only the vanilla namespace
            // was allowed, leaving every arcaneresearch spawn egg aspect-less.
            if (id == null || !("minecraft".equals(id.getNamespace())
                    || "arcaneresearch".equals(id.getNamespace()))) {
                continue;
            }
            AspectList mob = AspectHelper.getEntityAspects(id);
            net.minecraft.world.item.Item eggItem = SpawnEggItem.byId(type)
                    .map(net.minecraft.core.Holder::value).orElse(null);
            if (mob == null || eggItem == null) {
                continue;
            }
            AspectList eggAspects = new AspectList();
            for (Aspect aspect : mob.getAspects()) {
                if (aspect != null) {
                    eggAspects.add(aspect, Math.max(1, mob.getAmount(aspect) / 4));
                }
            }
            ArcaneresearchApi.registerObjectTag(new ItemStack(eggItem), eggAspects);
        }
    }
}
