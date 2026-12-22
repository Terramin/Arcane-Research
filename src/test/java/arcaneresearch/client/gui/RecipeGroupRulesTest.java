package arcaneresearch.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Recipe groups: grouping rules")
class RecipeGroupRulesTest {

    private static ResourceLocation id(String value) {
        return new ResourceLocation(value);
    }

    @Test
    @DisplayName("a fake recipe source is grouped by its namespaced group")
    void fakeRecipeSourceIsGrouped() {
        Map<ResourceLocation, String> source = new LinkedHashMap<>();
        source.put(id("arcaneresearch:first"), "arcaneresearch:group_a");
        source.put(id("arcaneresearch:second"), "arcaneresearch:group_a");
        source.put(id("minecraft:stone"), "minecraft:building_blocks");
        source.put(id("arcaneresearch:third"), "arcaneresearch:group_b");

        Map<String, List<ResourceLocation>> groups = RecipeGroupRules.group(source);

        assertEquals(List.of(id("arcaneresearch:first"), id("arcaneresearch:second")),
                groups.get("arcaneresearch:group_a"));
        assertEquals(List.of(id("minecraft:stone")), groups.get("minecraft:building_blocks"));
        assertEquals(List.of(id("arcaneresearch:third")), groups.get("arcaneresearch:group_b"));
        assertEquals(3, groups.size());
    }

    @Test
    @DisplayName("blank, null and un-namespaced groups are skipped")
    void invalidGroupsAreSkipped() {
        Map<ResourceLocation, String> source = new LinkedHashMap<>();
        source.put(id("arcaneresearch:blank"), "");
        source.put(id("arcaneresearch:spaces"), "   ");
        source.put(id("arcaneresearch:unqualified"), "nogroup");
        source.put(id("arcaneresearch:missing"), null);

        assertTrue(RecipeGroupRules.group(source).isEmpty());
    }

    @Test
    @DisplayName("isGroupable mirrors the 1.20.1 checks")
    void isGroupable() {
        assertTrue(RecipeGroupRules.isGroupable("arcaneresearch:group"));
        assertTrue(RecipeGroupRules.isGroupable("minecraft:building_blocks"));
        assertFalse(RecipeGroupRules.isGroupable(null));
        assertFalse(RecipeGroupRules.isGroupable(""));
        assertFalse(RecipeGroupRules.isGroupable("  "));
        assertFalse(RecipeGroupRules.isGroupable("unqualified"));
    }
}
