package arcaneresearch.common.lib.crafting;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure JVM simulation tests for the v17 / v18 / optimized JEI aspect-source algorithms.
 * No Minecraft, JEI, ForgeRegistries, or ItemStack required; proves no-regression
 * and complexity differences on synthetic recipe graphs.
 */
@DisplayName("JEI aspect-sources simulation tests")
class JeiAspectSourcesSimulationTest {

    /** Synthetic recipe: output item + ingredient item ids + vis. */
    record SimRecipe(String id, String output, List<String> ingredients, int vis) {
        SimRecipe(String id, String output, List<String> ingredients) { this(id, output, ingredients, 0); }
    }

    /** Synthetic modpack. */
    static final class Sim {
        final List<String> items;
        final List<SimRecipe> recipes;
        final Map<String, Set<String>> registered; // registered aspects item -> aspects
        final Map<String, Set<String>> bonus;      // synthetic bonus aspects item -> aspects

        Sim(List<String> items, List<SimRecipe> recipes, Map<String, Set<String>> registered) {
            this(items, recipes, registered, Map.of());
        }

        Sim(List<String> items, List<SimRecipe> recipes, Map<String, Set<String>> registered,
            Map<String, Set<String>> bonus) {
            this.items = items;
            this.recipes = recipes;
            this.registered = registered;
            this.bonus = bonus;
        }
    }

    static final class Counters {
        int recipeIterations;     // outer iterations over recipe list
        int outputChecks;         // output item equality checks
        int candidateChecks;      // iterations over producing candidates
        int historySerializations;// synthetic `sc.save(...).toString()` count
        int allocations;          // synthetic list/map allocations in hot path
    }

    // ---------- v17: cheap registered-only index ----------

    static List<Set<String>> v17Sources(Sim sim, Counters c) {
        List<Set<String>> out = new ArrayList<>();
        for (String item : sim.items) {
            Set<String> aspects = sim.registered.getOrDefault(item, Set.of());
            if (!aspects.isEmpty()) {
                out.add(new LinkedHashSet<>(aspects));
            }
        }
        return out;
    }

    // ---------- v18 unoptimized: per unknown item scan all recipes + recursion ----------

    static List<Set<String>> v18UnoptimizedSources(Sim sim, Counters c) {
        List<Set<String>> out = new ArrayList<>();
        for (String item : sim.items) {
            Set<String> aspects = resolveV18(item, sim, new LinkedHashSet<>(), null, false, c);
            if (!aspects.isEmpty()) {
                out.add(aspects);
            }
        }
        return out;
    }

    // ---------- optimized v18-preserving: lazy recipe-output index + no per-item full scan ----------

    static List<Set<String>> optimizedSources(Sim sim, Counters c) {
        Map<String, List<SimRecipe>> outputIndex = buildRecipeOutputIndex(sim, c); // O(M), once, lazy
        List<Set<String>> out = new ArrayList<>();
        for (String item : sim.items) {
            Set<String> aspects = resolveV18(item, sim, new LinkedHashSet<>(), outputIndex, true, c);
            if (!aspects.isEmpty()) {
                out.add(aspects);
            }
        }
        return out;
    }

    static Map<String, List<SimRecipe>> buildRecipeOutputIndex(Sim sim, Counters c) {
        Map<String, List<SimRecipe>> map = new HashMap<>();
        for (SimRecipe r : sim.recipes) {
            c.recipeIterations++; // one O(M) build, not per item
            if (r.output() == null) continue;
            map.computeIfAbsent(r.output(), k -> new ArrayList<>()).add(r);
        }
        return map;
    }

    static Set<String> resolveV18(String item, Sim sim, Set<String> history,
                                  Map<String, List<SimRecipe>> outputIndex,
                                  boolean indexed, Counters c) {
        Set<String> registered = sim.registered.get(item);
        Set<String> result = new LinkedHashSet<>(registered == null ? Set.of() : registered);
        if (registered == null) { // generateTags fallback for unknown items
            if (!history.add(item)) {
                return Set.of(); // recursion guard; no infinite recursion
            }
            c.historySerializations++; // sc.save(...).toString()
            List<SimRecipe> candidates;
            if (indexed) {
                candidates = outputIndex.getOrDefault(item, List.of()); // O(1)
            } else {
                candidates = new ArrayList<>();
                for (SimRecipe r : sim.recipes) { // ORIGINAL v18: scan all M per unknown item
                    c.recipeIterations++;
                    c.outputChecks++;
                    if (r.output() != null && r.output().equals(item)) {
                        candidates.add(r);
                    }
                }
            }
            int bestSize = Integer.MAX_VALUE;
            Set<String> best = Set.of();
            for (SimRecipe r : candidates) {
                c.candidateChecks++;
                c.allocations++;
                Set<String> ph = new LinkedHashSet<>();
                for (String ingredient : r.ingredients()) {
                    ph.addAll(resolveV18(ingredient, sim, history, outputIndex, indexed, c));
                }
                if (r.vis() > 0) { ph.add("praecantatio"); }
                ph.removeIf(a -> a.isEmpty());
                if (ph.size() < bestSize && !ph.isEmpty()) { bestSize = ph.size(); best = ph; }
            }
            result.addAll(best);
        }
        // synthetic getBonusTags (not present in v17, present in v18)
        result.addAll(sim.bonus.getOrDefault(item, Set.of()));
        // synthetic cap + cull: no ENTROPY injection; non-null; no infinite recursion
        result.removeIf(a -> a == null || a.isEmpty());
        return result;
    }

