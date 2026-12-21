package arcaneresearch.common.lib.scan;

/**
 * The one source of the thaumometer hand swing factor.
 *
 * <p>The hand renderer must suppress the vanilla swing while the thaumometer
 * is being used and for a short window around the start/end of the use, so
 * the lens does not jump. This class keeps that state machine pure and
 * testable; the renderer only consumes {@link #swing}.</p>
 */
public final class ScanHandAnimation {

    /** Kept from the original hand renderer. */
    public static final int SWING_QUIET_TICKS = 8;

    private int useStartTick = -1000;
    private int useEndTick = -1000;
    private boolean wasUsing;
    private boolean wasDown;

    /**
     * @param tickCount player tick counter
     * @param useDown   whether the use key is held with a thaumometer
     * @param using     whether the player is actually using the thaumometer
     * @param rawSwing  the event's swing progress
     * @return the swing progress to render with (0 while quiet)
     */
    public float swing(int tickCount, boolean useDown, boolean using, float rawSwing) {
        if (useDown && !wasDown) {
            useStartTick = tickCount;
        }
        wasDown = useDown;
        if (!using && wasUsing) {
            useEndTick = tickCount;
        }
        wasUsing = using;
        boolean inWindow = tickCount - useStartTick < SWING_QUIET_TICKS
                || tickCount - useEndTick < SWING_QUIET_TICKS;
        return (using || inWindow) ? 0.0F : rawSwing;
    }

    /** Forget the tracked state (hand switched, world unloaded, ...). */
    public void reset() {
        useStartTick = -1000;
        useEndTick = -1000;
        wasUsing = false;
        wasDown = false;
    }
}
