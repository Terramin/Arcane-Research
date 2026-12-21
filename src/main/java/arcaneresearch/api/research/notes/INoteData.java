package arcaneresearch.api.research.notes;

import arcaneresearch.api.aspects.Aspect;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * Read-only contract of a research note value.
 *
 * <p>{@link NoteData} is immutable, so every getter returns a stable snapshot
 * and callers never have to treat the result as live mutable state.</p>
 */
public interface INoteData {

    @Nullable
    String key();

    List<NoteData.AspectRequirement> requirements();

    Map<String, Byte> failed();

    boolean stage1();

    boolean stage2();

    boolean revealed();

    /** @return overall gathered fraction in {@code [0, 1]} */
    float progress();

    /** @return gathered fraction of one aspect, 0 when it is not required */
    float tagProgress(@Nullable Aspect tag);

    /** @return true when the note is ready to be presented as a discovery */
    boolean isComplete();

    /** @return true when the owning research has a hex sheet */
    boolean requiresHex();

    /** @return the current lifecycle stage */
    NoteStage stage();
}
