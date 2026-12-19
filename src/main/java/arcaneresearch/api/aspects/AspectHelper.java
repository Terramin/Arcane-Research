package arcaneresearch.api.aspects;
import net.minecraft.core.registries.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.annotation.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueOutput;

 
public class AspectHelper {
    private static final Map<String, AspectList> objectTags = new ConcurrentHashMap<>();
    private static final Map<String, AspectList> entityTags = new ConcurrentHashMap<>();
    private static final Map<String, List<EntityVariant>> entityVariants = new ConcurrentHashMap<>();
    private static final AtomicLong GENERATION = new AtomicLong();

    /**
     * Monotonic counter bumped whenever registered aspects change. Client-side
     * caches (such as the tooltip aspect cache) use it to drop stale entries
     * without polling the whole registry.
     */
    public static long aspectGeneration() {
        return GENERATION.get();
    }

    private static void bumpGeneration() {
        GENERATION.incrementAndGet();
    }

     
    private record EntityVariant(List<EntityTagRules.Condition> conditions, AspectList aspects) {
    }














    @Nullable
    public static AspectList getObjectAspects(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return null;
        }
        CompoundTag tag = customTagOrNull(stack);

        if (tag == null || tag.isEmpty()) {
            return objectTags.get(itemId.toString());
        }
        for (String key : AspectLookupRules.candidates(itemId, tag)) {
            AspectList found = objectTags.get(key);
            if (found != null) {
                return found;
            }
        }
        return null;
    }







    public static void putOverride(ItemStack stack, AspectList aspects) {
        Identifier itemId = itemId(stack);
        if (itemId != null) {
            putOverride(itemId, customTagOrNull(stack), aspects);
        }
    }







    public static void putMerge(ItemStack stack, AspectList aspects) {
        Identifier itemId = itemId(stack);
        if (itemId != null) {
            putMerge(itemId, customTagOrNull(stack), aspects);
        }
    }







    public static void putOverride(Identifier itemId, AspectList aspects) {
        putOverride(itemId, null, aspects);
    }







    public static void putMerge(Identifier itemId, AspectList aspects) {
        putMerge(itemId, null, aspects);
    }

     
    public static void registerObjectTag(ItemStack stack, AspectList aspects) {
        putOverride(stack, aspects);
    }

     
    public static void registerObjectTag(Identifier itemId, AspectList aspects) {
        putOverride(itemId, aspects);
    }






    private static void putOverride(Identifier itemId, @Nullable CompoundTag tag,
                                    @Nullable AspectList aspects) {
        if (itemId == null || aspects == null) {
            return;
        }
        objectTags.put(AspectLookupRules.key(itemId, tag), aspects.copy());
        bumpGeneration();
    }






    private static void putMerge(Identifier itemId, @Nullable CompoundTag tag,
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
        bumpGeneration();
    }

     
    @Nullable
    private static Identifier itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }





    @Nullable
    private static CompoundTag customTagOrNull(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.isEmpty() ? null : tag;
    }









    public static void registerEntityTag(Identifier entityId, AspectList aspects) {
        if (entityId != null && aspects != null) {
            entityTags.put(entityId.toString(), aspects.copy());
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
    }







    @Nullable
    public static AspectList getEntityAspects(@Nullable Identifier entityId) {
        if (entityId == null) {
            return null;
        }
        return entityTags.get(entityId.toString());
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
                TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
                entity.saveWithoutId(output);
                CompoundTag tag = output.buildResult();
                AspectList found = null;
                for (EntityVariant variant : snapshot) {
                    if (EntityTagRules.matches(tag, variant.conditions())) {
                        found = variant.aspects();
                    }
                }
                if (found != null) {
                    return found;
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

     
    public static void clearTags() {
        objectTags.clear();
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
