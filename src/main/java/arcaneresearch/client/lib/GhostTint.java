package arcaneresearch.client.lib;

public final class GhostTint {
    public static final float TINT_RED = 0.85F;
    public static final float TINT_GREEN = 0.72F;
    public static final float TINT_BLUE = 1.0F;

    private GhostTint() {
    }

    public static int color(int tint, float alpha) {
        int base = tint == -1 ? 0xFFFFFFFF : tint;
        int a = clamp((int) (((base >>> 24) & 0xFF) * alpha));
        int r = clamp((int) (((base >>> 16) & 0xFF) * TINT_RED));
        int g = clamp((int) (((base >>> 8) & 0xFF) * TINT_GREEN));
        int b = clamp((int) ((base & 0xFF) * TINT_BLUE));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Standard alpha fade: keeps the tint's RGB and scales its alpha, as
     * 1.20.1's shader colour did. Always returns an explicit {@code 0xAARRGGBB}.
     */
    public static int fade(int tint, float alpha) {
        int base = tint == -1 ? 0xFFFFFFFF : tint;
        int a = clamp((int) (((base >>> 24) & 0xFF) * alpha));
        return (a << 24) | (base & 0xFFFFFF);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
