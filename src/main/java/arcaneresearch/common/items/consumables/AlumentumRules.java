package arcaneresearch.common.items.consumables;





public final class AlumentumRules {

    public static final int STACK_SIZE = 64;
     
    public static final int BURN_TIME = 4800;
     
    public static final float THROW_POWER = 2.0f;
    public static final float THROW_INACCURACY = 0.4f;
    public static final float THROW_ANGLE = -5.0f;
     
    public static final float VELOCITY = 0.75f;
    public static final float GRAVITY = 0.03f;
    public static final float EXPLOSION_RADIUS = 1.1f;
    public static final boolean EXPLOSION_FLAMING = true;
    public static final float SOUND_VOLUME = 0.3f;
    public static final float SOUND_PITCH_BASE = 0.4f;
    public static final float SOUND_PITCH_SPREAD = 0.4f;
    public static final int FX_SAMPLES = 3;
    public static final float FX_JITTER = 0.0125f;

    private AlumentumRules() {
    }

     
    public static float soundPitch(float random) {
        return SOUND_PITCH_BASE / (random * SOUND_PITCH_SPREAD + 0.8f);
    }

     
    public static double trailCoefficient(int sample) {
        return sample / (double) FX_SAMPLES;
    }

     
    public static float trailJitter(float random) {
        return FX_JITTER * (random - 0.5f);
    }
}
