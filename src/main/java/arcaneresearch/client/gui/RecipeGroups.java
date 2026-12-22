package arcaneresearch.client.gui;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import arcaneresearch.api.crafting.IArcaneresearchRecipe;
import arcaneresearch.api.internal.CommonInternals;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class RecipeGroups {
    private static final Map<String, List<Identifier>> groups = new HashMap<>();
    private static int lastRecipeCount = -1;
    public static List<Identifier> getGroupRecipes(Identifier groupId) {
        compileIfNeeded();
        List<Identifier> members = groups.get(groupId.toString());
        return members != null ? members : List.of();
    }
    public static boolean isGroup(Identifier id) {
        compileIfNeeded();
        return groups.containsKey(id.toString());
    }
    public static List<Identifier> expand(Identifier id) {
        List<Identifier> members = getGroupRecipes(id);
        if (!members.isEmpty()) {
            return members;
        }
        return List.of(id);
    }
    private static void compileIfNeeded() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        // 26.4's client RecipeAccess only exposes recipe property sets and
        // stonecutter recipes, not the recipe list. 1.20.1 grouped every recipe
        // from the synchronised RecipeManager, which no longer exists on the
        // client, so only the mod's own catalogs can be grouped here.
        int count = CommonInternals.craftingRecipeCatalog.size()
                + CommonInternals.craftingRecipeCatalogFake.size();
        if (count == lastRecipeCount && !groups.isEmpty()) {
            return;
        }
        compile();
        lastRecipeCount = count;
    }
    private static void compile() {
        groups.clear();
        groups.putAll(groupRecipes(catalogEntries()));
    }
    /**
     * Groups recipe ids by their recipe group, keeping 1.20.1's rules: a group
     * must be namespaced ({@code mod:group}) and non-blank.
     */
    static Map<String, List<Identifier>> groupRecipes(Map<Identifier, String> recipes) {
        Map<String, List<Identifier>> grouped = new LinkedHashMap<>();
        for (Map.Entry<Identifier, String> entry : recipes.entrySet()) {
            addGroup(grouped, entry.getKey(), entry.getValue());
        }
        return grouped;
    }
    /** The mod catalogs as a recipe-id to group map. */
    static Map<Identifier, String> catalogEntries() {
        Map<Identifier, String> entries = new LinkedHashMap<>();
        for (Map.Entry<Identifier, IArcaneresearchRecipe> e : CommonInternals.craftingRecipeCatalog.entrySet()) {
            entries.put(e.getKey(), e.getValue() == null ? null : e.getValue().getGroup());
        }
        for (Map.Entry<Identifier, Object> e : CommonInternals.craftingRecipeCatalogFake.entrySet()) {
            Object recipe = e.getValue();
            String group = null;
            if (recipe instanceof IArcaneresearchRecipe arcaneRecipe) {
                group = arcaneRecipe.getGroup();
            } else if (recipe instanceof net.minecraft.world.item.crafting.Recipe<?> vanillaRecipe) {
                group = vanillaRecipe.group();
            }
            entries.put(e.getKey(), group);
        }
        return entries;
    }
    private static void addGroup(Map<String, List<Identifier>> grouped, Identifier id, String group) {
        if (group == null || group.trim().isEmpty() || !group.contains(":")) {
            return;
        }
        grouped.computeIfAbsent(group, k -> new ArrayList<>()).add(id);
    }
}
