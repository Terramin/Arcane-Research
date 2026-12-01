package arcaneresearch.common.lib.crafting;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simulation benchmark. Does NOT assert wall-clock time (CI noise); asserts
 * operation counts and output equality. Can also be run as:
 *   gradlew test --tests arcaneresearch.common.lib.crafting.JeiAspectSourcesSimulationBenchmarkTest
 *   or java ... JeiAspectSourcesSimulationBenchmarkTest (main)
 */
@DisplayName("JEI aspect-sources simulation benchmark")
class JeiAspectSourcesSimulationBenchmarkTest {

    private static final int DEFAULT_ITEMS = 4_096;
    private static final int DEFAULT_RECIPES = 16_384;
    private static final int UNKNOWN_RATIO_PERCENT = 50;
    private static final int NOISE_RECIPES = 64;

    @Test
    @DisplayName("simulation benchmark prints op counts and proves no output regression")
    void simulationBenchmark() {
        BenchmarkResult result = runBenchmark(DEFAULT_ITEMS, DEFAULT_RECIPES, UNKNOWN_RATIO_PERCENT, NOISE_RECIPES);
        System.out.println(result.render());

        assertEquals(result.v18Output, result.optimizedOutput, "optimized output must equal v18-unoptimized output");
        assertTrue(result.optimizedRecipeIterations < result.v18RecipeIterations,
                "optimized recipeIterations=" + result.optimizedRecipeIterations
                        + " vs v18=" + result.v18RecipeIterations);
        assertTrue(result.optimizedOutputChecks < result.v18OutputChecks,
                "optimized outputChecks=" + result.optimizedOutputChecks
                        + " vs v18=" + result.v18OutputChecks);
        assertTrue(result.optimizedRecipeIterations <= result.totalRecipes + result.optimizedCandidateChecks,
                "optimized outer recipe scan should be O(M)+O(candidates), got " + result.optimizedRecipeIterations);
        assertTrue(result.v17RecipeIterations == 0, "v17 registered-only index does not scan recipes");
        assertTrue(result.optimizedHistorySerializations <= result.v18HistorySerializations);
    }

    public static void main(String[] args) {
        int items = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_ITEMS;
        int recipes = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_RECIPES;
        int unknown = args.length > 2 ? Integer.parseInt(args[2]) : UNKNOWN_RATIO_PERCENT;
        BenchmarkResult result = runBenchmark(items, recipes, unknown, NOISE_RECIPES);
        System.out.println(result.render());
        if (!result.v18Output.equals(result.optimizedOutput)) {
            throw new IllegalStateException("output regression: v18 != optimized");
        }
    }

    static BenchmarkResult runBenchmark(int items, int recipes, int unknownRatioPercent, int noiseRecipes) {
        JeiAspectSourcesSimulationTest.Sim sim = makePack(items, recipes, unknownRatioPercent, noiseRecipes);

        JeiAspectSourcesSimulationTest.Counters v17 = new JeiAspectSourcesSimulationTest.Counters();
        JeiAspectSourcesSimulationTest.Counters v18 = new JeiAspectSourcesSimulationTest.Counters();
        JeiAspectSourcesSimulationTest.Counters opt = new JeiAspectSourcesSimulationTest.Counters();

        // warm + measure op counts (not wall time)
        var v17Out = JeiAspectSourcesSimulationTest.v17Sources(sim, v17);
        var v18Out = JeiAspectSourcesSimulationTest.v18UnoptimizedSources(sim, v18);
        var optOut = JeiAspectSourcesSimulationTest.optimizedSources(sim, opt);

        return new BenchmarkResult(
                items, recipes, sim.recipes.size(),
                v17.recipeIterations, v18.recipeIterations, opt.recipeIterations,
                v17.outputChecks, v18.outputChecks, opt.outputChecks,
                v18.historySerializations, opt.historySerializations,
                v18.candidateChecks, opt.candidateChecks,
                v18.allocations, opt.allocations,
                v18Out, optOut
        );
    }

