package arcaneresearch.api.research.notes;

import javax.annotation.Nullable;

/**
 * Presentation thresholds of a research note, shared by the item tooltip, the
 * hand renderer and the cognition table screen.
 *
 * <p>These are the only places where a raw progress value is compared with a
 * magic number; consumers ask this class instead of re-deriving thresholds.
 * All colours used by the renderers are explicit {@code 0xAARRGGBB} values.</p>
 */
public final class NoteDisplay {
    /** Progress at which the research name is no longer scrambled. */
    public static final float IDENTIFIED_PROGRESS = 0.2F;
    /** Progress at which the note text is no longer scrambled. */
    public static final float TEXT_REVEALED_PROGRESS = 0.5F;
    /** Progress at which an aspect icon is drawn instead of the question mark. */
    public static final float ASPECT_VISIBLE_PROGRESS = 0.3F;
    /** Progress at which the aspect completion percentage is drawn. */
    public static final float ASPECT_PERCENT_PROGRESS = 0.333332F;
    /** Progress at which the table diagram reveals every aspect icon. */
    public static final float DIAGRAM_REVEALED_PROGRESS = 0.75F;

    private NoteDisplay() {
    }

    /**
     * @param data          note value
     * @param discoveryItem true for the discovery item, which is identified
     *                      even when it carries no aspect requirements
     * @return true when the research name may be shown
     */
    public static boolean isIdentified(@Nullable NoteData data, boolean discoveryItem) {
        if (data == null) {
            return false;
        }
        return discoveryItem || data.revealed() || data.progress() >= IDENTIFIED_PROGRESS;
    }

    /** @return true when the note text may be shown instead of galactic letters */
    public static boolean isTextRevealed(@Nullable NoteData data) {
        return data != null && data.progress() >= TEXT_REVEALED_PROGRESS;
    }

    /** @return true when the aspect icon may be shown instead of the question mark */
    public static boolean isAspectVisible(@Nullable NoteData.AspectRequirement requirement) {
        return requirement != null && requirement.progress() >= ASPECT_VISIBLE_PROGRESS;
    }

    /** @return true when the aspect completion percentage may be drawn */
    public static boolean isAspectPercentVisible(@Nullable NoteData.AspectRequirement requirement) {
        return requirement != null && requirement.progress() >= ASPECT_PERCENT_PROGRESS;
    }

    /** @return completion percentage of one aspect, 100 for a zero need */
    public static int percent(@Nullable NoteData.AspectRequirement requirement) {
        if (requirement == null) {
            return 0;
        }
        int need = requirement.need();
        if (need <= 0) {
            return 100;
        }
        return (int) ((float) Math.min(requirement.have(), need) / need * 100.0F);
    }
}
