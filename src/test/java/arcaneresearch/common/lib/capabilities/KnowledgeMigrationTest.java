package arcaneresearch.common.lib.capabilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumKnowledgeType;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumResearchFlag;
import arcaneresearch.api.research.knowledge.KnowledgeDataSerializer;
import arcaneresearch.api.research.knowledge.PlayerKnowledgeData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Knowledge migration: 1.20.1 ForgeCaps -> 26.4 attachment model")
class KnowledgeMigrationTest {

    @Test
    @DisplayName("the knowledge payload is unwrapped from ForgeCaps")
    void extractsPayloadFromForgeCaps() {
        CompoundTag payload = legacyPayload();
        CompoundTag forgeCaps = new CompoundTag();
        forgeCaps.put(KnowledgeMigration.KNOWLEDGE_CAPABILITY, payload);
        forgeCaps.put("othermod:thing", new CompoundTag());
        CompoundTag playerData = new CompoundTag();
        playerData.put(KnowledgeMigration.FORGE_CAPS_TAG, forgeCaps);

        CompoundTag extracted = KnowledgeMigration.legacyKnowledgeFromPlayerData(playerData);

        assertNotNull(extracted);
        assertEquals(payload, extracted);
    }

    @Test
    @DisplayName("missing ForgeCaps or capability means nothing to migrate")
    void missingDataIsNull() {
        assertNull(KnowledgeMigration.legacyKnowledgeFromPlayerData(null));
        assertNull(KnowledgeMigration.legacyKnowledgeFromPlayerData(new CompoundTag()));
        assertNull(KnowledgeMigration.legacyKnowledge(new CompoundTag()));
        assertNull(KnowledgeMigration.legacyKnowledgeFromPlayerData(
                forgeCaps(new CompoundTag())));
    }

    @Test
    @DisplayName("a 1.20.1 payload fills the current model")
    void migratesLegacyPayload() {
        PlayerKnowledge.DefaultImpl knowledge = new PlayerKnowledge.DefaultImpl();

        assertTrue(knowledge.migrateLegacy(legacyPayload()));

        assertTrue(knowledge.isResearchKnown("BASICS"));
        assertEquals(2, knowledge.getResearchStage("BASICS"));
        assertTrue(knowledge.hasResearchFlag("BASICS", EnumResearchFlag.PAGE));
        assertTrue(knowledge.hasResearchFlag("BASICS", EnumResearchFlag.RESEARCH));
        assertEquals(40, knowledge.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertEquals(16, knowledge.getKnowledgeRaw(EnumKnowledgeType.OBSERVATION, (String) null));
        assertTrue(knowledge.hasPresentedDiscovery("note"));
    }

    @Test
    @DisplayName("a versioned payload (already saved by 1.20.1) migrates too")
    void migratesVersionedPayload() {
        PlayerKnowledgeData old = new PlayerKnowledgeData();
        old.addResearch("AUROMANCY");
        old.setResearchStage("AUROMANCY", 1);
        old.setResearchFlag("AUROMANCY", EnumResearchFlag.DISCOVERY);
        old.addKnowledge(EnumKnowledgeType.THEORY, "AUROMANCY", 12);
        old.addPresentedDiscovery("focus");

        PlayerKnowledge.DefaultImpl knowledge = new PlayerKnowledge.DefaultImpl();
        assertTrue(knowledge.migrateLegacy(KnowledgeDataSerializer.write(old)));

        assertTrue(knowledge.isResearchKnown("AUROMANCY"));
        assertEquals(1, knowledge.getResearchStage("AUROMANCY"));
        assertTrue(knowledge.hasResearchFlag("AUROMANCY", EnumResearchFlag.DISCOVERY));
        assertEquals(12, knowledge.getKnowledgeRaw(EnumKnowledgeType.THEORY, "AUROMANCY"));
        assertTrue(knowledge.hasPresentedDiscovery("focus"));
    }

    @Test
    @DisplayName("newer data wins over the older payload")
    void existingDataWins() {
        PlayerKnowledge.DefaultImpl knowledge = new PlayerKnowledge.DefaultImpl();
        knowledge.addResearch("BASICS");
        knowledge.setResearchStage("BASICS", 5);
        knowledge.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 50);

        assertTrue(knowledge.migrateLegacy(legacyPayload()));

        assertEquals(5, knowledge.getResearchStage("BASICS"));
        assertEquals(50, knowledge.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
    }

    @Test
    @DisplayName("an empty payload changes nothing")
    void emptyPayloadIsIgnored() {
        PlayerKnowledge.DefaultImpl knowledge = new PlayerKnowledge.DefaultImpl();

        assertFalse(knowledge.migrateLegacy(null));
        assertFalse(knowledge.migrateLegacy(new CompoundTag()));
        assertTrue(knowledge.getResearchList().isEmpty());
    }

    @Test
    @DisplayName("migration can be repeated without changing the result")
    void idempotent() {
        PlayerKnowledge.DefaultImpl knowledge = new PlayerKnowledge.DefaultImpl();
        CompoundTag payload = legacyPayload();

        assertTrue(knowledge.migrateLegacy(payload));
        int stage = knowledge.getResearchStage("BASICS");
        int theory = knowledge.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS");
        assertFalse(knowledge.migrateLegacy(payload));

        assertEquals(stage, knowledge.getResearchStage("BASICS"));
        assertEquals(theory, knowledge.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
    }

    private static CompoundTag forgeCaps(CompoundTag capabilityPayload) {
        CompoundTag forgeCaps = new CompoundTag();
        forgeCaps.put(KnowledgeMigration.KNOWLEDGE_CAPABILITY, capabilityPayload);
        return forgeCaps;
    }

    /** Payload exactly like the 1.20.1 capability wrote it (schema version 0). */
    private static CompoundTag legacyPayload() {
        CompoundTag root = new CompoundTag();

        ListTag research = new ListTag();
        research.add(researchEntry("BASICS", 2, "PAGE,RESEARCH"));
        root.put("research", research);

        ListTag knowledge = new ListTag();
        knowledge.add(knowledgeEntry("T_BASICS", 40));
        knowledge.add(knowledgeEntry("O_", 16));
        root.put("knowledge", knowledge);

        ListTag presented = new ListTag();
        CompoundTag note = new CompoundTag();
        note.putString("key", "note");
        presented.add(note);
        root.put("presented", presented);

        return root;
    }

    private static CompoundTag researchEntry(String key, int stage, String flags) {
        CompoundTag tag = new CompoundTag();
        tag.putString("key", key);
        tag.putInt("stage", stage);
        tag.putString("flags", flags);
        return tag;
    }

    private static CompoundTag knowledgeEntry(String key, int amount) {
        CompoundTag tag = new CompoundTag();
        tag.putString("key", key);
        tag.putInt("amount", amount);
        return tag;
    }
}
