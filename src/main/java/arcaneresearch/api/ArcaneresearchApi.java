package arcaneresearch.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.EntityTagRules;
import arcaneresearch.api.crafting.CrucibleRecipe;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.crafting.IArcaneresearchRecipe;
import arcaneresearch.api.crafting.InfusionRecipe;
import arcaneresearch.api.crafting.Part;
import arcaneresearch.api.internal.CommonInternals;
import arcaneresearch.api.internal.DummyInternalMethodHandler;
import arcaneresearch.api.internal.IInternalMethodHandler;
import arcaneresearch.api.internal.WeightedRandomLoot;
import arcaneresearch.api.research.IScanEventHandler;
import net.minecraftforge.registries.ForgeRegistries;

public class ArcaneresearchApi {
    public static IInternalMethodHandler internalMethods = new DummyInternalMethodHandler();

    /**
     * A string-based registration waiting for tags to be bound.
     *
     * @param name item tag id
     * @param aspects aspects to apply
     * @param complex whether to merge instead of replace
     */
    private record PendingTag(String name, AspectList aspects, boolean complex) {
    }

    /** String tag registrations are deferred until Forge binds the item tags. */
    private static final List<PendingTag> PENDING_TAGS = new ArrayList<>();
    /**
     * Every tag registration ever queued, in order. Re-applied after a tag or
     * recipe reload so a reload really rebuilds the data-derived layer
     * instead of dropping it one-shot.
     */
    private static final List<PendingTag> RETAINED_TAGS = new ArrayList<>();

    public static void registerResearchLocation(ResourceLocation loc) {
        if (loc != null) {
            CommonInternals.jsonLocs.put(loc.toString(), loc);
        }
    }

    public static class SmeltBonus {
        public Object in;
        public ItemStack out;
        public float chance;

        public SmeltBonus(Object in, ItemStack out, float chance) {
            this.in = in;
            this.out = out;
            this.chance = chance;
        }
    }

    public static void addSmeltingBonus(Object in, ItemStack out, float chance) {
        if (in instanceof ItemStack || in instanceof String) {
            CommonInternals.smeltingBonus.add(new SmeltBonus(in, out, chance));
        }
    }

    public static void addSmeltingBonus(Object in, ItemStack out) {
        if (in instanceof ItemStack || in instanceof String) {
            CommonInternals.smeltingBonus.add(new SmeltBonus(in, out, 0.33f));
        }
    }

    public static Map<ResourceLocation, IArcaneresearchRecipe> getCraftingRecipes() {
        return CommonInternals.craftingRecipeCatalog;
    }

    public static Map<ResourceLocation, Object> getCraftingRecipesFake() {
        return CommonInternals.craftingRecipeCatalogFake;
    }

    public static void addFakeCraftingRecipe(ResourceLocation registry, Object recipe) {
        getCraftingRecipesFake().put(registry, recipe);
    }

    public static void addMultiblockRecipeToCatalog(ResourceLocation registry, BluePrint recipe) {
        getCraftingRecipes().put(registry, recipe);
    }

    public static class BluePrint implements IArcaneresearchRecipe {
        Part[][][] parts;
        String research;
        ItemStack displayStack;
        ItemStack[] ingredientList;
        private String group;

        public BluePrint(String research, Part[][][] parts, ItemStack... ingredientList) {
            this.parts = parts;
            this.research = research;
            this.ingredientList = ingredientList;
        }

        public BluePrint(String research, ItemStack display, Part[][][] parts, ItemStack... ingredientList) {
            this.parts = parts;
            this.research = research;
            this.displayStack = display;
            this.ingredientList = ingredientList;
        }

        public Part[][][] getParts() {
            return parts;
        }

        @Override
        public String getResearch() {
            return research;
        }

        public ItemStack[] getIngredientList() {
            return ingredientList;
        }

        public ItemStack getDisplayStack() {
            return displayStack;
        }

        public String getGroup() {
            return group;
        }

        public BluePrint setGroup(ResourceLocation loc) {
            group = loc.toString();
            return this;
        }
    }

    public static void addArcaneCraftingRecipe(ResourceLocation registry, IArcaneRecipe recipe) {
        getCraftingRecipes().put(registry, recipe);
    }

