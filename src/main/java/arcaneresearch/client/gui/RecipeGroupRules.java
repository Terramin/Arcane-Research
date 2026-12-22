package arcaneresearch.client.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Grouping rules shared by the recipe-manager pass and the mod catalog pass:
 * a recipe group must be namespaced ({@code mod:group}) and non-blank.
 */
public final class RecipeGroupRules {
    private RecipeGroupRules() {
    }

    public static boolean isGroupable(@Nullable String group) {
        return group != null && !group.trim().isEmpty() && group.contains(":");
    }

    public static void add(Map<String, List<ResourceLocation>> groups, ResourceLocation id,
                           @Nullable String group) {
        if (isGroupable(group)) {
            groups.computeIfAbsent(group, key -> new ArrayList<>()).add(id);
        }
    }

    /** {@return a fake recipe source grouped by recipe group, in source order} */
    public static Map<String, List<ResourceLocation>> group(
            Map<ResourceLocation, String> recipes) {
        Map<String, List<ResourceLocation>> groups = new LinkedHashMap<>();
        recipes.forEach((id, group) -> add(groups, id, group));
        return groups;
    }
}
