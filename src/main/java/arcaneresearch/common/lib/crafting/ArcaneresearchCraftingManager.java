package arcaneresearch.common.lib.crafting;
import net.minecraft.core.registries.Registries;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.crafting.IArcaneWorkbench;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.init.ModRecipeTypes;

import java.util.List;

public class ArcaneresearchCraftingManager {
    public static final int ASPECT_CAP = 500;
    private static final List<InfusionRecipeType> dynamicInfusionRecipes = new java.util.ArrayList<>();

    public static void registerDynamicInfusionRecipe(InfusionRecipeType recipe) {
        dynamicInfusionRecipes.add(recipe);
    }

    public static void registerDynamicRecipes() {
        dynamicInfusionRecipes.clear();
        dynamicInfusionRecipes.add(new InfusionRunicAugmentRecipe());
    }

    public static IArcaneRecipe findMatchingArcaneRecipe(CraftingContainer matrix, Player player) {
        if (player == null || matrix == null) {
            return null;
        }
        if (!(matrix instanceof IArcaneWorkbench workbench)) {
            return null;
        }
        Level level = player.level();
        java.util.List<ArcaneCandidate> candidates = new java.util.ArrayList<>();
        net.minecraft.world.item.crafting.RecipeManager manager = recipeManager(level);
        if (manager != null) {
            for (net.minecraft.world.item.crafting.RecipeHolder<?> holder :
                    manager.recipeMap().byType(ModRecipeTypes.ARCANE_WORKBENCH.get())) {
                if (holder.value() instanceof IArcaneRecipe arcaneRecipe) {
                    candidates.add(new ArcaneCandidate(holder.id().identifier(), arcaneRecipe));
                }
            }
        } else {
            for (java.util.Map.Entry<Identifier, Object> entry :
                    arcaneresearch.api.internal.CommonInternals.craftingRecipeCatalogFake.entrySet()) {
                if (entry.getValue() instanceof IArcaneRecipe arcaneRecipe) {
                    candidates.add(new ArcaneCandidate(entry.getKey(), arcaneRecipe));
                }
            }
        }
        for (ArcaneCandidate candidate : candidates) {
            IArcaneRecipe arcaneRecipe = candidate.recipe();
            if (arcaneRecipe.matches(workbench, level)) {
                if (arcaneRecipe.getResearch() != null && arcaneRecipe.getResearch().isEmpty()
                        && isWandGatedRecipe(candidate.id())
                        && !ArcaneWandDynamicRecipe.hasWandAccess(player)) {
                    continue;
                }
                String research = arcaneRecipe.getResearch();
                if (research != null && !research.isEmpty()) {
                    if (!ArcaneresearchCapabilities.isResearchKnown(player, research)) {
                        continue;
                    }
                }
                return arcaneRecipe;
            }
        }
        IArcaneRecipe wandRecipe = ArcaneWandDynamicRecipe.match(matrix, player);
        if (wandRecipe != null) {
            return wandRecipe;
        }
        return null;
    }

    @javax.annotation.Nullable
    private static net.minecraft.world.item.crafting.RecipeManager recipeManager(Level level) {
        return level == null || level.getServer() == null ? null : level.getServer().getRecipeManager();
    }

    private record ArcaneCandidate(Identifier id, IArcaneRecipe recipe) {
    }

