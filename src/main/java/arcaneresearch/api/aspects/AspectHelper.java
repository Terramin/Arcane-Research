package arcaneresearch.api.aspects;
import net.minecraft.core.registries.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.annotation.Nullable;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueOutput;

 
public class AspectHelper {
    /**
     * Item aspect key. The 1.20.1 original keyed item aspects by the full stack
     * NBT; on 26.4 the equivalent of that NBT is the stack's data component
     * patch, so two potions (or two enchanted books) of the same item no longer
     * share one registration.
     */
    private static final class ObjectKey {
        private final Identifier itemId;
        private final DataComponentPatch patch;
        private final int hash;

        ObjectKey(Identifier itemId, DataComponentPatch patch) {
            this.itemId = itemId;
            this.patch = patch;
            // Cached: the patch hash walks the whole component map and a
            // lookup recomputes it for every probe otherwise.
            this.hash = 31 * itemId.hashCode() + patch.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            return other instanceof ObjectKey key
                    && hash == key.hash
                    && itemId.equals(key.itemId)
                    && patch.equals(key.patch);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    private static final Map<ObjectKey, AspectList> objectTags = new ConcurrentHashMap<>();
    private static final Map<String, AspectList> entityTags = new ConcurrentHashMap<>();
    private static final Map<String, List<EntityVariant>> entityVariants = new ConcurrentHashMap<>();
    /** Item keys registered through the reloadable (tag/recipe-derived) layer. */
    private static final java.util.Set<ObjectKey> derivedObjectKeys = ConcurrentHashMap.newKeySet();
    private static final AtomicLong GENERATION = new AtomicLong();
    private static final Object BATCH_LOCK = new Object();
    private static int batchDepth;
    private static boolean batchDirty;

    /**
     * Monotonic counter bumped whenever registered aspects change. Client-side
     * caches (such as the tooltip aspect cache) use it to drop stale entries
     * without polling the whole registry. Aspect-definition registrations are
     * part of the same signal, since they can change combination results.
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

    /**
     * Starts a batch of registrations: the generation is bumped once by the
     * matching {@link #endBatch()} instead of once per registration, so a
     * reload publishes a single new generation.
     */
    public static void beginBatch() {
        synchronized (BATCH_LOCK) {
            batchDepth++;
        }
    }

    /** Ends a registration batch and publishes at most one generation bump. */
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

     
    private record EntityVariant(List<EntityTagRules.Condition> conditions, AspectList aspects) {
    }














    /**
     * Resolves item aspects through the key cascade (exact components,
     * damage-agnostic, cosmetic-agnostic, bare id).
     *
     * <p>The returned list is a defensive copy: callers own it and may mutate
     * it without affecting the registry.</p>
     */
    @Nullable
    public static AspectList getObjectAspects(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return null;
        }
        DataComponentPatch patch = stack.getComponentsPatch();
        ObjectKey bare = new ObjectKey(itemId, DataComponentPatch.EMPTY);
        if (patch.isEmpty()) {
            return copyOrNull(objectTags.get(bare));
        }
        AspectList found = objectTags.get(new ObjectKey(itemId, patch));
        if (found != null && !found.isEmpty()) {
            return found.copy();
        }
        // An empty exact entry is only a negative marker. It must not shadow
        // broader registrations: a damaged tool, a renamed potion or a stack
        // with block-entity data still has to reach its tag/bare/recipe entry.
        DataComponentPatch withoutDamage = patch.forget(type -> type == DataComponents.DAMAGE);
        if (!withoutDamage.equals(patch)) {
            found = objectTags.get(new ObjectKey(itemId, withoutDamage));
            if (found != null && !found.isEmpty()) {
                return found.copy();
            }
        }
        DataComponentPatch withoutCosmetics = withoutCosmetics(patch);
        if (!withoutCosmetics.equals(patch) && !withoutCosmetics.equals(withoutDamage)) {
            found = objectTags.get(new ObjectKey(itemId, withoutCosmetics));
            if (found != null && !found.isEmpty()) {
                return found.copy();
            }
        }
        return copyOrNull(objectTags.get(bare));
    }

