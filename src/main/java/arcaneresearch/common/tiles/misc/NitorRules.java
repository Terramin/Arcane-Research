package arcaneresearch.common.tiles.misc;





public final class NitorRules {

     
    public static final int CORE_INTERVAL = 10;
     
    public static final double FLAME_Y = 0.45;
     
    public static final double CORE_Y = 0.49;
     
    public static final double FLAME_POS_JITTER = 0.025;
     
    public static final double FLAME_VX_JITTER = 0.0025;
     
    public static final double FLAME_VY_SPEED = 0.06;
     
    public static final int FLAME_AGE = 10;
     
    public static final int FLAME_AGE_JITTER = 5;
     
    public static final int CORE_AGE = 10;
     
    public static final float FLAME_ALPHA = 0.66f;
     
    public static final int LIGHT = 15;
     
    public static final double SHAPE_MIN = 0.33000001311302185;
    public static final double SHAPE_MAX = 0.6600000262260437;

    private NitorRules() {
    }

     
    public enum RenderKind {
        ADDITIVE,
        NORMAL,
        ADDITIVE_NO_DEPTH,
        NORMAL_NO_DEPTH
    }







    public static RenderKind renderKind(int layer) {
        return switch (layer) {
            case 0, 4 -> RenderKind.ADDITIVE;
            case 2 -> RenderKind.ADDITIVE_NO_DEPTH;
            case 3 -> RenderKind.NORMAL_NO_DEPTH;
            default -> RenderKind.NORMAL;
        };
    }







    public static boolean isLit(boolean waterlogged) {
        return !waterlogged;
    }

     
    public static int lightLevel(boolean waterlogged) {
        return isLit(waterlogged) ? LIGHT : 0;
    }

     
    public static boolean shouldDrawCore(int count) {
        return count % CORE_INTERVAL == 0;
    }

     
    public static double flameOffset(double gaussian) {
        return gaussian * FLAME_POS_JITTER;
    }

     
    public static double flameVelocity(double gaussian) {
        return gaussian * FLAME_VX_JITTER;
    }

     
    public static double flameRise(float random) {
        return random * FLAME_VY_SPEED;
    }
}