    static JeiAspectSourcesSimulationTest.Sim makePack(int items, int recipes, int unknownRatioPercent, int noiseRecipes) {
        List<JeiAspectSourcesSimulationTest.SimRecipe> recipeList = new ArrayList<>();
        List<String> itemList = new ArrayList<>();

        // registered vanilla-ish ingredient
        itemList.add("minecraft:diamond");
        // noise recipes
        for (int i = 0; i < noiseRecipes; i++) {
            recipeList.add(new JeiAspectSourcesSimulationTest.SimRecipe(
                    "noise" + i, "mod:noise" + i, List.of("minecraft:diamond")));
        }
        // filler recipes to reach `recipes`
        int targetRecipes = Math.max(noiseRecipes, recipes);
        for (int i = recipeList.size(); i < targetRecipes; i++) {
            recipeList.add(new JeiAspectSourcesSimulationTest.SimRecipe(
                    "filler" + i, "mod:filler_out_" + i, List.of("minecraft:diamond")));
        }

        int unknownCount = items * unknownRatioPercent / 100;
        // unknown items WITH a producing recipe
        for (int i = 0; i < unknownCount; i++) {
            String out = "mod:unknown_produced_" + i;
            itemList.add(out);
            if (recipeList.size() < targetRecipes + unknownCount) {
                recipeList.add(new JeiAspectSourcesSimulationTest.SimRecipe(
                        "produce_" + i, out, List.of("minecraft:diamond"), 2));
            }
        }
        // unknown items WITHOUT any recipe
        for (int i = itemList.size(); i < items; i++) {
            itemList.add("mod:unknown_bare_" + i);
        }
        // registered items
        for (int i = 0; i < items / 4; i++) {
            String id = "mod:registered_" + i;
            itemList.add(id);
        }

        java.util.Map<String, java.util.Set<String>> registered = new java.util.HashMap<>();
        registered.put("minecraft:diamond", java.util.Set.of("vitreus", "metallum"));
        for (String id : itemList) {
            if (id.startsWith("mod:registered_")) {
                registered.put(id, java.util.Set.of("aer", "ordo"));
            }
        }

        return new JeiAspectSourcesSimulationTest.Sim(itemList, recipeList, registered);
    }

    record BenchmarkResult(
            int items, int requestedRecipes, int totalRecipes,
            int v17RecipeIterations, int v18RecipeIterations, int optimizedRecipeIterations,
            int v17OutputChecks, int v18OutputChecks, int optimizedOutputChecks,
            int v18HistorySerializations, int optimizedHistorySerializations,
            int v18CandidateChecks, int optimizedCandidateChecks,
            int v18Allocations, int optimizedAllocations,
            List<java.util.Set<String>> v18Output, List<java.util.Set<String>> optimizedOutput
    ) {
        String render() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== JEI aspect-sources simulation benchmark ===\n");
            sb.append("items=").append(items)
                    .append(" requestedRecipes=").append(requestedRecipes)
                    .append(" totalRecipes=").append(totalRecipes).append('\n');
            sb.append("recipeIterations: v17=").append(v17RecipeIterations)
                    .append(" v18=").append(v18RecipeIterations)
                    .append(" optimized=").append(optimizedRecipeIterations).append('\n');
            sb.append("outputChecks:     v17=").append(v17OutputChecks)
                    .append(" v18=").append(v18OutputChecks)
                    .append(" optimized=").append(optimizedOutputChecks).append('\n');
            sb.append("historySerializations: v18=").append(v18HistorySerializations)
                    .append(" optimized=").append(optimizedHistorySerializations).append('\n');
            sb.append("candidateChecks:  v18=").append(v18CandidateChecks)
                    .append(" optimized=").append(optimizedCandidateChecks).append('\n');
            sb.append("hotPathAspectListAllocations: v18=").append(v18Allocations)
                    .append(" optimized=").append(optimizedAllocations).append('\n');
            sb.append("recipeIterationSpeedup(v18/optimized)=")
                    .append(optimizedRecipeIterations == 0 ? "inf"
                            : String.format("%.2f", v18RecipeIterations / (double) optimizedRecipeIterations))
                    .append('\n');
            sb.append("outputChecksSpeedup(v18/optimized)=")
                    .append(optimizedOutputChecks == 0 ? "inf"
                            : String.format("%.2f", v18OutputChecks / (double) optimizedOutputChecks))
                    .append('\n');
            sb.append("outputEqual(v18==optimized)=").append(v18Output.equals(optimizedOutput)).append('\n');
            return sb.toString();
        }
    }
}

