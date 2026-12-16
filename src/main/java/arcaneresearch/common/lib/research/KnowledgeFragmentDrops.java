package arcaneresearch.common.lib.research;





public final class KnowledgeFragmentDrops {

     
    public static final float CULTIST_CHANCE = 0.10F;

     
    public static final float STRONGHOLD_LIBRARY_CHANCE = 0.20F;

     
    public static final float OTHER_CHEST_CHANCE = 0.04F;

    public static final int LIBRARY_MIN = 3;
    public static final int LIBRARY_MAX = 6;
    public static final int OTHER_MIN = 1;
    public static final int OTHER_MAX = 2;

    private KnowledgeFragmentDrops() {
    }

     
    public static boolean roll(float value, float chance) {
        return value >= 0.0F && value < chance;
    }

    public static boolean cultistDrop(float value) {
        return roll(value, CULTIST_CHANCE);
    }
}