    public static void addInfusionCraftingRecipe(ResourceLocation registry, InfusionRecipe recipe) {
        getCraftingRecipes().put(registry, recipe);
    }

    public static InfusionRecipe getInfusionRecipe(ItemStack res) {
        for (Object r : getCraftingRecipes().values()) {
            if (r instanceof InfusionRecipe infusionRecipe) {
                if (infusionRecipe.getRecipeOutput() instanceof ItemStack output) {
                    if (ItemStack.isSameItem(output, res)) {
                        return infusionRecipe;
                    }
                }
            }
        }
        return null;
    }

    public static void addCrucibleRecipe(ResourceLocation registry, CrucibleRecipe recipe) {
        getCraftingRecipes().put(registry, recipe);
    }

    public static CrucibleRecipe getCrucibleRecipe(ItemStack stack) {
        for (Object r : getCraftingRecipes().values()) {
            if (r instanceof CrucibleRecipe crucibleRecipe) {
                if (ItemStack.isSameItem(crucibleRecipe.getRecipeOutput(), stack)) {
                    return crucibleRecipe;
                }
            }
        }
        return null;
    }

    public static CrucibleRecipe getCrucibleRecipeFromHash(int hash) {
        for (Object recipe : getCraftingRecipes().values()) {
            if (recipe instanceof CrucibleRecipe crucibleRecipe && crucibleRecipe.hash == hash) {
                return crucibleRecipe;
            }
        }
        return null;
    }

    public static boolean exists(ItemStack item) {
        if (item == null || item.isEmpty()) return false;
        return AspectHelper.getObjectAspects(item) != null;
    }

    public static void registerObjectTag(ItemStack item, AspectList aspects) {
        putOverride(item, aspects);
    }

    /** Registers aspects for one item, replacing any previous registration. */
    public static void putOverride(ItemStack item, AspectList aspects) {
        if (item == null || item.isEmpty()) return;
        AspectHelper.putOverride(item, aspects != null ? aspects : new AspectList());
    }

    /** Registers aspects for one item, adding to any previous registration. */
    public static void putMerge(ItemStack item, AspectList aspects) {
        if (item == null || item.isEmpty()) return;
        AspectHelper.putMerge(item, aspects != null ? aspects : new AspectList());
    }

    /**
     * Registers aspects for one item by its registry id. Unlike the
     * {@link String} overload this is a direct item registration, not a tag.
     *
     * @param itemId vanilla/mod item id
     * @param aspects aspects to register
     */
    public static void registerObjectTag(ResourceLocation itemId, AspectList aspects) {
        AspectHelper.registerObjectTag(itemId, aspects);
    }

    /**
     * Registers aspects for every item in a named item tag, deferring until tags
     * are bound if called during common setup.
     *
     * @param tagName item tag id
     * @param aspects aspects to register (copied)
     */
    public static void registerObjectTag(String tagName, AspectList aspects) {
        queueTag(tagName, aspects, false);
    }

    /**
     * Queues or immediately applies a tag registration.
     *
     * @param complex whether to merge with existing aspects instead of replacing
     */
    private static void queueTag(String tagName, AspectList aspects, boolean complex) {
        if (tagName == null || aspects == null) {
            return;
        }
        ResourceLocation tagLoc = ResourceLocation.tryParse(tagName);
        if (tagLoc == null) {
            arcaneresearch.Arcaneresearch.LOGGER.warn("Invalid aspect tag name: {}", tagName);
            return;
        }
        TagKey<Item> tagKey = ItemTags.create(tagLoc);
        PendingTag registration = new PendingTag(tagName, aspects.copy(), complex);
        if (!RETAINED_TAGS.contains(registration)) {
            RETAINED_TAGS.add(registration);
        }
        try {
            if (!ForgeRegistries.ITEMS.tags().getTag(tagKey).isBound()) {
                // Tags are bound after common setup; retry on TagsUpdatedEvent.
                PENDING_TAGS.add(new PendingTag(tagName, aspects.copy(), complex));
                return;
            }
        } catch (Exception e) {
            arcaneresearch.Arcaneresearch.LOGGER.warn("Cannot resolve aspect tag {}: {}", tagName, e.toString());
            return;
        }
        applyTag(tagName, tagKey, aspects, complex);
    }

