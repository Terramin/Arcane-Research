package arcaneresearch.client.lib;

/**
 * Pure GUI colour helpers shared by the HUD and the arcane workbench.
 */
public final class GuiTints {
    /** Alpha used by 1.20.1 for the workbench crystal glow ({@code 0.33}). */
    public static final int GLOW_ALPHA = 0x54;

    private GuiTints() {
    }

    /**
     * {@return the additive glow tint for an aspect colour}: keeps the RGB
     * channels and puts 0.33 into the alpha channel, as an explicit
     * {@code 0xAARRGGBB} value.
     */
    public static int glowTint(int rgb) {
        return (GLOW_ALPHA << 24) | (rgb & 0xFFFFFF);
    }
}
