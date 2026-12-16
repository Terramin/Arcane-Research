package arcaneresearch.common.items.consumables;





public final class SanitySoapRules {

     
    public static final int USE_DURATION = 100;
     
    public static final int USE_THRESHOLD = 95;

     
    public static final int BASE_CLEANSED = 1;

    private SanitySoapRules() {
    }





    public static boolean isComplete(int heldTicks) {
        return heldTicks > USE_THRESHOLD;
    }








    public static int cleansedAmount(boolean warpWard, boolean inPurifyingFluid) {
        int amount = BASE_CLEANSED;
        if (warpWard) {
            amount++;
        }
        if (inPurifyingFluid) {
            amount++;
        }
        return amount;
    }
}
