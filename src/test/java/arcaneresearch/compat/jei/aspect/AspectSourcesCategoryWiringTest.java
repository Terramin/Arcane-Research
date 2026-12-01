package arcaneresearch.compat.jei.aspect;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AspectSourcesCategory cache/lazy-loading wiring without regression")
class AspectSourcesCategoryWiringTest {

    private static final Path SOURCE = Path.of("src", "main", "java",
            "arcaneresearch", "compat", "jei", "aspect", "AspectSourcesCategory.java");

    private static final Path PLUGIN = Path.of("src", "main", "java",
            "arcaneresearch", "compat", "jei", "ArcaneresearchJEIPlugin.java");

    private static final Path MANAGER = Path.of("src", "main", "java",
            "arcaneresearch", "common", "lib", "crafting", "ArcaneresearchCraftingManager.java");

    private static String strip(Path p) throws IOException {
        return Files.readString(p, StandardCharsets.UTF_8).replaceAll("\\s+", "");
    }

    @Test
    @DisplayName("useless cachedSources cache is removed; buildIndex returns fresh immutable outer list")
    void buildIndexCache() throws IOException {
        String src = strip(SOURCE);
        assertFalse(src.contains("cachedSources"));
        assertFalse(src.contains("sourcesDirty"));
        assertFalse(src.contains("publicstaticvoidinvalidate()"));
        assertTrue(src.contains("publicstaticList<Sources>buildIndex()"));
        assertTrue(src.contains("returnList.copyOf(computeIndex());"));
        assertTrue(src.contains("privatestaticList<Sources>computeIndex()"));
    }

    @Test
    @DisplayName("v18 unified getObjectTags(stack) is preserved, not reverted to v17 getObjectAspects")
    void unifiedGetObjectTagsPreserved() throws IOException {
        String src = strip(SOURCE);
        assertTrue(src.contains("ArcaneresearchCraftingManager.getObjectTags(stack)"));
        assertFalse(src.contains("AspectHelper.getObjectAspects(stack)"));
    }

    @Test
    @DisplayName("aspect sources paging PAGE_SIZE=18 and Sources lists remain JEI-readable")
    void pagingPreserved() throws IOException {
        String src = strip(SOURCE);
        assertTrue(src.contains("PAGE_SIZE=18"));
        assertTrue(src.contains("start+=PAGE_SIZE"));
        assertTrue(src.contains("newSources(entry.getKey(),newArrayList<>(items.subList(start,Math.min(start+PAGE_SIZE,size))))"));
        assertTrue(src.contains("RecipeIngredientRole.OUTPUT"));
        assertTrue(src.contains("addItemStack(stack)"));
    }

    @Test
    @DisplayName("JEI registerRecipes invalidates recipe cache before rebuilding, no useless sources cache")
    void registerRecipesInvalidates() throws IOException {
        String plugin = strip(PLUGIN);
        assertFalse(plugin.contains("AspectSourcesCategory.invalidate();"));
        assertTrue(plugin.contains("ArcaneresearchCraftingManager.invalidateCaches();"));
        assertTrue(plugin.contains("registration.addRecipes(ASPECT_SOURCES_TYPE,sources);"));
        // invalidation happens before buildIndex
        int inv = plugin.indexOf("ArcaneresearchCraftingManager.invalidateCaches();");
        int build = plugin.indexOf("AspectSourcesCategory.buildIndex()");
        assertTrue(inv >= 0);
        assertTrue(build > inv);
    }

    @Test
    @DisplayName("recipeOutputIndex is lazy, cached, O(M) once, and invalidated")
    void recipeOutputIndex() throws IOException {
        String mgr = strip(MANAGER);
        assertTrue(mgr.contains("privatestaticvolatilejava.util.Map<net.minecraft.world.item.Item,java.util.List<RecipeCandidate>>recipeOutputIndex;"));
        assertTrue(mgr.contains("publicstaticsynchronizedvoidinvalidateCaches(){recipeOutputIndex=null;}"));
        assertTrue(mgr.contains("privatestaticsynchronizedjava.util.Map<net.minecraft.world.item.Item,java.util.List<RecipeCandidate>>recipeOutputIndex(Levellevel)"));
        assertTrue(mgr.contains("built.computeIfAbsent(output.getItem(),k->newjava.util.ArrayList<>()).add(newRecipeCandidate(recipe,output));"));
        assertTrue(mgr.contains("recipeOutputIndex=built;returnbuilt;"));
        // generateTagsFromCraftingRecipes uses O(1) candidate lookup, not full getRecipes scan
        int method = mgr.indexOf("privatestaticAspectListgenerateTagsFromCraftingRecipes(");
        int end = mgr.indexOf("privatestaticAspectListgetAspectsFromIngredients(", method);
        String body = mgr.substring(method, end);
        assertTrue(body.contains("recipeOutputIndex(level).getOrDefault(stack.getItem(),java.util.List.of())"));
        assertFalse(body.contains("level.getRecipeManager().getRecipes()"));
        assertTrue(body.contains("for(RecipeCandidatecandidate:candidates)"));
        assertTrue(body.contains("ItemStackoutput=candidate.output();")); // getResultItem not called per candidate
        assertTrue(body.contains("output.getItem()!=stack.getItem()"));
    }

    @Test
    @DisplayName("v18 aspect semantics are not regressed")
    void v18SemanticsPreserved() throws IOException {
        String mgr = strip(MANAGER);
        assertTrue(mgr.contains("publicstaticfinalintOBJECT_ASPECT_CAP=10"));
        assertTrue(mgr.contains("returnAspectHelper.cullTags(capAspects(aspects,ASPECT_CAP),OBJECT_ASPECT_CAP);"));
        assertTrue(mgr.contains("getObjectTags(cat,history)"));
        assertTrue(mgr.contains("getObjectTags(stacks[0],history)"));
        assertTrue(mgr.contains("getObjectTags(remainder,history)"));
        assertTrue(mgr.contains("history.size()<100"));
        assertTrue(mgr.contains("returnret;"));
        assertFalse(mgr.contains("fallback.add(Aspect.ENTROPY,1)"));
        assertTrue(mgr.contains("AspectHelper.getObjectAspects(stack)"));
        assertTrue(mgr.contains("getBonusTags(stack,aspects)"));
    }
}
