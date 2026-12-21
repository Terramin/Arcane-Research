package arcaneresearch.api.research.notes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.api.research.ResearchStage;
import arcaneresearch.discovered.note.NotePipeline;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Notes: immutable value and stage model")
class NoteDataTest {

    private static NoteData.AspectRequirement requirement(Aspect aspect, int need, int have) {
        return new NoteData.AspectRequirement(aspect, need, have);
    }

    @Test
    @DisplayName("create copies aspects and starts incomplete")
    void createCopiesAspects() {
        AspectList required = new AspectList();
        required.add(Aspect.AIR, 2);
        required.add(Aspect.FIRE, 1);

        NoteData data = NoteData.create("KEY", required);

        assertEquals("KEY", data.key());
        assertEquals(2, data.requirements().size());
        assertEquals(Aspect.AIR, data.requirements().get(0).aspect());
        assertEquals(2, data.requirements().get(0).need());
        assertEquals(0, data.requirements().get(0).have());
        assertEquals(0.0F, data.progress(), 1.0e-6F);
        assertEquals(NoteStage.INCOMPLETE, data.stage());
        assertFalse(data.isComplete());
    }

    @Test
    @DisplayName("progress is the gathered fraction, clamped to the need")
    void progressIsClamped() {
        NoteData data = new NoteData(null,
                List.of(requirement(Aspect.AIR, 2, 1), requirement(Aspect.FIRE, 1, 5)),
                Map.of(), false, false, false);

        assertEquals(2.0F / 3.0F, data.progress(), 1.0e-6F);
        assertEquals(1.0F, data.tagProgress(Aspect.FIRE), 1.0e-6F);
        assertEquals(0.0F, data.tagProgress(Aspect.WATER), 1.0e-6F);
        assertEquals(0.0F, data.tagProgress(null), 1.0e-6F);
    }

    @Test
    @DisplayName("requirements and stages only advance")
    void transitionsAreMonotonic() {
        NoteData.AspectRequirement requirement = requirement(Aspect.AIR, 3, 2);

        assertEquals(2, requirement.withHave(1).have());
        assertEquals(3, requirement.withHave(5).have());

        NoteData data = NoteData.EMPTY.withStage1();
        assertTrue(data.stage1());
        assertSame(data, data.withStage1());
        NoteData hexed = data.withStage2();
        assertSame(hexed, hexed.withStage2());
        assertTrue(hexed.stage2());
    }

    @Test
    @DisplayName("failure counters saturate at 100")
    void failedSaturates() {
        NoteData data = NoteData.EMPTY.addFailed("aer", (byte) 60).addFailed("aer", (byte) 60);

        assertEquals((byte) 100, data.failed("aer"));
        assertEquals(0, data.failed("ignis"));
        assertEquals(0, data.failed(null));
    }

    @Test
    @DisplayName("completeness requires the hex stages only for hex research")
    void completenessNeedsHexStages() {
        ResearchCategory category = new ResearchCategory("note_test", "note_test_research",
                new AspectList(), null, null);
        ResearchEntry entry = new ResearchEntry();
        entry.setKey("NOTETEST");
        ResearchStage hexStage = new ResearchStage();
        hexStage.setHex(true);
        entry.setStages(new ResearchStage[]{hexStage});
        category.research.put("NOTETEST", entry);
        ResearchCategories.researchCategories.put("note_test", category);
        try {
            NoteData data = new NoteData("NOTETEST",
                    List.of(requirement(Aspect.AIR, 1, 1)), Map.of(), false, false, false);

            assertTrue(data.requiresHex());
            assertEquals(NoteStage.INSIGHT_COMPLETE, data.stage());
            assertFalse(data.isComplete());

            data = data.withStage1();
            assertEquals(NoteStage.INSIGHT_COMPLETE, data.stage());

            data = data.withStage2();
            assertEquals(NoteStage.COMPLETE, data.stage());
            assertTrue(data.isComplete());
        } finally {
            ResearchCategories.researchCategories.remove("note_test");
        }
    }

    @Test
    @DisplayName("a non-hex research is complete once the insight is complete")
    void nonHexResearchCompletesWithInsight() {
        NoteData data = new NoteData("PLAIN",
                List.of(requirement(Aspect.AIR, 1, 1)), Map.of(), false, false, false);

        assertFalse(data.requiresHex());
        assertEquals(NoteStage.COMPLETE, data.stage());
        assertTrue(data.isComplete());
    }

    @Test
    @DisplayName("pipeline transitions only advance")
    void pipelineTransitionsOnlyAdvance() {
        NoteData partial = new NoteData(null,
                List.of(requirement(Aspect.AIR, 2, 1)), Map.of(), false, false, false);
        assertSame(partial, NotePipeline.markInsightStage(partial));

        NoteData insight = new NoteData(null,
                List.of(requirement(Aspect.AIR, 2, 2)), Map.of(), false, false, false);
        NoteData staged = NotePipeline.markInsightStage(insight);
        assertTrue(staged.stage1());
        assertSame(staged, NotePipeline.markInsightStage(staged));

        NoteData hexed = NotePipeline.markHexSolved(staged);
        assertTrue(hexed.stage2());
        assertSame(hexed, NotePipeline.markHexSolved(hexed));
    }

    @Test
    @DisplayName("an empty note is never complete")
    void emptyNoteIsIncomplete() {
        assertFalse(NoteData.EMPTY.isComplete());
        assertFalse(NoteData.create("KEY", new AspectList()).isComplete());
        assertEquals(NoteStage.INCOMPLETE, NoteData.EMPTY.stage());
    }
}
