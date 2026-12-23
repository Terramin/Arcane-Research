package arcaneresearch.api.aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** Registry-backed aspect lookups for items and entities. */
public class AspectHelper {
    private static final Map<String, AspectList> objectTags = new ConcurrentHashMap<>();
    private static final Map<String, AspectList> entityTags = new ConcurrentHashMap<>();
    private static final Map<String, List<EntityVariant>> entityVariants = new ConcurrentHashMap<>();
    /** Item keys registered through the reloadable (tag/recipe-derived) layer. */
    private static final java.util.Set<String> derivedObjectKeys = ConcurrentHashMap.newKeySet();
    private static final AtomicLong GENERATION = new AtomicLong();
    private static final Object BATCH_LOCK = new Object();
    private static int batchDepth;
    private static boolean batchDirty;

    /**
     * Monotonic counter bumped whenever registered aspects change. Caches use
     * it to drop stale entries without polling the whole registry.
     */
    public static long aspectGeneration() {
        return GENERATION.get() + AspectRegistry.generation();
    }

    private static void bumpGeneration() {
        synchronized (BATCH_LOCK) {
            if (batchDepth > 0) {
                batchDirty = true;
                return;
            }
        }
        GENERATION.incrementAndGet();
    }

    /** Starts a batch: the generation is bumped once by {@link #endBatch()}. */
    public static void beginBatch() {
        synchronized (BATCH_LOCK) {
            batchDepth++;
        }
    }

    /** Ends a batch and publishes at most one generation bump. */
    public static void endBatch() {
        boolean bump;
        synchronized (BATCH_LOCK) {
            if (batchDepth == 0) {
                return;
            }
            batchDepth--;
            bump = batchDepth == 0 && batchDirty;
            if (bump) {
                batchDirty = false;
            }
        }
        if (bump) {
            GENERATION.incrementAndGet();
        }
    }

    /** One NBT-specific entity registration. */
    private record EntityVariant(List<EntityTagRules.Condition> conditions, AspectList aspects) {
    }

    // ---------------------------------------------------------------- items

