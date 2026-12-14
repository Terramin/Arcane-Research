package arcaneresearch.api.research.knowledge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumKnowledgeType;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumResearchFlag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PlayerKnowledgeData: исследования, флаги и очки знаний")
class PlayerKnowledgeDataTest {

    private final PlayerKnowledgeData data = new PlayerKnowledgeData();

    @Test
    void researchLifecycle() {
        assertEquals(-1, data.getResearchStage("BASICS"));
        assertFalse(data.isResearchKnown("BASICS"));

        assertTrue(data.addResearch("BASICS"));
        assertFalse(data.addResearch("BASICS"));
        assertTrue(data.isResearchKnown("BASICS"));
        assertEquals(0, data.getResearchStage("BASICS"));

        assertFalse(data.setResearchStage("BASICS", 0));
        assertFalse(data.setResearchStage("UNKNOWN", 1));
        assertTrue(data.setResearchStage("BASICS", 2));
        assertEquals(2, data.getResearchStage("BASICS"));

        assertTrue(data.removeResearch("BASICS"));
        assertFalse(data.isResearchKnown("BASICS"));
        assertEquals(-1, data.getResearchStage("BASICS"));
    }

    @Test
    void stageReferences() {
        data.addResearch("BASICS");
        data.setResearchStage("BASICS", 2);
        assertTrue(data.isResearchKnown("BASICS"));
        assertTrue(data.isResearchKnown("BASICS@1"));
        assertTrue(data.isResearchKnown("BASICS@2"));
        assertFalse(data.isResearchKnown("BASICS@3"));
        assertFalse(data.isResearchKnown("OTHER@1"));
        assertTrue(data.isResearchKnown(""));
        assertFalse(data.isResearchKnown((String) null));
    }

    @Test
    void flagsAreIndependentOfResearchKnowledge() {
        assertTrue(data.setResearchFlag("UNKNOWN", EnumResearchFlag.PAGE));
        assertFalse(data.setResearchFlag("UNKNOWN", EnumResearchFlag.PAGE));
        assertTrue(data.hasResearchFlag("UNKNOWN", EnumResearchFlag.PAGE));
        assertTrue(data.clearResearchFlag("UNKNOWN", EnumResearchFlag.PAGE));
        assertFalse(data.hasResearchFlag("UNKNOWN", EnumResearchFlag.PAGE));
        assertFalse(data.clearResearchFlag("UNKNOWN", EnumResearchFlag.PAGE));
    }

    @Test
    void removingResearchDropsStageAndFlags() {
        data.addResearch("BASICS");
        data.setResearchStage("BASICS", 3);
        data.setResearchFlag("BASICS", EnumResearchFlag.RESEARCH);
        data.removeResearch("BASICS");
        assertFalse(data.hasResearchFlag("BASICS", EnumResearchFlag.RESEARCH));
        assertEquals(-1, data.getResearchStage("BASICS"));
    }

    @Test
    void knowledgePointsAreStoredRawAndExposedAsLevels() {
        assertTrue(data.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 32));
        assertEquals(32, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertEquals(1, data.getKnowledge(EnumKnowledgeType.THEORY, "BASICS"));

        assertTrue(data.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 17));
        assertEquals(49, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertEquals(1, data.getKnowledge(EnumKnowledgeType.THEORY, "BASICS"));

        assertTrue(data.addKnowledge(EnumKnowledgeType.OBSERVATION, null, 16));
        assertEquals(1, data.getKnowledge(EnumKnowledgeType.OBSERVATION, null));
    }

    @Test
    void knowledgeCannotBecomeNegative() {
        data.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 10);
        assertFalse(data.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", -11));
        assertEquals(10, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertTrue(data.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", -10));
        assertEquals(0, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
    }

    @Test
    void presentedDiscoveries() {
        assertTrue(data.addPresentedDiscovery("note"));
        assertFalse(data.addPresentedDiscovery("note"));
        assertTrue(data.hasPresentedDiscovery("note"));
        assertTrue(data.consumePresentedDiscovery("note"));
        assertFalse(data.hasPresentedDiscovery("note"));
    }

    @Test
    void copyIsIndependent() {
        data.addResearch("BASICS");
        data.setResearchStage("BASICS", 1);
        data.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 5);
        data.addPresentedDiscovery("note");

        PlayerKnowledgeData copy = new PlayerKnowledgeData();
        copy.copyFrom(data);

        copy.addResearch("OTHER");
        copy.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 5);

        assertFalse(data.isResearchKnown("OTHER"));
        assertEquals(1, data.getResearchStage("BASICS"));
        assertEquals(5, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertEquals(10, copy.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
    }
}
