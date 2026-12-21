package arcaneresearch.common.lib.scan;

/**
 * The client-side study timer shared by the world scan and the inventory
 * scan.
 *
 * <p>It only tracks a stable key and a tick count; it never touches the
 * wallet or the world. The owner decides what to do on
 * {@link State#COMPLETE} (send the request, play the sound, launch the HUD
 * animation).</p>
 *
 * <p>Invariant: the timer resets whenever the aimed key changes, so a scan
 * can never complete for a target the player stopped looking at.</p>
 */
public final class ScanStudyTracker {

    /** Ticks of continuous aim required before a scan completes. */
    public static final int STUDY_TICKS = 20;

    public enum State {
        /** Nothing aimed at; the tracker is reset. */
        IDLE,
        /** Aiming at a target; keep ticking. */
        PROGRESS,
        /** The target was held long enough; the tracker just reset. */
        COMPLETE
    }

    private String key = "";
    private int ticks;

    /** @return the current stable key, "" when idle */
    public String key() {
        return key;
    }

    /** @return ticks elapsed for the current key */
    public int ticks() {
        return ticks;
    }

    public void reset() {
        key = "";
        ticks = 0;
    }

    /**
     * Advances the timer one client tick.
     *
     * @param aimedKey the current target steady key, "" when none
     */
    public State update(String aimedKey) {
        if (aimedKey == null || aimedKey.isEmpty()) {
            reset();
            return State.IDLE;
        }
        if (!aimedKey.equals(key)) {
            key = aimedKey;
            ticks = 0;
            return State.PROGRESS;
        }
        ticks++;
        if (ticks >= STUDY_TICKS) {
            reset();
            return State.COMPLETE;
        }
        return State.PROGRESS;
    }
}