    /**
     * The stack identity without cosmetic components: a custom name, lore or
     * a hidden tooltip does not change what an item is made of, so those
     * components are ignored by the lookup cascade.
     */
    private static DataComponentPatch withoutCosmetics(DataComponentPatch patch) {
        return patch.forget(type ->
                type == DataComponents.CUSTOM_NAME
                || type == DataComponents.ITEM_NAME
                || type == DataComponents.LORE
                || type == DataComponents.CUSTOM_MODEL_DATA
                || type == DataComponents.TOOLTIP_DISPLAY
                || type == DataComponents.RARITY
                || type == DataComponents.REPAIR_COST
                || type == DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
    }

    @Nullable
    private static AspectList copyOrNull(@Nullable AspectList aspects) {
        return aspects == null || aspects.isEmpty() ? null : aspects.copy();
    }







    public static void putOverride(ItemStack stack, AspectList aspects) {
        Identifier itemId = itemId(stack);
        if (itemId != null) {
            putOverride(itemId, stack.getComponentsPatch(), aspects);
        }
    }







    public static void putMerge(ItemStack stack, AspectList aspects) {
        Identifier itemId = itemId(stack);
        if (itemId != null) {
            putMerge(itemId, stack.getComponentsPatch(), aspects);
        }
    }







    public static void putOverride(Identifier itemId, AspectList aspects) {
        putOverride(itemId, DataComponentPatch.EMPTY, aspects);
    }







    public static void putMerge(Identifier itemId, AspectList aspects) {
        putMerge(itemId, DataComponentPatch.EMPTY, aspects);
    }

     
    public static void registerObjectTag(ItemStack stack, AspectList aspects) {
        putOverride(stack, aspects);
    }

     
    public static void registerObjectTag(Identifier itemId, AspectList aspects) {
        putOverride(itemId, aspects);
    }






    private static void putOverride(Identifier itemId, DataComponentPatch patch,
                                    @Nullable AspectList aspects) {
        if (itemId == null || aspects == null) {
            return;
        }
        ObjectKey key = new ObjectKey(itemId,
                patch == null ? DataComponentPatch.EMPTY : patch);
        objectTags.put(key, aspects.copy());
        // A direct registration supersedes the derived layer for this key.
        derivedObjectKeys.remove(key);
        bumpGeneration();
    }






    private static void putMerge(Identifier itemId, DataComponentPatch patch,
                                 @Nullable AspectList aspects) {
        if (itemId == null || aspects == null) {
            return;
        }
        ObjectKey key = new ObjectKey(itemId,
                patch == null ? DataComponentPatch.EMPTY : patch);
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

     
    @Nullable
    private static Identifier itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }





    // Removed in 26.4: item keys are built from the full component patch
    // (see ObjectKey), not only from CUSTOM_DATA.









    public static void registerEntityTag(Identifier entityId, AspectList aspects) {
        if (entityId != null && aspects != null) {
            entityTags.put(entityId.toString(), aspects.copy());
            bumpGeneration();
        }
    }









    public static void registerEntityVariant(Identifier entityId,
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







    @Nullable
    public static AspectList getEntityAspects(@Nullable Identifier entityId) {
        if (entityId == null) {
            return null;
        }
        AspectList found = entityTags.get(entityId.toString());
        return found == null ? null : found.copy();
    }









    @Nullable
    public static AspectList getEntityAspects(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
                TagValueOutput output = TagValueOutput.createWithContext(
                        ProblemReporter.DISCARDING, entity.registryAccess());
                entity.saveWithoutId(output);
                CompoundTag tag = output.buildResult();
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










    public static Aspect getCombinationResult(Aspect aspect1, Aspect aspect2) {
        return AspectRegistry.combination(aspect1, aspect2);
    }








    public static boolean canCombine(Aspect aspect1, Aspect aspect2) {
        return getCombinationResult(aspect1, aspect2) != null;
    }

     
    /**
     * Registers aspects in the reloadable layer. Entries written here are
     * dropped by {@link #clearDerivedTags()} when tags or recipes reload,
     * because they are derived from data rather than declared by code.
     */
    public static void putDerivedOverride(ItemStack stack, AspectList aspects) {
        Identifier itemId = itemId(stack);
        if (itemId == null || aspects == null) {
            return;
        }
        ObjectKey key = new ObjectKey(itemId, stack.getComponentsPatch());
        objectTags.put(key, aspects.copy());
        derivedObjectKeys.add(key);
        bumpGeneration();
    }

    /**
     * Drops every entry registered through the derived layer. Called by the
     * tag/recipe reload path before the retained registrations are re-applied.
     */
    public static void clearDerivedTags() {
        for (ObjectKey key : derivedObjectKeys) {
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







    public static AspectList cullTags(AspectList temp) {
        return cullTags(temp, 7);
    }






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

     
    public static int getObjectTagCount() {
        return objectTags.size();
    }

     
    public static int getEntityTagCount() {
        return entityTags.size();
    }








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
