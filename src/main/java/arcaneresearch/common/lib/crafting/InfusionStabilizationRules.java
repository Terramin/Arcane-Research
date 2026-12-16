package arcaneresearch.common.lib.crafting;

 
public final class InfusionStabilizationRules {

    private static final double DIMINISHING_FACTOR = 0.75;

     
    public static float diminishingReturns(float base, int previousCount) {
        return previousCount > 0
                ? (float) (base * Math.pow(DIMINISHING_FACTOR, previousCount))
                : base;
    }

    public record PairResult(float delta, boolean problem) {
    }








    public static PairResult pair(float first, float second, boolean matched,
                                  boolean customPenalty, float customPenaltyValue) {
        if (matched && !customPenalty) {
            return new PairResult(first, false);
        }
        if (customPenalty) {
            return new PairResult(-customPenaltyValue, true);
        }
        return new PairResult(-Math.max(first, second), true);
    }

    private InfusionStabilizationRules() {
    }
}
