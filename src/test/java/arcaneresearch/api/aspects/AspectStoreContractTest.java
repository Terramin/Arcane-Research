package arcaneresearch.api.aspects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aspect store: copies, generations and lookup identity")
class AspectStoreContractTest {

    private static final ResourceLocation ID = new ResourceLocation("minecraft:diamond_sword");

    private static AspectList fire(int amount) {
        return new AspectList().add(Aspect.FIRE, amount);
    }

    @Test
    @DisplayName("getEntityAspects returns a copy callers cannot mutate into the registry")
    void entityAspectsAreCopied() {
        ResourceLocation id = new ResourceLocation("arcaneresearch", "contract_entity");
        AspectHelper.registerEntityTag(id, fire(4));

        AspectList first = AspectHelper.getEntityAspects(id);
        assertNotNull(first);
        first.add(Aspect.AIR, 99);

        AspectList second = AspectHelper.getEntityAspects(id);
        assertNotNull(second);
        assertEquals(0, second.getAmount(Aspect.AIR));
        assertEquals(4, second.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("entity and clear mutations bump the generation")
    void everyMutationBumpsGeneration() {
        long before = AspectHelper.aspectGeneration();
        AspectHelper.registerEntityTag(new ResourceLocation("arcaneresearch", "generation_entity"),
                fire(1));
        assertTrue(AspectHelper.aspectGeneration() > before);

        long afterEntity = AspectHelper.aspectGeneration();
        AspectHelper.clearTags();
        assertTrue(AspectHelper.aspectGeneration() > afterEntity);
    }

    @Test
    @DisplayName("a batch publishes exactly one generation")
    void batchPublishesOneGeneration() {
        long before = AspectHelper.aspectGeneration();
        AspectHelper.beginBatch();
        AspectHelper.registerEntityTag(new ResourceLocation("arcaneresearch", "batch_one"), fire(1));
        AspectHelper.registerEntityTag(new ResourceLocation("arcaneresearch", "batch_two"), fire(2));
        AspectHelper.endBatch();

        assertEquals(before + 1, AspectHelper.aspectGeneration());
    }

    @Test
    @DisplayName("renaming a potion keeps its potion identity candidate")
    void cosmeticTagIsStrippedFromCandidates() {
        CompoundTag potion = new CompoundTag();
        potion.putString("Potion", "minecraft:swiftness");
        CompoundTag named = potion.copy();
        CompoundTag display = new CompoundTag();
        display.putString("Name", "renamed");
        named.put("display", display);

        List<String> candidates = AspectLookupRules.candidates(ID, named);
        assertTrue(candidates.contains(ID + "#" + AspectLookupRules.canonical(potion)),
                "a custom name must not hide the potion-keyed registration: " + candidates);
    }

    @Test
    @DisplayName("sorted views follow mutations instead of going stale")
    void sortedViewsFollowMutations() {
        AspectList list = new AspectList().add(Aspect.FIRE, 1).add(Aspect.AIR, 5);
        assertEquals(2, list.getAspectsSortedByName().length);

        list.add(Aspect.WATER, 9);
        Aspect[] byAmount = list.getAspectsSortedByAmount();
        assertEquals(3, byAmount.length);
        assertEquals(Aspect.WATER, byAmount[0]);
        assertEquals(Aspect.FIRE, byAmount[2]);
    }

    @Test
    @DisplayName("registry views are immutable snapshots, the legacy view stays live")
    void registrySnapshots() {
        assertThrows(UnsupportedOperationException.class,
                () -> AspectRegistry.view().put("x", Aspect.AIR));
        assertFalse(AspectRegistry.primals().isEmpty());
        assertEquals(AspectRegistry.view().size(), Aspect.aspects.size());
        assertTrue(Aspect.aspects.containsKey(Aspect.AIR.getTag()));
    }
}