    // ---------------------------------------------------------------- tests

    @Test
    @DisplayName("optimized v18 output equals v18-unoptimized output on same synthetic pack")
    void outputNoRegression() {
        Sim sim = samplePack();
        Counters v18 = new Counters();
        Counters opt = new Counters();
        List<Set<String>> unoptimized = v18UnoptimizedSources(sim, v18);
        List<Set<String>> optimized = optimizedSources(sim, opt);
        assertEquals(unoptimized, optimized);
    }

    @Test
    @DisplayName("optimized removes O(N_unknown * M) recipe scanning")
    void complexityImprovement() {
        Sim sim = samplePack();
        Counters v18 = new Counters();
        Counters opt = new Counters();
        v18UnoptimizedSources(sim, v18);
        optimizedSources(sim, opt);
        assertTrue(v18.recipeIterations > 0);
        // v18 scans all M for every unknown item; optimized builds index once O(M) + O(candidates)
        assertTrue(opt.recipeIterations < v18.recipeIterations,
                "optimized recipeIterations=" + opt.recipeIterations + " vs v18=" + v18.recipeIterations);
        assertTrue(opt.outputChecks < v18.outputChecks,
                "optimized outputChecks=" + opt.outputChecks + " vs v18=" + v18.outputChecks);
    }

    @Test
    @DisplayName("v17 is cheapest registered-only but lacks v18 inferred aspects")
    void v17Comparison() {
        Sim sim = samplePack();
        Counters v17 = new Counters();
        Counters v18 = new Counters();
        List<Set<String>> v17Out = v17Sources(sim, v17);
        List<Set<String>> v18Out = v18UnoptimizedSources(sim, v18);
        assertEquals(0, v17.recipeIterations);
        assertTrue(v18.recipeIterations > 0);
        // v18 can include inferred aspects for unknown items; v17 cannot. no no-regression claim vs v17.
        // but optimized preserves v18 semantics:
        assertEquals(v18Out, optimizedSources(sim, new Counters()));
    }

    @Test
    @DisplayName("unknown items produce no synthetic ENTROPY and no crash")
    void unknownNoEntropy() {
        Sim sim = new Sim(List.of("minecraft:unknown"), List.of(), Map.of());
        List<Set<String>> out = optimizedSources(sim, new Counters());
        assertTrue(out.isEmpty());
        assertEquals(Set.of(), resolveV18("minecraft:unknown", sim, new LinkedHashSet<>(),
                buildRecipeOutputIndex(sim, new Counters()), true, new Counters()));
    }

    @Test
    @DisplayName("registered aspects are preserved and bonus aspects are added in v18 path")
    void registeredAndBonus() {
        Map<String, Set<String>> registered = new LinkedHashMap<>();
        registered.put("minecraft:diamond", Set.of("vitreus", "metallum"));
        Map<String, Set<String>> bonus = new LinkedHashMap<>();
        bonus.put("minecraft:diamond", Set.of("instrumentum"));
        Sim sim = new Sim(List.of("minecraft:diamond"), List.of(), registered, bonus);
        Set<String> aspects = resolveV18("minecraft:diamond", sim, new LinkedHashSet<>(),
                buildRecipeOutputIndex(sim, new Counters()), true, new Counters());
        assertTrue(aspects.contains("vitreus"));
        assertTrue(aspects.contains("metallum"));
        assertTrue(aspects.contains("instrumentum"));
        assertFalse(aspects.contains("perditio")); // no ENTROPY fallback
    }

