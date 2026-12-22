package arcaneresearch.common.lib.utils;

public final class EntityMath {

    private EntityMath() {
    }

    public static float giantBrainyZombieEyeHeight(boolean baby, float scale) {
        return 1.74f * scale - (baby ? 0.81f : 0.0f);
    }

    public static float preScaleEyeHeight(boolean baby, float scale) {
        if (scale <= 0.0f) {
            return 0.0f;
        }
        return Math.max(0.0f, giantBrainyZombieEyeHeight(baby, scale) / scale);
    }

    public static double cultistAimDeltaY(double homeY, double entityY, double eyeHeight) {
        return homeY + 1.5 - entityY + eyeHeight;
    }
}
