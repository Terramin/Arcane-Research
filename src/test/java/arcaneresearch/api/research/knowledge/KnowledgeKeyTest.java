package arcaneresearch.api.research.knowledge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import arcaneresearch.api.capabilities.IPlayerKnowledge;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("KnowledgeKey: разбор и запись устаревшего строкового ключа")
class KnowledgeKeyTest {

    @Test
    void idRoundTrip() {
        KnowledgeKey key = KnowledgeKey.of(IPlayerKnowledge.EnumKnowledgeType.THEORY, "BASICS");
        assertEquals("T_BASICS", key.id());
        assertEquals(key, KnowledgeKey.parse(key.id()));
    }

    @Test
    void emptyCategoryMeansNull() {
        KnowledgeKey key = KnowledgeKey.parse("O_");
        assertEquals(IPlayerKnowledge.EnumKnowledgeType.OBSERVATION, key.type());
        assertNull(key.category());
        assertEquals("O_", key.id());
        assertEquals(KnowledgeKey.of(IPlayerKnowledge.EnumKnowledgeType.OBSERVATION, ""), key);
    }

    @Test
    void categoryMayContainUnderscores() {
        KnowledgeKey key = KnowledgeKey.parse("T_MY_CATEGORY");
        assertEquals(IPlayerKnowledge.EnumKnowledgeType.THEORY, key.type());
        assertEquals("MY_CATEGORY", key.category());
    }

    @Test
    void malformedAndUnknownKeysAreRejected() {
        assertNull(KnowledgeKey.parse(null));
        assertNull(KnowledgeKey.parse(""));
        assertNull(KnowledgeKey.parse("T"));
        assertNull(KnowledgeKey.parse("_BASICS"));
        assertNull(KnowledgeKey.parse("X_BASICS"));
    }
}
