package arcaneresearch.api.research.knowledge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumKnowledgeType;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumResearchFlag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("KnowledgeDataSerializer: старый и новый формат NBT")
class KnowledgeDataSerializerTest {

    @Test
    @DisplayName("legacy tag is read: stages, comma flags, string knowledge keys, migration")
    void readsLegacyFormat() {
        CompoundTag root = new CompoundTag();

        ListTag research = new ListTag();
        research.add(researchEntry("BASICS", 2, "PAGE,RESEARCH"));
        research.add(researchEntry("!gotcrystals", 0, ""));
        research.add(researchEntry("!gotcrystal", 0, ""));
        research.add(researchEntry("BASICS", 5, "POPUP")); 
        root.put("research", research);

        ListTag knowledge = new ListTag();
        knowledge.add(knowledgeEntry("T_BASICS", 40));
        knowledge.add(knowledgeEntry("O_", 16));
        knowledge.add(knowledgeEntry("X_UNKNOWN", 99)); 
        root.put("knowledge", knowledge);

        ListTag presented = new ListTag();
        CompoundTag note = new CompoundTag();
        note.putString("key", "note");
        presented.add(note);
        root.put("presented", presented);

        PlayerKnowledgeData data = KnowledgeDataSerializer.read(root);

        assertTrue(data.isResearchKnown("BASICS"));
        assertEquals(2, data.getResearchStage("BASICS"));
        assertTrue(data.hasResearchFlag("BASICS", EnumResearchFlag.PAGE));
        assertTrue(data.hasResearchFlag("BASICS", EnumResearchFlag.RESEARCH));
        assertFalse(data.hasResearchFlag("BASICS", EnumResearchFlag.POPUP));
        assertTrue(data.isResearchKnown("!gotcrystal"));
        assertFalse(data.isResearchKnown("!gotcrystals"));
        assertEquals(40, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertEquals(16, data.getKnowledgeRaw(EnumKnowledgeType.OBSERVATION, null));
        assertTrue(data.hasPresentedDiscovery("note"));
    }

    @Test
    @DisplayName("versioned format round-trips the whole model")
    void versionedRoundTrip() {
        PlayerKnowledgeData original = new PlayerKnowledgeData();
        original.addResearch("BASICS");
        original.setResearchStage("BASICS", 3);
        original.setResearchFlag("BASICS", EnumResearchFlag.PAGE);
        original.setResearchFlag("BASICS", EnumResearchFlag.DISCOVERY);
        original.addResearch("OTHER");
        original.addKnowledge(EnumKnowledgeType.THEORY, "BASICS", 37);
        original.addKnowledge(EnumKnowledgeType.OBSERVATION, null, 9);
        original.addPresentedDiscovery("note");

        CompoundTag tag = KnowledgeDataSerializer.write(original);
        assertEquals(KnowledgeDataSerializer.CURRENT_VERSION, tag.getIntOr("DataVersion", 0));

        PlayerKnowledgeData restored = KnowledgeDataSerializer.read(tag);

        assertEquals(original.getResearchList(), restored.getResearchList());
        assertEquals(original.researchStates(), restored.researchStates());
        assertEquals(original.knowledgeEntries(), restored.knowledgeEntries());
        assertEquals(original.getPresentedDiscoveries(), restored.getPresentedDiscoveries());
    }

    @Test
    @DisplayName("empty and null tags produce an empty model")
    void emptyInput() {
        assertTrue(KnowledgeDataSerializer.read(null).getResearchList().isEmpty());
        assertTrue(KnowledgeDataSerializer.read(new CompoundTag()).getResearchList().isEmpty());
    }

    @Test
    @DisplayName("unknown flags are ignored, known flags survive")
    void unknownFlagsAreIgnored() {
        CompoundTag root = new CompoundTag();
        ListTag research = new ListTag();
        research.add(researchEntry("BASICS", 0, "PAGE,NOT_A_FLAG"));
        root.put("research", research);

        PlayerKnowledgeData data = KnowledgeDataSerializer.read(root);
        assertTrue(data.hasResearchFlag("BASICS", EnumResearchFlag.PAGE));
        assertEquals(1, data.getResearchState("BASICS").flags().size());
    }

    @Test
    @DisplayName("knowledge entries are written in a deterministic order")
    void deterministicKnowledgeOrder() {
        PlayerKnowledgeData data = new PlayerKnowledgeData();
        data.addKnowledge(EnumKnowledgeType.OBSERVATION, "ZETA", 1);
        data.addKnowledge(EnumKnowledgeType.THEORY, "ALPHA", 2);
        data.addKnowledge(EnumKnowledgeType.THEORY, null, 3);

        ListTag entries = KnowledgeDataSerializer.write(data).getListOrEmpty("knowledge");
        assertEquals(3, entries.size());
        assertEquals("O", entries.getCompoundOrEmpty(0).getStringOr("type", ""));
        assertEquals("ZETA", entries.getCompoundOrEmpty(0).getStringOr("category", ""));
        assertEquals("T", entries.getCompoundOrEmpty(1).getStringOr("type", ""));
        assertFalse(entries.getCompoundOrEmpty(1).contains("category"));
        assertEquals("ALPHA", entries.getCompoundOrEmpty(2).getStringOr("category", ""));
    }

    @Test
    @DisplayName("legacy stage-zero entries keep working through the model")
    void zeroStageIsKnown() {
        CompoundTag root = new CompoundTag();
        ListTag research = new ListTag();
        research.add(researchEntry("BASICS", 0, ""));
        root.put("research", research);

        PlayerKnowledgeData data = KnowledgeDataSerializer.read(root);
        assertTrue(data.isResearchKnown("BASICS"));
        assertEquals(0, data.getResearchStage("BASICS"));
        assertEquals(Map.of("BASICS", ResearchState.EMPTY), data.researchStates());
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
