package arcaneresearch.api.research.notes;

import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.discovered.note.NotePipeline;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Notes: failure marks accumulate while studying wrong aspects")
class NoteStudyFailureSimulationTest {

    private static final Aspect[] WRONG = {Aspect.FIRE};
    private static final int[] WRONG_AMOUNTS = {2};

    private static NoteData simulate(int attempts, int baseLoss, long seed) {
        NoteData note = NoteData.create("NOTE_TEST", new AspectList().add(Aspect.AIR, 3));
        RandomSource random = RandomSource.create(seed);
        for (int attempt = 0; attempt < attempts; attempt++) {
            note = NotePipeline.study(note, WRONG, WRONG_AMOUNTS, 60, baseLoss, random).data();
        }
        return note;
    }

    @Test
    @DisplayName("safe mode (loss 1): every wrong-aspect attempt leaves a mark")
    void safeModeMarksFailures() {
        NoteData note = simulate(20, 1, 11L);
        assertTrue(note.failed(Aspect.FIRE.getTag()) > 0,
                "failure counter stayed at zero after 20 attempts");
    }

    @Test
    @DisplayName("thorough mode (loss 3): the counter reaches the screen's dim threshold")
    void thoroughModeReachesDisplayThreshold() {
        NoteData note = simulate(40, 3, 7L);
        assertTrue(note.failed(Aspect.FIRE.getTag()) >= 10,
                "failure counter never reached 10: " + note.failed(Aspect.FIRE.getTag()));
    }
}