    /** Applies a bound tag registration to every item it contains. */
    private static void applyTag(String tagName, TagKey<Item> tagKey, AspectList aspects, boolean complex) {
        try {
            for (Item item : ForgeRegistries.ITEMS.tags().getTag(tagKey)) {
                registerDerived(new ItemStack(item), aspects.copy(), complex);
            }
        } catch (Exception e) {
            arcaneresearch.Arcaneresearch.LOGGER.warn("Cannot apply aspect tag {}: {}", tagName, e.toString());
        }
    }

    /**
     * Writes a tag-derived registration into the reloadable layer: it is
     * dropped and rebuilt on the next tag/recipe reload.
     */
    private static void registerDerived(ItemStack item, AspectList aspects, boolean complex) {
        if (item == null || item.isEmpty()) {
            return;
        }
        AspectList incoming = aspects == null ? new AspectList() : aspects.copy();
        if (!complex) {
            AspectHelper.putDerivedOverride(item, incoming);
            return;
        }
        AspectList existing = AspectHelper.getObjectAspects(item);
        AspectList merged = existing == null ? incoming : existing.copy().merge(incoming);
        AspectHelper.putDerivedOverride(item, merged);
    }

    /**
     * Applies pending tag registrations whose tags are now bound. Tags that
     * still cannot be resolved stay pending for the next update instead of
     * being dropped.
     */
    public static void flushPendingTags() {
        if (PENDING_TAGS.isEmpty()) {
            return;
        }
        List<PendingTag> remaining = new ArrayList<>();
        for (PendingTag pending : PENDING_TAGS) {
            ResourceLocation loc = ResourceLocation.tryParse(pending.name());
            TagKey<Item> tagKey = loc == null ? null : ItemTags.create(loc);
            boolean bound = tagKey != null
                    && ForgeRegistries.ITEMS.tags().getTag(tagKey).isBound();
            if (!bound) {
                remaining.add(pending);
                continue;
            }
            applyTag(pending.name(), tagKey, pending.aspects(), pending.complex());
        }
        PENDING_TAGS.clear();
        PENDING_TAGS.addAll(remaining);
    }

    /**
     * Rebuilds every data-derived aspect layer after a tag or recipe reload:
     * drops derived entries, re-applies the retained tag registrations,
     * rebuilds the recipe output index and publishes one generation bump.
     * The code-defined aspect registry is never cleared.
     */
    public static void reloadAspectTags() {
        AspectHelper.beginBatch();
        try {
            arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager.invalidateCaches();
            AspectHelper.clearDerivedTags();
            for (PendingTag retained : RETAINED_TAGS) {
                ResourceLocation loc = ResourceLocation.tryParse(retained.name());
                if (loc != null && ForgeRegistries.ITEMS.tags().getTag(ItemTags.create(loc)).isBound()) {
                    applyTag(retained.name(), ItemTags.create(loc), retained.aspects(), retained.complex());
                }
            }
            // A pending registration whose tag is now bound was just applied;
            // keep only the tags that still cannot resolve.
            PENDING_TAGS.removeIf(pending -> {
                ResourceLocation loc = ResourceLocation.tryParse(pending.name());
                return loc != null && ForgeRegistries.ITEMS.tags().getTag(ItemTags.create(loc)).isBound();
            });
        } finally {
            AspectHelper.endBatch();
        }
    }

    public static void registerComplexObjectTag(ItemStack item, AspectList aspects) {
        if (item == null || item.isEmpty()) return;
        AspectList incoming = aspects == null ? new AspectList() : aspects.copy();
        AspectList existing = AspectHelper.getObjectAspects(item);
        if (existing == null || existing.size() == 0) {
            registerObjectTag(item, incoming);
            return;
        }
        AspectList merged = existing.copy(); // do not mutate cached AspectList
        for (var tag : incoming.getAspects()) {
            merged.merge(tag, incoming.getAmount(tag));
        }
        registerObjectTag(item, merged);
    }

    public static void registerComplexObjectTag(String tagName, AspectList aspects) {
        queueTag(tagName, aspects, true);
    }

    /** One NBT field that an entity must have for a variant registration. */
    public static class EntityTagsNBT {
        /** NBT field name. */
        public String name;
        /** Expected field value. */
        public Object value;

        /**
         * @param name NBT field name
         * @param value expected field value
         */
        public EntityTagsNBT(String name, Object value) {
            this.name = name;
            this.value = value;
        }
    }