    @Test
    @DisplayName("recipe inference picks smallest positive result and uses known ingredients")
    void recipeInference() {
        List<SimRecipe> recipes = List.of(
                new SimRecipe("r1", "minecraft:diamond_block", List.of("minecraft:diamond"), 0),
                new SimRecipe("r2", "minecraft:diamond_block", List.of("minecraft:diamond", "minecraft:diamond", "minecraft:diamond"), 0)
        );
        Map<String, Set<String>> registered = Map.of("minecraft:diamond", Set.of("vitreus"));
        Sim sim = new Sim(List.of("minecraft:diamond_block", "minecraft:diamond"), recipes, registered);
        Set<String> aspects = resolveV18("minecraft:diamond_block", sim, new LinkedHashSet<>(),
                buildRecipeOutputIndex(sim, new Counters()), true, new Counters());
        assertTrue(aspects.contains("vitreus"));
    }

    @Test
    @DisplayName("cycles are guarded by history and do not recurse infinitely")
    void cycleGuard() {
        List<SimRecipe> recipes = List.of(
                new SimRecipe("a_to_b", "b", List.of("a")),
                new SimRecipe("b_to_a", "a", List.of("b"))
        );
        Sim sim = new Sim(List.of("a", "b"), recipes, Map.of());
        // must terminate
        assertDoesNotThrow(() -> optimizedSources(sim, new Counters()));
    }

    @Test
    @DisplayName("recipeOutputIndex preserves per-output order and skips null/empty outputs")
    void recipeOutputIndexOrder() {
        List<SimRecipe> recipes = new ArrayList<>();
        recipes.add(new SimRecipe("x1", "x", List.of("a")));
        recipes.add(new SimRecipe("y1", "y", List.of("b")));
        recipes.add(new SimRecipe("x2", "x", List.of("c")));
        recipes.add(new SimRecipe("nullout", null, List.of("d")));
        Sim sim = new Sim(List.of(), recipes, Map.of());
        Map<String, List<SimRecipe>> idx = buildRecipeOutputIndex(sim, new Counters());
        assertEquals(List.of("x1", "x2"), idx.get("x").stream().map(SimRecipe::id).toList());
        assertEquals(List.of("y1"), idx.get("y").stream().map(SimRecipe::id).toList());
        assertFalse(idx.containsKey(null));
        assertFalse(idx.containsKey(""));
        assertEquals(2, idx.size());
    }

    @Test
    @DisplayName("invalidation discards cached sources and rebuilds (simulated reload)")
    void invalidationSimulation() {
        // pure simulation of dirty flag; actual class tested in AspectSourcesCategoryWiringTest
        boolean sourcesDirty = true;
        List<Set<String>> cached = null;
        Sim sim = samplePack();
        // lazy build
        if (cached == null || sourcesDirty) { cached = optimizedSources(sim, new Counters()); sourcesDirty = false; }
        List<Set<String>> first = cached;
        assertSame(first, cached); // second call would return cached
        // invalidate
        sourcesDirty = true; cached = null;
        assertNull(cached);
        assertTrue(sourcesDirty);
        if (cached == null || sourcesDirty) { cached = optimizedSources(sim, new Counters()); sourcesDirty = false; }
        assertEquals(first, cached);
        assertNotSame(first, cached);
    }

    static Sim samplePack() {
        List<SimRecipe> recipes = new ArrayList<>();
        // unknown output produced by known vanilla ingredient
        recipes.add(new SimRecipe("unknown_block", "mod:unknown_block", List.of("minecraft:diamond"), 4));
        // chain
        recipes.add(new SimRecipe("mod:a", "mod:a", List.of("minecraft:diamond")));
        recipes.add(new SimRecipe("mod:b", "mod:b", List.of("mod:a")));
        recipes.add(new SimRecipe("mod:b2", "mod:b", List.of("minecraft:diamond", "minecraft:diamond")));
        // cycle
        recipes.add(new SimRecipe("cycle1", "mod:cycle_a", List.of("mod:cycle_b")));
        recipes.add(new SimRecipe("cycle2", "mod:cycle_b", List.of("mod:cycle_a")));
        // noise
        for (int i = 0; i < 32; i++) {
            recipes.add(new SimRecipe("noise" + i, "mod:noise" + i, List.of("minecraft:stone")));
        }
        Map<String, Set<String>> registered = new HashMap<>();
        registered.put("minecraft:diamond", Set.of("vitreus", "metallum"));
        registered.put("minecraft:stone", Set.of("terra"));
        registered.put("minecraft:known", Set.of("aer"));
        List<String> items = new ArrayList<>();
        items.add("minecraft:diamond");
        items.add("minecraft:stone");
        items.add("minecraft:known");
        items.add("minecraft:unknown_no_recipe");
        items.add("mod:unknown_block");
        items.add("mod:a");
        items.add("mod:b");
        items.add("mod:cycle_a");
        items.add("mod:cycle_b");
        for (int i = 0; i < 32; i++) items.add("mod:noise" + i);
        return new Sim(items, recipes, registered);
    }
}
