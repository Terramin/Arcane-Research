package arcaneresearch.common.tiles.crafting;





public final class CrucibleRules {

     
    public static final int HEAT_MAX = 200;
     
    public static final int BOIL_HEAT = 151;
     
    public static final int COOL_SYNC_HEAT = 149;
     
    public static final int WATER_PER_CRAFT = 50;
     
    public static final int ASPECT_LIMIT = 500;
     
    public static final int TANK_CAPACITY = 1000;
     
    public static final int SPILL_INTERVAL = 100;
     
    public static final long COUNTER_AFTER_CRAFT = -250L;
     
    public static final long COUNTER_AFTER_ABSORB = -150L;
     
    public static final long COUNTER_INITIAL = -100L;

    private CrucibleRules() {
    }

     
    public static int heatDelta(boolean hasWater, boolean heatSource, int heat) {
        if (hasWater) {
            if (heatSource && heat < HEAT_MAX) {
                return 1;
            }
            if (!heatSource && heat > 0) {
                return -1;
            }
        } else if (heat > 0) {
            return -1;
        }
        return 0;
    }





    public static boolean shouldSyncHeat(int previous, int heat, boolean hasWater, boolean heatSource) {
        return (previous < BOIL_HEAT && heat >= BOIL_HEAT)
                || (hasWater && !heatSource && heat == COOL_SYNC_HEAT);
    }

     
    public static boolean isHeated(int heat) {
        return heat >= BOIL_HEAT;
    }

     
    public static boolean shouldSpill(int vis) {
        return vis > ASPECT_LIMIT;
    }

     
    public static float fluidHeight(int water, int vis) {
        float base = 0.3f + 0.5f * Math.min(Math.max(water, 0), TANK_CAPACITY) / (float) TANK_CAPACITY;
        float out = base + Math.max(vis, 0) / (float) ASPECT_LIMIT * (1.0f - base);
        if (out > 1.0f) {
            out = 1.001f;
        }
        if (out == 1.0f) {
            out = 0.9999f;
        }
        return out;
    }

     
    public static float spillPollution(boolean flux) {
        return flux ? 1.0f : 0.25f;
    }
}