    /** One entity aspect registration, optionally limited by NBT conditions. */
    public static class EntityTags {
        /** Entity registry id. */
        public String entityName;
        /** Required NBT fields; empty for the base registration. */
        public EntityTagsNBT[] nbts;
        /** Aspects to assign. */
        public AspectList aspects;

        /**
         * @param entityName entity registry id
         * @param aspects aspects to assign
         * @param nbts optional NBT conditions
         */
        public EntityTags(String entityName, AspectList aspects, EntityTagsNBT... nbts) {
            this.entityName = entityName;
            this.nbts = nbts;
            this.aspects = aspects;
        }
    }

    /**
     * Registers aspects for an entity, optionally only when NBT fields match.
     *
     * @param entityName entity registry id
     * @param aspects aspects to assign
     * @param nbt optional NBT conditions for a variant
     */
    public static void registerEntityTag(String entityName, AspectList aspects, EntityTagsNBT... nbt) {
        ResourceLocation id = entityName == null ? null : ResourceLocation.tryParse(entityName);
        if (id == null) {
            arcaneresearch.Arcaneresearch.LOGGER.warn(
                    "Cannot resolve entity id '{}'; aspect registration skipped", entityName);
            return;
        }
        if (aspects == null) {
            arcaneresearch.Arcaneresearch.LOGGER.warn(
                    "No aspects for entity id '{}'; aspect registration skipped", entityName);
            return;
        }
        CommonInternals.scanEntities.add(new EntityTags(entityName, aspects, nbt));
        AspectHelper.registerEntityTag(id, aspects);
        if (nbt != null && nbt.length > 0) {
            List<EntityTagRules.Condition> conditions = new ArrayList<>();
            for (EntityTagsNBT condition : nbt) {
                conditions.add(new EntityTagRules.Condition(condition.name, condition.value));
            }
            AspectHelper.registerEntityVariant(id, conditions, aspects);
        }
    }

    public static final List<IScanEventHandler> scanEventhandlers = new ArrayList<>();

    public static void registerScanEventHandler(IScanEventHandler handler) {
        if (handler != null && !scanEventhandlers.contains(handler)) {
            scanEventhandlers.add(handler);
        }
    }

    public static void addWarpToItem(ItemStack craftresult, int amount) {
        if (craftresult == null || craftresult.isEmpty()) return;
        CommonInternals.warpMap.put(
                Arrays.asList(craftresult.getItem(), craftresult.getDamageValue()),
                amount
        );
    }

    public static int getWarp(ItemStack in) {
        if (in == null || in.isEmpty()) return 0;
        Integer warp = CommonInternals.warpMap.get(
                Arrays.asList(in.getItem(), in.getDamageValue())
        );
        return warp != null ? warp : 0;
    }

    public static void addLootBagItem(ItemStack item, int weight, int... bagTypes) {
        if (item == null || item.isEmpty()) return;
        if (bagTypes == null || bagTypes.length == 0) {
            WeightedRandomLoot.lootBagCommon.add(new WeightedRandomLoot(item, weight));
            return;
        }
        Set<Integer> seen = new HashSet<>();
        for (int rarity : bagTypes) {
            if (!seen.add(rarity)) {
                continue; // do not weight the same bag type twice
            }
            switch (rarity) {
                case 0 -> WeightedRandomLoot.lootBagCommon.add(new WeightedRandomLoot(item, weight));
                case 1 -> WeightedRandomLoot.lootBagUncommon.add(new WeightedRandomLoot(item, weight));
                case 2 -> WeightedRandomLoot.lootBagRare.add(new WeightedRandomLoot(item, weight));
                default -> arcaneresearch.Arcaneresearch.LOGGER.warn(
                        "Unknown loot bag type {} for {}; entry skipped", rarity, item);
            }
        }
    }

    public static void registerSeed(Block block, ItemStack seed) {
        if (block == null || seed == null) return;
        CommonInternals.seedList.put(block.getDescriptionId(), seed.copy());
    }

    @Nullable
    public static ItemStack getSeed(Block block) {
        if (block == null) return null;
        ItemStack seed = CommonInternals.seedList.get(block.getDescriptionId());
        return seed == null ? null : seed.copy();
    }
}
