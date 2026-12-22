package arcaneresearch.client.lib;

/**
 * Aspect notification fade curve, extracted from 1.20.1's
 * {@code NotifyHandler.renderAspectHUD} so it can be simulated in tests.
 */
public final class NotificationAlpha {
    /** Progress at which the fade-in ends ({@code 0.3}). */
    public static final double FADE_IN_END = 0.30000001192092896D;
    /** Progress at which the fade-out starts ({@code 0.66}). */
    public static final double FADE_OUT_START = 0.6600000262260437D;
    /** Length of the fade-out ({@code 0.34}). */
    public static final double FADE_OUT_SPAN = 0.3400000035762787D;

    private NotificationAlpha() {
    }

    /** {@return the icon alpha for flight progress {@code t}, in {@code [0, 1]}} */
    public static float at(double t) {
        float alpha = 1.0F;
        if (t < FADE_IN_END) {
            alpha = (float) (t / FADE_IN_END);
        } else if (t > FADE_OUT_START) {
            alpha = (float) (1.0D - (t - FADE_OUT_START) / FADE_OUT_SPAN);
        }
        return alpha;
    }
}
