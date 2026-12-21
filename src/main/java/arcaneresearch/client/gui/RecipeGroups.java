package arcaneresearch.client.gui;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeAccess;
import arcaneresearch.api.crafting.IArcaneresearchRecipe;
import arcaneresearch.api.internal.CommonInternals;
import java.util.ArrayList;
import java.util.HashMap;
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
        
        
        
        int count = CommonInternals.craftingRecipeCatalog.size()
                + CommonInternals.craftingRecipeCatalogFake.size();
        if (count == lastRecipeCount && !groups.isEmpty()) {
            return;
        }
        compile(mc.level.recipeAccess());
        lastRecipeCount = count;
    }
    private static void compile(RecipeAccess access) {
        groups.clear();
        for (Map.Entry<Identifier, IArcaneresearchRecipe> e : CommonInternals.craftingRecipeCatalog.entrySet()) {
            addCatalogGroup(e.getKey(), e.getValue() == null ? null : e.getValue().getGroup());
        }
        for (Map.Entry<Identifier, Object> e : CommonInternals.craftingRecipeCatalogFake.entrySet()) {
            Object recipe = e.getValue();
            String group = null;
            if (recipe instanceof IArcaneresearchRecipe arcaneRecipe) {
                group = arcaneRecipe.getGroup();
            }
            addCatalogGroup(e.getKey(), group);
        }
    }
    private static void addCatalogGroup(Identifier id, String group) {
        if (group == null || group.trim().isEmpty() || !group.contains(":")) {
            return;
        }
        groups.computeIfAbsent(group, k -> new ArrayList<>()).add(id);
    }
}
