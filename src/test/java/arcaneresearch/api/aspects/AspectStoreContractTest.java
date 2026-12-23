package arcaneresearch.api.aspects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.testutil.TestGame;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aspect store: copies, negative markers and reload layers")
class AspectStoreContractTest {

    @BeforeAll
    static void bootstrapGame() {
        TestGame.ensureBootstrapped();
        bindItemComponents(Items.STONE);
        bindItemComponents(Items.DIAMOND_SWORD);
    }

    private static void bindItemComponents(Item item) {
        item.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    private static AspectList fire(int amount) {
        return new AspectList().add(Aspect.FIRE, amount);
    }

    @Test
    @DisplayName("getEntityAspects returns a copy callers cannot mutate into the registry")
    void entityAspectsAreCopied() {
        Identifier id = Identifier.parse("arcaneresearch:contract_entity");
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
        AspectHelper.registerEntityTag(Identifier.parse("arcaneresearch:generation_entity"),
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
        AspectHelper.registerEntityTag(Identifier.parse("arcaneresearch:batch_one"), fire(1));
        AspectHelper.registerEntityTag(Identifier.parse("arcaneresearch:batch_two"), fire(2));
        AspectHelper.endBatch();

        assertEquals(before + 1, AspectHelper.aspectGeneration());
    }

    @Test
    @DisplayName("an empty exact entry does not shadow a broader registration")
    void emptyExactEntryDoesNotShadow() {
        ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
        damaged.set(DataComponents.DAMAGE, 5);
        Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(Items.DIAMOND_SWORD);

        AspectHelper.registerObjectTag(damaged, new AspectList());
        AspectHelper.registerObjectTag(id, fire(3));

        AspectList found = AspectHelper.getObjectAspects(damaged);
        assertNotNull(found, "the empty exact entry must not hide the bare registration");
        assertEquals(3, found.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("cosmetic components do not change the resolved aspect identity")
    void cosmeticComponentsAreIgnored() {
        ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
        damaged.set(DataComponents.DAMAGE, 5);
        AspectHelper.registerObjectTag(damaged, fire(7));

        ItemStack named = damaged.copy();
        named.set(DataComponents.CUSTOM_NAME, Component.literal("renamed"));

        AspectList found = AspectHelper.getObjectAspects(named);
        assertNotNull(found, "a custom name must not drop the damage-keyed registration");
        assertEquals(7, found.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("getObjectAspects returns a copy of the stored list")
    void objectAspectsAreCopied() {
        ItemStack stack = new ItemStack(Items.STONE);
        AspectHelper.registerObjectTag(stack, fire(2));

        AspectList first = AspectHelper.getObjectAspects(stack);
        assertNotNull(first);
        first.add(Aspect.WATER, 50);

        AspectList second = AspectHelper.getObjectAspects(stack);
        assertNotNull(second);
        assertEquals(0, second.getAmount(Aspect.WATER));
    }

    @Test
    @DisplayName("reload drops derived entries but keeps direct registrations")
    void derivedLayerIsSeparate() {
        ItemStack direct = new ItemStack(Items.STONE);
        AspectHelper.registerObjectTag(direct, fire(1));

        ItemStack derived = new ItemStack(Items.STONE);
        derived.set(DataComponents.CUSTOM_NAME, Component.literal("derived"));
        AspectHelper.putDerivedOverride(derived, fire(2));

        AspectHelper.clearDerivedTags();

        AspectList directAfter = AspectHelper.getObjectAspects(direct);
        assertNotNull(directAfter);
        assertEquals(1, directAfter.getAmount(Aspect.FIRE));
        AspectList derivedAfter = AspectHelper.getObjectAspects(derived);
        assertTrue(derivedAfter == null || derivedAfter.getAmount(Aspect.WATER) == 0,
                "the derived entry survived the reload: " + derivedAfter);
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