    private static boolean isWandGatedRecipe(Identifier id) {
        if (id == null || !"arcaneresearch".equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        return path.startsWith("wand_cap_") || path.equals("wand_wood_iron");
    }

    public static ItemStack findMatchingArcaneRecipeResult(CraftingContainer matrix, Player player) {
        IArcaneRecipe recipe = findMatchingArcaneRecipe(matrix, player);
        if (recipe != null && matrix instanceof IArcaneWorkbench workbench) {
            return recipe.assemble(workbench);
        }
        return ItemStack.EMPTY;
    }

    public static AspectList findMatchingArcaneRecipeCrystals(CraftingContainer matrix, Player player) {
        IArcaneRecipe recipe = findMatchingArcaneRecipe(matrix, player);
        return recipe != null ? recipe.getCrystals() : null;
    }

    public static int findMatchingArcaneRecipeVis(CraftingContainer matrix, Player player) {
        IArcaneRecipe recipe = findMatchingArcaneRecipe(matrix, player);
        return recipe != null ? recipe.getVis() : 0;
    }





    public static CrucibleMatch findMatchingCrucibleRecipe(AspectList crucibleAspects,
                                                           ItemStack catalyst,
                                                           Player player,
                                                           Level level) {
        if (catalyst.isEmpty() || level == null || player == null) {
            return null;
        }
        ItemStack single = catalyst.copy();
        single.setCount(1);

        CrucibleMatch best = null;
        int highest = 0;

        net.minecraft.world.item.crafting.RecipeManager manager = recipeManager(level);
        if (manager != null) {
            for (CrucibleRecipeType crucibleRecipe : manager.recipeMap()
                    .byType(ModRecipeTypes.CRUCIBLE.get()).stream()
                    .map(net.minecraft.world.item.crafting.RecipeHolder::value).toList()) {
                if (crucibleRecipe.getAspects() != null
                        && knowsRecipe(player, crucibleRecipe.getResearch())
                        && crucibleRecipe.matchesCrucible(crucibleAspects, single)) {
                    CrucibleMatch match = CrucibleMatch.of(crucibleRecipe);
                    if (match.visSize() > highest) {
                        highest = match.visSize();
                        best = match;
                    }
                }
            }
        }


        for (Object recipe : arcaneresearch.api.ArcaneresearchApi.getCraftingRecipes().values()) {
            if (recipe instanceof arcaneresearch.api.crafting.CrucibleRecipe legacy
                    && legacy.getAspects() != null
                    && knowsRecipe(player, legacy.getResearch())
                    && legacy.matches(crucibleAspects, single)) {
                CrucibleMatch match = CrucibleMatch.of(legacy);
                if (match.visSize() > highest) {
                    highest = match.visSize();
                    best = match;
                }
            }
        }
        return best;
    }

    private static boolean knowsRecipe(Player player, String research) {
        return research == null || research.isEmpty()
                || arcaneresearch.api.capabilities.ArcaneresearchCapabilities
                        .knowsResearchStrict(player, research);
    }

    public static List<CrucibleRecipeType> findCrucibleRecipesForCatalyst(ItemStack catalyst, Level level) {
        net.minecraft.world.item.crafting.RecipeManager manager = recipeManager(level);
        if (manager == null) {
            return List.of();
        }
        return manager.recipeMap().byType(ModRecipeTypes.CRUCIBLE.get())
                .stream()
                .map(net.minecraft.world.item.crafting.RecipeHolder::value)
                .filter(recipe -> recipe.catalystMatches(catalyst))
                .toList();
    }

    private static int bridgedCrucibleFingerprint = 0;
    private static final java.util.Set<net.minecraft.resources.Identifier> bridgedCrucibleKeys =
            new java.util.HashSet<>();
     
    private static volatile int catalogVersion = 0;

     
    public static int catalogVersion() {
        return catalogVersion;
    }

    public static synchronized void ensureCrucibleBridge(@javax.annotation.Nullable Level level) {
        if (level == null) return;
        // The 26.4 recipe object does not know its own id: it lives in the
        // RecipeHolder (server) or in the synchronized catalogue key (client).
        // Keep the id next to the recipe so the legacy catalogue can be keyed
        // exactly like the datapack.
        java.util.List<java.util.Map.Entry<net.minecraft.resources.Identifier, CrucibleRecipeType>> datapack;
        try {
            net.minecraft.world.item.crafting.RecipeManager manager = recipeManager(level);
            if (manager != null) {
                java.util.List<java.util.Map.Entry<net.minecraft.resources.Identifier, CrucibleRecipeType>> entries =
                        new java.util.ArrayList<>();
                for (net.minecraft.world.item.crafting.RecipeHolder<CrucibleRecipeType> holder :
                        manager.recipeMap().byType(ModRecipeTypes.CRUCIBLE.get())) {
                    net.minecraft.resources.Identifier id = holder.id().identifier();
                    holder.value().setId(id);
                    entries.add(java.util.Map.entry(id, holder.value()));
                }
                datapack = entries;
            } else {
                java.util.List<java.util.Map.Entry<net.minecraft.resources.Identifier, CrucibleRecipeType>> entries =
                        new java.util.ArrayList<>();
                for (java.util.Map.Entry<net.minecraft.resources.Identifier, Object> entry :
                        arcaneresearch.api.internal.CommonInternals.craftingRecipeCatalogFake.entrySet()) {
                    if (entry.getValue() instanceof CrucibleRecipeType type) {
                        type.setId(entry.getKey());
                        entries.add(java.util.Map.entry(entry.getKey(), type));
                    }
                }
                datapack = entries;
            }
        } catch (Exception e) {
            return;
        }

        // An empty map can mean "client payload not received yet", so the
        // shared catalogue must not be wiped here.
        if (datapack.isEmpty()) return;

        int fingerprint = arcaneresearch.common.tiles.crafting.ThaumatoriumRules.recipeFingerprint(
                datapack.stream()
                        .map(entry -> entry.getKey() + "|" + entry.getValue().getResultItem()
                                + "|" + entry.getValue().getAspects()
                                + "|" + catalystFingerprint(entry.getValue()))
                        .map(String::hashCode)
                        .toList());
        if (fingerprint == bridgedCrucibleFingerprint && !bridgedCrucibleKeys.isEmpty()) {
            return;
        }
        java.util.Map<net.minecraft.resources.Identifier, arcaneresearch.api.crafting.IArcaneresearchRecipe> converted =
                new java.util.HashMap<>();
        for (java.util.Map.Entry<net.minecraft.resources.Identifier, CrucibleRecipeType> entry : datapack) {
            CrucibleRecipeType type = entry.getValue();
            try {
                if (type.getResultItem().isEmpty() || type.getCatalyst() == null) continue;
                AspectList aspects = type.getAspects() != null ? type.getAspects().copy() : new AspectList();
                arcaneresearch.api.crafting.CrucibleRecipe recipe = new arcaneresearch.api.crafting.CrucibleRecipe(
                        type.getResearch() != null ? type.getResearch() : "",
                        type.getResultItem().copy(),
                        type.getCatalyst(),
                        aspects);
                recipe.setGroup(type.getGroup() != null ? type.getGroup() : "");
                converted.put(entry.getKey(), recipe);
            } catch (Exception e) {
                arcaneresearch.Arcaneresearch.LOGGER.warn("Skipping invalid crucible recipe {}: {}",
                        entry.getKey(), e.toString());
            }
        }
        java.util.Map<net.minecraft.resources.Identifier, arcaneresearch.api.crafting.IArcaneresearchRecipe> catalog =
                arcaneresearch.api.ArcaneresearchApi.getCraftingRecipes();
        synchronized (catalog) {
            for (net.minecraft.resources.Identifier key : bridgedCrucibleKeys) {
                catalog.remove(key);
            }
            bridgedCrucibleKeys.clear();
            catalog.putAll(converted);
            bridgedCrucibleKeys.addAll(converted.keySet());
            bridgedCrucibleFingerprint = fingerprint;
            catalogVersion++;
        }
    }

    /**
     * Stable description of a catalyst for the catalogue fingerprint. Only
     * registry ids and explicit aspect tags are used: object identity would
     * differ between the server and the client and rebuild the catalogue every
     * tick.
     */
    private static String catalystFingerprint(CrucibleRecipeType type) {
        net.minecraft.world.item.crafting.Ingredient catalyst = type.getCatalyst();
        if (catalyst == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder();
        catalyst.items().forEach(holder -> sb
                .append(holder.unwrapKey().map(key -> key.identifier().toString()).orElse("?"))
                .append(','));
        net.neoforged.neoforge.common.crafting.ICustomIngredient custom = catalyst.getCustomIngredient();
        if (custom instanceof CrystalAspectIngredient crystal) {
            sb.append("crystal:").append(crystal.getAspect());
        } else if (custom instanceof InfusedGrainIngredient grain) {
            sb.append("grain:").append(grain.getAspect());
        } else if (custom != null) {
            sb.append(custom.getClass().getName());
        }
        return sb.toString();
    }

    public static InfusionRecipeType findMatchingInfusionRecipe(List<ItemStack> pedestalItems,
                                                                ItemStack centralItem,
                                                                Player player,
                                                                Level level) {
        if (centralItem.isEmpty() || level == null || player == null) {
            return null;
        }
        for (InfusionRecipeType infusionRecipe : dynamicInfusionRecipes) {
            if (infusionRecipe.matchesInfusion(pedestalItems, centralItem, level, player)) {
                return infusionRecipe;
            }
        }
        net.minecraft.world.item.crafting.RecipeManager manager = recipeManager(level);
        if (manager != null) {
            for (InfusionRecipeType infusionRecipe : manager.recipeMap()
                    .byType(ModRecipeTypes.INFUSION.get()).stream()
                    .map(net.minecraft.world.item.crafting.RecipeHolder::value).toList()) {
                if (infusionRecipe.matchesInfusion(pedestalItems, centralItem, level, player)) {
                    return infusionRecipe;
                }
            }
        }
        try {
            for (java.util.Map.Entry<net.minecraft.resources.Identifier,
                    arcaneresearch.api.crafting.IArcaneresearchRecipe> entry :
                    arcaneresearch.api.ArcaneresearchApi.getCraftingRecipes().entrySet()) {
                if (entry.getValue() instanceof arcaneresearch.api.crafting.InfusionRecipe legacy) {
                    LegacyInfusionRecipeAdapter adapter =
                            new LegacyInfusionRecipeAdapter(entry.getKey(), legacy);
                    if (adapter.matchesInfusion(pedestalItems, centralItem, level, player)) {
                        return adapter;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

     
    public static final int OBJECT_ASPECT_CAP = 10;

     
    private record RecipeCandidate(net.minecraft.world.item.crafting.Recipe<?> recipe, ItemStack output) {
    }







    private static volatile java.util.Map<net.minecraft.world.item.Item,
            java.util.List<RecipeCandidate>> recipeOutputIndex;

     
    public static synchronized void invalidateCaches() {
        recipeOutputIndex = null;
    }

     
    public static AspectList getObjectTags(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new AspectList();
        }


        if (isPlainKnownStack(stack)) {
            AspectList known = AspectHelper.getObjectAspects(stack);
            if (known != null) {
                return AspectHelper.capAndCull(known, ASPECT_CAP, OBJECT_ASPECT_CAP);
            }
        }
        return getObjectTags(stack, new java.util.LinkedHashSet<>());
    }










    @Deprecated
    public static AspectList getObjectTags(ItemStack stack, java.util.ArrayList<String> history) {
        return getObjectTags(stack, history == null
                ? new java.util.LinkedHashSet<>()
                : new java.util.LinkedHashSet<>(history));
    }

     
    public static AspectList getObjectTags(ItemStack stack, java.util.Set<String> history) {
        if (stack == null || stack.isEmpty()) {
            return new AspectList();
        }
        if (history == null) {
            history = new java.util.LinkedHashSet<>();
        }
        AspectList aspects = AspectHelper.getObjectAspects(stack);
        if (stack.getItem() instanceof IEssentiaContainerItem container) {
            aspects = AspectTagRules.containerAspects(aspects, container.getAspects(stack),
                    container.ignoreContainedAspects());
        }
        if (aspects == null) {
            aspects = generateTags(stack, history);
        }
        aspects = getBonusTags(stack, aspects);
        return AspectHelper.cullTags(capAspects(aspects, ASPECT_CAP), OBJECT_ASPECT_CAP);
    }

    private static boolean isPlainKnownStack(ItemStack stack) {
        // The fast path is only valid when the aspect lookup key is the bare
        // item id, i.e. the stack has no component patch at all. Checking only
        // CUSTOM_DATA would treat a potion or enchanted book as "plain" while
        // its lookup key is the full patch.
        if (!stack.getComponentsPatch().isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof IEssentiaContainerItem) {
            return false;
        }
        return !hasBonusTags(stack);
    }

     
    private static boolean hasBonusTags(ItemStack stack) {
        net.minecraft.world.item.Item item = stack.getItem();
        if (stack.has(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS)) return true;
        if (item instanceof net.minecraft.world.item.BowItem) return true;
        if (stack.has(net.minecraft.core.component.DataComponents.TOOL)) return true;
        if (stack.has(net.minecraft.core.component.DataComponents.FOOD)) return true;
        if (!net.minecraft.world.item.enchantment.EnchantmentHelper
                .getEnchantmentsForCrafting(stack).isEmpty()) return true;
        return false;
    }

    public static void registerObjectAspects(ItemStack stack, AspectList aspects) {
        if (stack != null && !stack.isEmpty() && aspects != null) {
            AspectHelper.registerObjectTag(stack, aspects);
        }
    }








    public static AspectList generateTags(ItemStack stack) {
        AspectList tags = generateTags(stack, new java.util.LinkedHashSet<>());
        if (tags == null && stack != null && !stack.isEmpty()) {


            AspectList empty = new AspectList();
            ArcaneresearchApi.registerObjectTag(stack, empty);
            return empty;
        }
        return tags;
    }

    @Deprecated
    public static AspectList generateTags(ItemStack stack, java.util.ArrayList<String> history) {
        return generateTags(stack, history == null
                ? new java.util.LinkedHashSet<>()
                : new java.util.LinkedHashSet<>(history));
    }

    public static AspectList generateTags(ItemStack stack, java.util.Set<String> history) {
        if (history == null) {
            history = new java.util.LinkedHashSet<>();
        }
        if (stack == null || stack.isEmpty()) {
            return new AspectList();
        }
        ItemStack sc = stack.copy();
        sc.setCount(1);
        if (arcaneresearch.api.ArcaneresearchApi.exists(sc)) {
            AspectList known = AspectHelper.getObjectAspects(sc);
            if (known != null) {
                return known;
            }
        }
        // Registry-dependent components cannot be encoded with plain NbtOps;
        // keep the recursion guard stack-specific by appending the component
        // patch instead of collapsing to "count item".
        String ss = ItemStack.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, sc)
                .result().map(Object::toString)
                .orElseGet(() -> sc + "|" + sc.getComponentsPatch());
        if (history.contains(ss)) {
            return null;
        }
        history.add(ss);
        if (history.size() < 100) {
            AspectList ret = generateTagsFromRecipes(sc, history);
            if (ret == null) {
                return null;
            }
            ret = capAspects(ret, ASPECT_CAP);
            arcaneresearch.api.ArcaneresearchApi.registerObjectTag(stack, ret);
            return ret;
        }
        return null;
    }

    private static AspectList generateTagsFromCrucibleRecipes(ItemStack stack,
                                                              java.util.Set<String> history) {
        arcaneresearch.api.crafting.CrucibleRecipe cr =
                arcaneresearch.api.ArcaneresearchApi.getCrucibleRecipe(stack);
        if (cr == null) {
            return null;
        }
        AspectList ot = cr.getAspects().copy();
        int ss = Math.max(1, cr.getRecipeOutput().getCount());
        ItemStack[] matches = cr.getCatalyst().items()
                .map(holder -> new ItemStack(holder.value())).toArray(ItemStack[]::new);
        ItemStack cat = matches.length > 0 ? matches[0] : ItemStack.EMPTY;
        if (cat == null || cat.isEmpty()) {
            return null;
        }
        AspectList ot2 = getObjectTags(cat, history);
        AspectList out = new AspectList();
        if (ot2 != null && ot2.size() > 0) {
            for (Aspect tt : ot2.getAspects()) {
                out.add(tt, ot2.getAmount(tt));
            }
        }
        for (Aspect tt : ot.getAspects()) {
            int amt = (int) (Math.sqrt(ot.getAmount(tt)) / ss);
            out.add(tt, amt);
        }
        for (Aspect as : out.getAspects()) {
            if (out.getAmount(as) <= 0) {
                out.remove(as);
            }
        }
        return out;
    }

    private static AspectList generateTagsFromInfusionRecipes(ItemStack stack,
                                                              java.util.Set<String> history) {
        arcaneresearch.api.crafting.InfusionRecipe cr =
                arcaneresearch.api.ArcaneresearchApi.getInfusionRecipe(stack);
        if (cr != null && cr.getRecipeOutput() instanceof ItemStack output) {
            AspectList ot = cr.getAspects().copy();
            NonNullList<Ingredient> ingredients = NonNullList.create();
            ingredients.add(cr.getRecipeInput());
            ingredients.addAll(cr.getComponents());
            AspectList out = new AspectList();
            AspectList ot2 = getAspectsFromIngredients(ingredients, output, history);
            for (Aspect tt : ot2.getAspects()) {
                out.add(tt, ot2.getAmount(tt));
            }
            for (Aspect tt : ot.getAspects()) {
                int amt = (int) (Math.sqrt(ot.getAmount(tt)) / Math.max(1, output.getCount()));
                out.add(tt, amt);
            }
            for (Aspect as : out.getAspects()) {
                if (out.getAmount(as) <= 0) {
                    out.remove(as);
                }
            }
            return out;
        }
        return null;
    }

     
    private static synchronized java.util.Map<net.minecraft.world.item.Item,
            java.util.List<RecipeCandidate>> recipeOutputIndex(Level level) {
        java.util.Map<net.minecraft.world.item.Item, java.util.List<RecipeCandidate>> current = recipeOutputIndex;
        if (current != null) {
            return current;
        }
        java.util.Map<net.minecraft.world.item.Item, java.util.List<RecipeCandidate>> built = new java.util.HashMap<>();
        net.minecraft.world.item.crafting.RecipeManager manager = recipeManager(level);
        if (manager == null) {
            return built;
        }
        for (net.minecraft.world.item.crafting.RecipeHolder<?> holder : manager.getRecipes()) {
            net.minecraft.world.item.crafting.Recipe<?> recipe = holder.value();
            ItemStack output;
            if (recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting) {
                try {
                    output = crafting.assemble(net.minecraft.world.item.crafting.CraftingInput.of(3, 3,
                            java.util.Collections.nCopies(9, ItemStack.EMPTY)));
                } catch (RuntimeException e) {
                    continue;
                }
            } else if (recipe instanceof ShapedArcaneRecipe arcane) {
                output = arcane.getResultItem();
            } else if (recipe instanceof ShapelessArcaneRecipe arcane) {
                output = arcane.getResultItem();
            } else {
                continue;
            }
            if (output == null || output.isEmpty()) {
                continue;
            }
            built.computeIfAbsent(output.getItem(), k -> new java.util.ArrayList<>())
                    .add(new RecipeCandidate(recipe, output));
        }
        recipeOutputIndex = built;
        return built;
    }

    private static AspectList generateTagsFromCraftingRecipes(ItemStack stack,
                                                              java.util.Set<String> history) {
        Level level = craftingLevel();
        if (level == null) {
            return null;
        }
        AspectList ret = null;
        int value = Integer.MAX_VALUE;

        java.util.List<RecipeCandidate> candidates =
                recipeOutputIndex(level).getOrDefault(stack.getItem(), java.util.List.of());
        for (RecipeCandidate candidate : candidates) {
            net.minecraft.world.item.crafting.Recipe<?> recipe = candidate.recipe();
            ItemStack output = candidate.output();
            NonNullList<Ingredient> ingredients = NonNullList.create();
            int vis = 0;
            if (recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting) {
                ingredients.addAll(crafting.placementInfo().ingredients());
            } else if (recipe instanceof ShapedArcaneRecipe arcane) {
                ingredients.addAll(arcane.getIngredients());
                vis = arcane.getVis();
            } else if (recipe instanceof ShapelessArcaneRecipe arcane) {
                ingredients.addAll(arcane.getIngredients());
                vis = arcane.getVis();
            } else {
                continue;
            }
            if (output == null || output.isEmpty() || output.getItem() != stack.getItem()) {
                continue;
            }
            AspectList ph = new AspectList();
            try {
                ph = getAspectsFromIngredients(ingredients, output, history);
                if (vis > 0) {
                    ph.add(Aspect.MAGIC,
                            (int) (Math.sqrt(1 + vis / 2.0) / (float) Math.max(1, output.getCount())));
                }
                for (Aspect as : ph.getAspects()) {
                    if (ph.getAmount(as) <= 0) {
                        ph.remove(as);
                    }
                }
                if (ph.visSize() >= value || ph.visSize() <= 0) {
                    continue;
                }
                ret = ph;
                value = ph.visSize();
            } catch (Exception ignored) {
            }
        }
        return ret;
    }

    private static AspectList getAspectsFromIngredients(NonNullList<Ingredient> ingredients,
                                                        ItemStack recipeOut,
                                                        java.util.Set<String> history) {
        AspectList out = new AspectList();
        AspectList mid = new AspectList();
        NonNullList<ItemStack> remainders = NonNullList.create();
        for (Ingredient ingredient : ingredients) {
            ItemStack[] stacks = ingredient.items()
                    .map(holder -> new ItemStack(holder.value())).toArray(ItemStack[]::new);
            if (stacks.length <= 0) {
                continue;
            }
            var remainderTemplate = stacks[0].getCraftingRemainder();
            ItemStack remainder = remainderTemplate == null ? ItemStack.EMPTY : remainderTemplate.create();
            if (!remainder.isEmpty()) {
                remainders.add(remainder);
            }
            AspectList obj = getObjectTags(stacks[0], history);
            if (obj == null) {
                continue;
            }
            for (Aspect as : obj.getAspects()) {
                if (as != null) {
                    mid.add(as, obj.getAmount(as));
                }
            }
        }
        for (ItemStack remainder : remainders) {
            if (!remainder.isEmpty()) {
                AspectList obj = getObjectTags(remainder, history);
                if (obj == null) {
                    continue;
                }
                for (Aspect as : obj.getAspects()) {
                    mid.reduce(as, obj.getAmount(as));
                }
            }
        }
        for (Aspect as : mid.getAspects()) {
            if (as != null) {
                float v = mid.getAmount(as) * 0.75f / Math.max(1, recipeOut.getCount());
                if (v < 1.0f && v > 0.75f) {
                    v = 1.0f;
                }
                out.add(as, (int) v);
            }
        }
        for (Aspect as : out.getAspects()) {
            if (out.getAmount(as) <= 0) {
                out.remove(as);
            }
        }
        return out;
    }

    private static AspectList generateTagsFromRecipes(ItemStack stack,
                                                      java.util.Set<String> history) {
        AspectList ret = generateTagsFromCrucibleRecipes(stack, history);
        if (ret != null) {
            return ret;
        }
        ret = generateTagsFromInfusionRecipes(stack, history);
        if (ret != null) {
            return ret;
        }
        ret = generateTagsFromCraftingRecipes(stack, history);


        return ret;
    }

    private static Level craftingLevel() {
        try {
            net.minecraft.server.MinecraftServer server =
                    net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                return server.getLevel(Level.OVERWORLD);
            }
        } catch (Exception ignored) {
        }
        return null;
    }









    private static AspectList getBonusTags(ItemStack stack, AspectList sourceTags) {
        AspectList result = new AspectList();
        if (stack == null || stack.isEmpty()) {
            return result;
        }
        if (sourceTags != null) {
            for (Aspect aspect : sourceTags.getAspects()) {
                if (aspect != null) {
                    result.add(aspect, sourceTags.getAmount(aspect));
                }
            }
        }
        net.minecraft.world.item.Item item = stack.getItem();
        net.minecraft.world.item.component.ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
        net.minecraft.world.item.component.Tool tool =
                stack.get(net.minecraft.core.component.DataComponents.TOOL);
        net.minecraft.world.item.equipment.Equippable equippable =
                stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        if (equippable != null
                && equippable.slot().getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR) {
            int defense = (int) modifiers.compute(
                    net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, 0.0, equippable.slot());
            if (defense > 0) {
                result.merge(Aspect.PROTECT, defense * 4);
            }
        }
        boolean sword = isSword(stack, tool);
        if (sword) {
            double damage = modifiers.compute(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 0.0,
                    net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            if (damage > 0) {
                result.merge(Aspect.AVERSION, (int) (damage * 4));
            }
        }
        if (item instanceof net.minecraft.world.item.BowItem) {
            result.merge(Aspect.AVERSION, 10);
            result.merge(Aspect.FLIGHT, 5);
        }
        int tierLevel = toolTierLevel(stack, tool, sword);
        if (tierLevel >= 0) {
            result.merge(Aspect.TOOL, (tierLevel + 1) * 4);
        }
        var enchantments = net.minecraft.world.item.enchantment.EnchantmentHelper
                .getEnchantmentsForCrafting(stack);
        int magic = 0;
        for (var entry : enchantments.entrySet()) {
            String id = entry.getKey().unwrapKey()
                    .map(key -> key.identifier().toString()).orElse("");
            EnchantmentAspectRules.Contribution contribution = EnchantmentAspectRules.contribution(
                    id, entry.getIntValue(), rarityBonus(id));
            for (Aspect aspect : contribution.aspects().getAspects()) {
                result.merge(aspect, contribution.aspects().getAmount(aspect));
            }
            magic += contribution.magic();
        }
        if (magic > 0) {
            result.merge(Aspect.MAGIC, magic);
        }
        var food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
        if (food != null) {
            result.merge(Aspect.LIFE, food.nutrition());
            // 1.20.1 compared the saturation *modifier*; 26.4 stores the
            // derived saturation value (nutrition * modifier * 2).
            float saturationModifier = food.nutrition() > 0
                    ? food.saturation() / (food.nutrition() * 2.0f) : 0.0f;
            if (saturationModifier > 0.5f) {
                result.merge(Aspect.DESIRE, 2);
            }
        }
        return result;
    }

    private static boolean isSword(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.item.component.Tool tool) {
        if (stack.is(net.minecraft.tags.ItemTags.SWORDS)) {
            return true;
        }
        if (tool == null) {
            return false;
        }
        for (net.minecraft.world.item.component.Tool.Rule rule : tool.rules()) {
            if (rule.blocks().unwrapKey()
                    .filter(net.minecraft.tags.BlockTags.SWORD_EFFICIENT::equals).isPresent()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Recovers the 1.20.1 tier level for a stack. 26.4 has no {@code Tier}
     * object on items, so the level is inferred from the tool's incorrect-for
     * tag, the repairable tag and the material durability.
     */
    private static int toolTierLevel(ItemStack stack,
                                     @javax.annotation.Nullable net.minecraft.world.item.component.Tool tool,
                                     boolean sword) {
        if (tool == null) {
            return -1;
        }
        int denyLevel = -1;
        for (net.minecraft.world.item.component.Tool.Rule rule : tool.rules()) {
            if (rule.correctForDrops().isPresent() && !rule.correctForDrops().get()) {
                var key = rule.blocks().unwrapKey();
                if (key.isPresent() && INCORRECT_FOR.containsKey(key.get())) {
                    denyLevel = INCORRECT_FOR.get(key.get());
                }
            }
        }
        if (denyLevel < 0 && !sword) {
            return -1;
        }
        net.minecraft.world.item.enchantment.Repairable repairable =
                stack.get(net.minecraft.core.component.DataComponents.REPAIRABLE);
        java.util.Optional<net.minecraft.tags.TagKey<net.minecraft.world.item.Item>> repairTag =
                repairable != null ? repairable.items().unwrapKey() : java.util.Optional.empty();
        int byTag = -1;
        if (repairTag.isPresent()) {
            for (java.util.Map.Entry<net.minecraft.world.item.ToolMaterial, Integer> entry : TOOL_TIERS) {
                if (entry.getKey().repairItems().equals(repairTag.get())) {
                    if (entry.getKey().durability() == stack.getMaxDamage()) {
                        return entry.getValue();
                    }
                    if (byTag < 0) {
                        byTag = entry.getValue();
                    }
                }
            }
        }
        if (denyLevel >= 0) {
            return denyLevel;
        }
        return Math.max(byTag, 0);
    }

    private static final java.util.Map<net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>, Integer>
            INCORRECT_FOR = java.util.Map.of(
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_WOODEN_TOOL, 0,
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_GOLD_TOOL, 0,
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_STONE_TOOL, 1,
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_COPPER_TOOL, 1,
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL, 2,
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 3,
                    net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4);

    private static final java.util.List<java.util.Map.Entry<net.minecraft.world.item.ToolMaterial, Integer>>
            TOOL_TIERS = java.util.List.of(
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.WOOD, 0),
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.STONE, 1),
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.COPPER, 1),
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.IRON, 2),
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.DIAMOND, 3),
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.GOLD, 0),
                    java.util.Map.entry(net.minecraft.world.item.ToolMaterial.NETHERITE, 4),
                    java.util.Map.entry(arcaneresearch.api.ArcaneresearchMaterials.TOOLMAT_THAUMIUM, 3),
                    java.util.Map.entry(arcaneresearch.api.ArcaneresearchMaterials.TOOLMAT_VOID, 4),
                    java.util.Map.entry(arcaneresearch.api.ArcaneresearchMaterials.TOOLMAT_ELEMENTAL, 4),
                    java.util.Map.entry(arcaneresearch.common.items.tainted.TaintedMaterials.TOOL_HOLLOW, 1),
                    java.util.Map.entry(arcaneresearch.common.items.tainted.TaintedMaterials.TOOL_SHADOW, 3),
                    java.util.Map.entry(arcaneresearch.common.items.tools.GearExtras.BLOOD_TOOL, 1),
                    java.util.Map.entry(arcaneresearch.common.items.tools.IchorGear.ICHOR_TOOL, 4),
                    java.util.Map.entry(arcaneresearch.common.items.tools.ItemCrimsonBlade.CRIMSON_VOID_TIER, 4),
                    java.util.Map.entry(arcaneresearch.common.items.tools.ItemPrimalCrusher.PRIMAL_VOID_TIER, 5));







    private static int rarityBonus(String id) {

        return EnchantmentAspectRules.vanillaRarityBonus(id);
    }








    private static AspectList capAspects(AspectList source, int maxAmount) {
        return AspectTagRules.cap(source, maxAmount);
    }
}