    /**
     * Resolves aspects using the original cascade: exact tag, tag without the
     * damage component, tag without cosmetic components, then the bare item id.
     *
     * <p>The returned list is a defensive copy: callers own it and may mutate
     * it without affecting the registry. Empty entries are negative markers
     * only and never shadow a broader registration.</p>
     *
     * @param stack item to look up
     * @return the matched aspects, or null when the item is not registered
     */
    @Nullable
    public static AspectList getObjectAspects(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return null;
        }
        CompoundTag tag = stack.getTag();
        // Fast path for bare stacks (no NBT): a single map lookup, no key/candidate allocation.
        if (tag == null || tag.isEmpty()) {
            return copyOrNull(objectTags.get(itemId.toString()));
        }
        for (String key : AspectLookupRules.candidates(itemId, tag)) {
            AspectList found = objectTags.get(key);
            if (found != null && !found.isEmpty()) {
                return found.copy();
            }
        }
        return null;
    }

    @Nullable
    private static AspectList copyOrNull(@Nullable AspectList aspects) {
        return aspects == null || aspects.isEmpty() ? null : aspects.copy();
    }

    /**
     * Registers aspects for an item, replacing any previous registration.
     *
     * @param stack item whose NBT tag is part of the lookup key
     * @param aspects aspects to store (copied)
     */
    public static void putOverride(ItemStack stack, AspectList aspects) {
        ResourceLocation itemId = itemId(stack);
        if (itemId != null) {
            putOverride(itemId, stack.getTag(), aspects);
        }
    }

    /**
     * Registers aspects for an item, adding to any previous registration.
     *
     * @param stack item whose NBT tag is part of the lookup key
     * @param aspects aspects to add (copied)
     */
    public static void putMerge(ItemStack stack, AspectList aspects) {
        ResourceLocation itemId = itemId(stack);
        if (itemId != null) {
            putMerge(itemId, stack.getTag(), aspects);
        }
    }

    /**
     * Registers aspects for an item id (no NBT), replacing any previous value.
     *
     * @param itemId registry id of the item
     * @param aspects aspects to store (copied)
     */
    public static void putOverride(ResourceLocation itemId, AspectList aspects) {
        putOverride(itemId, null, aspects);
    }

    /**
     * Registers aspects for an item id (no NBT), adding to any previous value.
     *
     * @param itemId registry id of the item
     * @param aspects aspects to add (copied)
     */
    public static void putMerge(ResourceLocation itemId, AspectList aspects) {
        putMerge(itemId, null, aspects);
    }

    /** Backwards-compatible alias for {@link #putOverride(ItemStack, AspectList)}. */
    public static void registerObjectTag(ItemStack stack, AspectList aspects) {
        putOverride(stack, aspects);
    }

    /** Backwards-compatible alias for {@link #putOverride(ResourceLocation, AspectList)}. */
    public static void registerObjectTag(ResourceLocation itemId, AspectList aspects) {
        putOverride(itemId, aspects);
    }

    /**
     * Stores a canonical key for the given id/tag pair.
     *
     * @param tag NBT that is part of the key; null for a bare id
     */
    private static void putOverride(ResourceLocation itemId, @Nullable CompoundTag tag,
                                    @Nullable AspectList aspects) {
        if (itemId == null || aspects == null) {
            return;
        }
        String key = AspectLookupRules.key(itemId, tag);
        objectTags.put(key, aspects.copy());
        // A direct registration supersedes the derived layer for this key.
        derivedObjectKeys.remove(key);
        bumpGeneration();
    }

    /**
     * Adds aspects to the existing entry for the canonical id/tag key.
     *
     * @param tag NBT that is part of the key; null for a bare id
     */
    private static void putMerge(ResourceLocation itemId, @Nullable CompoundTag tag,
                                 @Nullable AspectList aspects) {
        if (itemId == null || aspects == null) {
            return;
        }
        String key = AspectLookupRules.key(itemId, tag);
        objectTags.compute(key, (k, existing) -> {
            if (existing == null) {
                return aspects.copy();
            }
            AspectList merged = existing.copy();
            for (Aspect aspect : aspects.getAspects()) {
                if (aspect != null) {
                    merged.merge(aspect, aspects.getAmount(aspect));
                }
            }
            return merged;
        });
        derivedObjectKeys.remove(key);
        bumpGeneration();
    }

    /** @return the registry id of the stack, or null for empty stacks */
    @Nullable
    private static ResourceLocation itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    // -------------------------------------------------------------- entities

    /**
     * Registers base aspects for an entity, replacing any previous value.
     *
     * @param entityId registry id of the entity type
     * @param aspects aspects to store (copied)
     */
    public static void registerEntityTag(ResourceLocation entityId, AspectList aspects) {
        if (entityId != null && aspects != null) {
            entityTags.put(entityId.toString(), aspects.copy());
            bumpGeneration();
        }
    }

    /**
     * Registers an NBT-specific aspect variant for an entity. The last variant
     * whose conditions all match wins when resolving a living entity.
     *
     * @param entityId registry id of the entity type
     * @param conditions NBT fields the entity must have
     * @param aspects aspects to store (copied)
     */
    public static void registerEntityVariant(ResourceLocation entityId,
                                             List<EntityTagRules.Condition> conditions,
                                             AspectList aspects) {
        if (entityId == null || aspects == null) {
            return;
        }
        List<EntityVariant> variants = entityVariants.computeIfAbsent(
                entityId.toString(), key -> new ArrayList<>());
        EntityVariant variant = new EntityVariant(List.copyOf(conditions), aspects.copy());
        synchronized (variants) {
            variants.add(variant);
        }
        bumpGeneration();
    }

    /**
     * Returns the aspects registered for an entity id, ignoring NBT variants.
     *
     * @param entityId registry id of the entity type
     * @return base aspects, or null when the entity is not registered
     */
    @Nullable
    public static AspectList getEntityAspects(@Nullable ResourceLocation entityId) {
        if (entityId == null) {
            return null;
        }
        AspectList found = entityTags.get(entityId.toString());
        return found == null ? null : found.copy();
    }

    /**
     * Resolves entity aspects like the 1.12.2 original: NBT-specific variants
     * are checked in registration order and the last match wins; the plain id
     * registration is the fallback.
     *
     * @param entity entity to inspect
     * @return matched aspects, or null when the entity is not registered
     */
    @Nullable
    public static AspectList getEntityAspects(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (entityId == null) {
            return null;
        }
        List<EntityVariant> variants = entityVariants.get(entityId.toString());
        if (variants != null) {
            List<EntityVariant> snapshot;
            synchronized (variants) {
                snapshot = new ArrayList<>(variants);
            }
            if (!snapshot.isEmpty()) {
                CompoundTag tag = entity.saveWithoutId(new CompoundTag());
                AspectList found = null;
                for (EntityVariant variant : snapshot) {
                    if (EntityTagRules.matches(tag, variant.conditions())) {
                        found = variant.aspects();
                    }
                }
                if (found != null) {
                    return found.copy();
                }
            }
        }
        return getEntityAspects(entityId);
    }

    // -------------------------------------------------------------- helpers

    /**
     * Returns the aspect produced by mixing two aspects, if the pair is known.
     *
     * @param aspect1 first component
     * @param aspect2 second component
     * @return the combination, or null when the pair cannot be combined
     */
    public static Aspect getCombinationResult(Aspect aspect1, Aspect aspect2) {
        return AspectRegistry.combination(aspect1, aspect2);
    }

    /**
     * Checks whether two aspects have a known combination.
     *
     * @param aspect1 first component
     * @param aspect2 second component
     * @return true when {@link #getCombinationResult} returns a non-null aspect
     */
    public static boolean canCombine(Aspect aspect1, Aspect aspect2) {
        return getCombinationResult(aspect1, aspect2) != null;
    }

    /**
     * Registers aspects in the reloadable layer. Entries written here are
     * dropped by {@link #clearDerivedTags()} when tags or recipes reload,
     * because they are derived from data rather than declared by code.
     */
    public static void putDerivedOverride(ItemStack stack, AspectList aspects) {
        ResourceLocation itemId = itemId(stack);
        if (itemId == null || aspects == null) {
            return;
        }
        String key = AspectLookupRules.key(itemId, stack.getTag());
        objectTags.put(key, aspects.copy());
        derivedObjectKeys.add(key);
        bumpGeneration();
    }

    /**
     * Drops every entry registered through the derived layer. Called by the
     * tag/recipe reload path before the retained registrations are re-applied.
     */
    public static void clearDerivedTags() {
        for (String key : derivedObjectKeys) {
            objectTags.remove(key);
        }
        derivedObjectKeys.clear();
        bumpGeneration();
    }

    /** Clears item aspects, entity aspects and entity NBT variants. */
    public static void clearTags() {
        objectTags.clear();
        derivedObjectKeys.clear();
        entityTags.clear();
        entityVariants.clear();
        bumpGeneration();
    }

    /**
     * Culls to the legacy cap of seven aspects.
     *
     * @param temp source list
     * @return a new list with at most seven aspects
     */
    public static AspectList cullTags(AspectList temp) {
        return cullTags(temp, 7);
    }

    /**
     * Copies source, clamps every amount to maxAmount, then culls to maxAspects.
     * Single output copy equivalent to cullTags(capAspects(source,maxAmount),maxAspects)
     * for this codebase; negative/zero amounts are preserved exactly like cap+cull order.
     */
    public static AspectList capAndCull(@Nullable AspectList source, int maxAmount, int maxAspects) {
        AspectList temp2 = new AspectList();
        if (source != null) {
            for (Aspect tag : source.getAspects()) {
                if (tag != null) {
                    temp2.add(tag, Math.min(source.getAmount(tag), maxAmount));
                }
            }
        }
        while (temp2.size() > maxAspects) {
            Aspect lowest = null;
            float low = 32767.0F;
            for (Aspect tag : temp2.getAspects()) {
                if (tag != null) {
                    float ta = temp2.getAmount(tag);
                    if (tag.isPrimal()) {
                        ta *= 0.9F;
                    } else {
                        if (!tag.getComponents()[0].isPrimal()) {
                            ta *= 1.1F;
                            if (!tag.getComponents()[0].getComponents()[0].isPrimal()) ta *= 1.05F;
                            if (!tag.getComponents()[0].getComponents()[1].isPrimal()) ta *= 1.05F;
                        }
                        if (!tag.getComponents()[1].isPrimal()) {
                            ta *= 1.1F;
                            if (!tag.getComponents()[1].getComponents()[0].isPrimal()) ta *= 1.05F;
                            if (!tag.getComponents()[1].getComponents()[1].isPrimal()) ta *= 1.05F;
                        }
                    }
                    if (ta < low) {
                        low = ta;
                        lowest = tag;
                    }
                }
            }
            if (lowest == null) break;
            temp2.remove(lowest);
        }
        return temp2;
    }

    /**
     * Culls to at most {@code cap} aspects. Composite aspects are weighted more
     * heavily than primal ones, so primal aspects are dropped first.
     *
     * @param temp source list, may be null
     * @param cap maximum number of aspects
     * @return a new, non-null list
     */
    public static AspectList cullTags(AspectList temp, int cap) {
        if (temp == null) {
            return new AspectList();
        }
        AspectList temp2 = new AspectList();
        for (Aspect tag : temp.getAspects()) {
            if (tag != null) {
                temp2.add(tag, temp.getAmount(tag));
            }
        }
        while (temp2.size() > cap) {
            Aspect lowest = null;
            float low = 32767.0F;
            for (Aspect tag : temp2.getAspects()) {
                if (tag != null) {
                    float ta = temp2.getAmount(tag);
                    if (tag.isPrimal()) {
                        ta *= 0.9F;
                    } else {
                        if (!tag.getComponents()[0].isPrimal()) {
                            ta *= 1.1F;
                            if (!tag.getComponents()[0].getComponents()[0].isPrimal()) {
                                ta *= 1.05F;
                            }
                            if (!tag.getComponents()[0].getComponents()[1].isPrimal()) {
                                ta *= 1.05F;
                            }
                        }
                        if (!tag.getComponents()[1].isPrimal()) {
                            ta *= 1.1F;
                            if (!tag.getComponents()[1].getComponents()[0].isPrimal()) {
                                ta *= 1.05F;
                            }
                            if (!tag.getComponents()[1].getComponents()[1].isPrimal()) {
                                ta *= 1.05F;
                            }
                        }
                    }
                    if (ta < low) {
                        low = ta;
                        lowest = tag;
                    }
                }
            }
            if (lowest == null) {
                break;
            }
            temp2.remove(lowest);
        }
        return temp2;
    }

    /** @return number of registered item aspect entries */
    public static int getObjectTagCount() {
        return objectTags.size();
    }

    /** @return number of registered base entity aspect entries */
    public static int getEntityTagCount() {
        return entityTags.size();
    }

    /**
     * Разворачивает аспекты до первооснов: составной аспект заменяется своими
     * компонентами, пока не останутся только первоосновные.
     *
     * @param source исходный список (может быть {@code null})
     * @return новый список только из первоосновных аспектов
     */
    public static AspectList reduceToPrimals(@Nullable AspectList source) {
        AspectList out = new AspectList();
        if (source == null) {
            return out;
        }
        for (Aspect aspect : source.getAspects()) {
            if (aspect != null) {
                reduceToPrimals(aspect, source.getAmount(aspect), out);
            }
        }
        return out;
    }

    private static void reduceToPrimals(Aspect aspect, int amount, AspectList out) {
        if (aspect.isPrimal()) {
            out.add(aspect, amount);
            return;
        }
        Aspect[] components = aspect.getComponents();
        if (components == null) {
            return;
        }
        for (Aspect component : components) {
            if (component != null) {
                reduceToPrimals(component, amount, out);
            }
        }
    }
}
