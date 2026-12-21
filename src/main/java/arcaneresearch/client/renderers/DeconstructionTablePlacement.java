package arcaneresearch.client.renderers;

/** Shared position of the thaumometer standing on the deconstruction table. */
public final class DeconstructionTablePlacement {
    // The thaumometer's ground transform already centres the model on its origin
    // (translation 2 = 0.5 * scale 0.25), so no extra offset is needed.
    public static final float SCALE = 0.640625F * 0.35F / 0.25F;
    public static final float OFFSET = 0.0F;
    public static final float X = 0.5F + OFFSET;
    public static final float Y = 1.024F + OFFSET;
    public static final float Z = 0.5F + OFFSET;

    private DeconstructionTablePlacement() {
    }
}
