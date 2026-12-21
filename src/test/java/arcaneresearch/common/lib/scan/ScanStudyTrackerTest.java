package arcaneresearch.common.lib.scan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Сканирование: таймер изучения")
class ScanStudyTrackerTest {

    @Test
    void completesAfterTheStudyTicks() {
        ScanStudyTracker tracker = new ScanStudyTracker();
        assertEquals(ScanStudyTracker.State.PROGRESS, tracker.update("B:1,2,3"));
        for (int i = 1; i < ScanStudyTracker.STUDY_TICKS; i++) {
            assertEquals(ScanStudyTracker.State.PROGRESS, tracker.update("B:1,2,3"));
        }
        assertEquals(ScanStudyTracker.State.COMPLETE, tracker.update("B:1,2,3"));
        assertEquals("", tracker.key());
    }

    @Test
    void changingTargetResetsProgress() {
        ScanStudyTracker tracker = new ScanStudyTracker();
        tracker.update("E:1");
        for (int i = 0; i < 10; i++) {
            tracker.update("E:1");
        }
        assertEquals(ScanStudyTracker.State.PROGRESS, tracker.update("E:2"));
        assertEquals(0, tracker.ticks());
    }

    @Test
    void emptyTargetIsIdle() {
        ScanStudyTracker tracker = new ScanStudyTracker();
        tracker.update("SKY");
        assertEquals(ScanStudyTracker.State.IDLE, tracker.update(""));
        assertEquals("", tracker.key());
        assertEquals(0, tracker.ticks());
    }
}
