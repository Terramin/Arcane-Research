package arcaneresearch.client.fx.particles;

/**
 * Pure colour math for particles tinted by item or block colours.
 * Channels are multiplied exactly like 1.20.1's
 * {@code ItemColors}/{@code BlockColors} consumers did.
 */
public final class ParticleTint {
    private ParticleTint() {
    }

    /** {@return {@code base} scaled by the red channel of {@code argb}} */
    public static float red(float base, int argb) {
        return base * ((argb >> 16) & 0xFF) / 255.0f;
    }

    /** {@return {@code base} scaled by the green channel of {@code argb}} */
    public static float green(float base, int argb) {
        return base * ((argb >> 8) & 0xFF) / 255.0f;
    }

    /** {@return {@code base} scaled by the blue channel of {@code argb}} */
    public static float blue(float base, int argb) {
        return base * (argb & 0xFF) / 255.0f;
    }

    /** {@return the RGB part of an ARGB tint as {@code 0xRRGGBB}} */
    public static int rgb(int argb) {
        return argb & 0xFFFFFF;
    }
}
