package arcaneresearch.common.tiles.crafting;






public final class ThaumatoriumRules {

     
    public static final int SUCTION = 128;
     
    public static final int REFRESH_INTERVAL = 40;
     
    public static final int CRAFT_INTERVAL = 5;
     
    public static final int VENT_DURATION = 7;
     
    public static final int BASE_RECIPE_SLOTS = 1;
     
    public static final int SLOTS_PER_BRAIN_BOX = 2;

    private ThaumatoriumRules() {
    }

     
    public static boolean isRefreshTick(int counter) {
        return counter % REFRESH_INTERVAL == 0;
    }

     
    public static boolean isCraftTick(int counter) {
        return counter % CRAFT_INTERVAL == 0;
    }

     
    public static int recipeCapacity(int brainBoxes) {
        int boxes = Math.max(brainBoxes, 0);
        if (boxes > (Integer.MAX_VALUE - BASE_RECIPE_SLOTS) / SLOTS_PER_BRAIN_BOX) {
            return Integer.MAX_VALUE;
        }
        return BASE_RECIPE_SLOTS + boxes * SLOTS_PER_BRAIN_BOX;
    }










    public static boolean canPullFrom(int y, boolean towardFacing, boolean down, boolean up) {
        return !towardFacing && !down && !(y == 0 && up);
    }

     
    public static boolean shouldDropContents(boolean moving, boolean sameBlock) {
        return !moving && !sameBlock;
    }





    public static boolean shouldDropBlockItem(boolean brassConversion) {
        return !brassConversion;
    }

     
    public static boolean isRecipeSlotValid(int slot, int recipeCount) {
        return slot >= 0 && slot < recipeCount;
    }

     
    public static boolean canAcceptEssence(int stored, int required) {
        return stored < required;
    }

     
    public static float ventSpeed(float randomValue) {
        if (!Float.isFinite(randomValue)) {
            return 0.0f;
        }
        return 0.1f - randomValue * 0.2f;
    }

     
    public static int normalizeMaxRecipes(int raw) {
        return Math.max(raw, BASE_RECIPE_SLOTS);
    }

     
    public static String normalizeOwner(String owner) {
        return owner == null ? "" : owner;
    }

     
    public static int trimCount(int size, int capacity) {
        return Math.max(0, size - Math.max(capacity, 0));
    }

     
    public static boolean canAddRecipe(int size, int capacity) {
        return size >= 0 && size < Math.max(capacity, 0);
    }

     
    public static int takeEssentia(int stored, int amount, boolean canOutput) {
        return canOutput && amount > 0 && stored >= amount ? amount : 0;
    }

     
    public static int acceptEssentia(int amount, boolean canInput) {
        return canInput && amount > 0 ? amount : 0;
    }

     
    public static int remainingEssentia(int required, int stored) {
        return Math.max(0, required - stored);
    }

     
    public static boolean isSatisfied(int required, int stored) {
        return remainingEssentia(required, stored) == 0;
    }

     
    public static boolean shouldReselectRecipe(int slot, int size,
                                               boolean recipeNull, boolean catalystMatches) {
        return !isRecipeSlotValid(slot, size) || recipeNull || !catalystMatches;
    }





    public static int[][] moveAttempts(int slot, int total) {
        if (slot == 0) {
            return new int[][]{{1, total}};
        }
        if (slot < 28) {
            return new int[][]{{0, 1}, {28, total}};
        }
        // Never include the source hotbar slot in a move range: moveItemStackTo would
        // merge the stack into itself and double its count.
        return new int[][]{{0, 1}, {1, 28}};
    }

     
    public static int recipeFingerprint(java.util.Collection<Integer> keyHashes) {
        int fingerprint = keyHashes.size() + 1;
        for (int hash : keyHashes) {
            fingerprint = 31 * fingerprint + hash;
        }
        return fingerprint;
    }
}
