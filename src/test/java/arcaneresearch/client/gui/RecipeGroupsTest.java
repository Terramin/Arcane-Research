package arcaneresearch.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.crafting.IArcaneresearchRecipe;
import arcaneresearch.api.internal.CommonInternals;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Recipe groups: 1.20.1 grouping rules")
class RecipeGroupsTest {

    private final Map<Identifier, IArcaneresearchRecipe> savedCatalog =
            new LinkedHashMap<>(CommonInternals.craftingRecipeCatalog);
    private final Map<Identifier, Object> savedFake =
            new LinkedHashMap<>(CommonInternals.craftingRecipeCatalogFake);

    @AfterEach
    void restoreCatalogs() {
        CommonInternals.craftingRecipeCatalog.clear();
        CommonInternals.craftingRecipeCatalog.putAll(this.savedCatalog);
        CommonInternals.craftingRecipeCatalogFake.clear();
        CommonInternals.craftingRecipeCatalogFake.putAll(this.savedFake);
    }

    private static Identifier id(String value) {
        return Identifier.fromNamespaceAndPath(value.substring(0, value.indexOf(':')),
                value.substring(value.indexOf(':') + 1));
    }

    @Test
    @DisplayName("a fake recipe source is grouped by its namespaced group")
    void fakeRecipeSourceIsGrouped() {
        Map<Identifier, String> source = new LinkedHashMap<>();
        source.put(id("arcaneresearch:first"), "arcaneresearch:group_a");
        source.put(id("arcaneresearch:second"), "arcaneresearch:group_a");
        source.put(id("minecraft:stone"), "minecraft:building_blocks");
        source.put(id("arcaneresearch:third"), "arcaneresearch:group_b");

        Map<String, List<Identifier>> groups = RecipeGroups.groupRecipes(source);

        assertEquals(List.of(id("arcaneresearch:first"), id("arcaneresearch:second")),
                groups.get("arcaneresearch:group_a"));
        assertEquals(List.of(id("minecraft:stone")), groups.get("minecraft:building_blocks"));
        assertEquals(List.of(id("arcaneresearch:third")), groups.get("arcaneresearch:group_b"));
        assertEquals(3, groups.size());
    }

    @Test
    @DisplayName("blank, null and un-namespaced groups are skipped")
    void invalidGroupsAreSkipped() {
        Map<Identifier, String> source = new LinkedHashMap<>();
        source.put(id("arcaneresearch:blank"), "");
        source.put(id("arcaneresearch:spaces"), "   ");
        source.put(id("arcaneresearch:unqualified"), "nogroup");
        source.put(id("arcaneresearch:missing"), null);

        assertTrue(RecipeGroups.groupRecipes(source).isEmpty());
    }

    @Test
    @DisplayName("the mod catalogs are read as a recipe source, both typed and fake")
    void catalogEntriesFeedTheGrouping() {
        CommonInternals.craftingRecipeCatalog.clear();
        CommonInternals.craftingRecipeCatalogFake.clear();
        CommonInternals.craftingRecipeCatalog.put(id("arcaneresearch:typed"), recipe("arcaneresearch:typed_group"));
        CommonInternals.craftingRecipeCatalogFake.put(id("arcaneresearch:fake"), recipe("arcaneresearch:fake_group"));
        CommonInternals.craftingRecipeCatalogFake.put(id("arcaneresearch:plain"), new Object());

        Map<Identifier, String> entries = RecipeGroups.catalogEntries();

        assertEquals("arcaneresearch:typed_group", entries.get(id("arcaneresearch:typed")));
        assertEquals("arcaneresearch:fake_group", entries.get(id("arcaneresearch:fake")));
        assertNull(entries.get(id("arcaneresearch:plain")));

        Map<String, List<Identifier>> groups = RecipeGroups.groupRecipes(entries);
        assertEquals(List.of(id("arcaneresearch:typed")), groups.get("arcaneresearch:typed_group"));
        assertEquals(List.of(id("arcaneresearch:fake")), groups.get("arcaneresearch:fake_group"));
    }

    private static IArcaneresearchRecipe recipe(String group) {
        return new IArcaneresearchRecipe() {
            @Override
            public String getResearch() {
                return "test";
            }

            @Override
            public String getGroup() {
                return group;
            }
        };
    }
}
