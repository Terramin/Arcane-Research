package arcaneresearch.api.research.notes;

/**
 * Lifecycle stage of a research note ("записка"), derived from its
 * {@link NoteData} value.
 *
 * <p>The stages are ordered and only ever advance:</p>
 * <ol>
 *   <li>{@link #INCOMPLETE} - aspects are still being gathered;</li>
 *   <li>{@link #INSIGHT_COMPLETE} - every aspect need is met, but the research
 *       has a hex sheet that is not solved yet;</li>
 *   <li>{@link #COMPLETE} - ready to be turned into a discovery.</li>
 * </ol>
 *
 * <p>There is deliberately no {@code PRESENTED} stage here: presentation is
 * recorded in {@code IPlayerKnowledge} (the presented discovery set) and the
 * note is consumed at that point, so a {@link NoteData} instance can never
 * observe it. See {@code NotePipeline.Presentation} for that final step.</p>
 */
public enum NoteStage {
    INCOMPLETE,
    INSIGHT_COMPLETE,
    COMPLETE;

    /**
     * @param other stage to compare with
     * @return true when this stage is the same or a later one
     */
    public boolean isAtLeast(NoteStage other) {
        return other != null && ordinal() >= other.ordinal();
    }
}
