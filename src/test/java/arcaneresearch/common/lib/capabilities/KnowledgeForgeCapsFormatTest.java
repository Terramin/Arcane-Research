package arcaneresearch.common.lib.capabilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumKnowledgeType;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumResearchFlag;
import arcaneresearch.api.research.knowledge.KnowledgeDataSerializer;
import arcaneresearch.api.research.knowledge.PlayerKnowledgeData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ForgeCaps knowledge format: what the 26.4 migration reads")
class KnowledgeForgeCapsFormatTest {

    private static final String FORGE_CAPS = "ForgeCaps";
    private static final String CAPABILITY = "arcaneresearch:knowledge";

    @Test
    @DisplayName("the capability is persisted under ForgeCaps/arcaneresearch:knowledge")
    void providerNameIsTheCapabilityId() {
        assertEquals(ResourceLocation.fromNamespaceAndPath("arcaneresearch", "knowledge"),
                PlayerKnowledge.Provider.NAME);
    }

    @Test
    @DisplayName("a saved player tag round-trips knowledge through ForgeCaps")
    void savedPlayerTagRoundTrips() {
        PlayerKnowledge.Provider provider = new PlayerKnowledge.Provider();
        provider.deserializeNBT(legacyPayload());

        // Forge writes the provider's NBT under its id inside ForgeCaps.
        CompoundTag forgeCaps = new CompoundTag();
        forgeCaps.put(CAPABILITY, provider.serializeNBT());
        CompoundTag playerData = new CompoundTag();
        playerData.put(FORGE_CAPS, forgeCaps);

        CompoundTag payload = playerData.getCompound(FORGE_CAPS).getCompound(CAPABILITY);
        PlayerKnowledgeData data = KnowledgeDataSerializer.read(payload);

        assertTrue(data.isResearchKnown("BASICS"));
        assertEquals(2, data.getResearchStage("BASICS"));
        assertTrue(data.hasResearchFlag("BASICS", EnumResearchFlag.PAGE));
        assertEquals(40, data.getKnowledgeRaw(EnumKnowledgeType.THEORY, "BASICS"));
        assertEquals(16, data.getKnowledgeRaw(EnumKnowledgeType.OBSERVATION, null));
        assertTrue(data.hasPresentedDiscovery("note"));
    }

    private static CompoundTag legacyPayload() {
        CompoundTag root = new CompoundTag();

        ListTag research = new ListTag();
        CompoundTag entry = new CompoundTag();
        entry.putString("key", "BASICS");
        entry.putInt("stage", 2);
        entry.putString("flags", "PAGE");
        research.add(entry);
        root.put("research", research);

        ListTag knowledge = new ListTag();
        CompoundTag theory = new CompoundTag();
        theory.putString("key", "T_BASICS");
        theory.putInt("amount", 40);
        knowledge.add(theory);
        CompoundTag observation = new CompoundTag();
        observation.putString("key", "O_");
        observation.putInt("amount", 16);
        knowledge.add(observation);
        root.put("knowledge", knowledge);

        ListTag presented = new ListTag();
        CompoundTag note = new CompoundTag();
        note.putString("key", "note");
        presented.add(note);
        root.put("presented", presented);

        return root;
    }
}
