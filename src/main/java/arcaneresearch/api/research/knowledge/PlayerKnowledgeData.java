package arcaneresearch.api.research.knowledge;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import arcaneresearch.api.capabilities.IPlayerKnowledge;










public final class PlayerKnowledgeData {

    private final LinkedHashSet<String> research = new LinkedHashSet<>();
    private final Map<String, ResearchState> states = new HashMap<>();
    private final Map<KnowledgeKey, Integer> knowledge = new HashMap<>();
    private final LinkedHashSet<String> presentedDiscoveries = new LinkedHashSet<>();

    public void clear() {
        research.clear();
        states.clear();
        knowledge.clear();
        presentedDiscoveries.clear();
    }








    public boolean isResearchKnown(@Nullable String res) {
        if (res == null) {
            return false;
        }
        if (res.isEmpty()) {
            return true;
        }
        String[] parts = res.split("@");
        if (parts.length == 0) {
            return false;
        }
        if (!research.contains(parts[0])) {
            return false;
        }
        return parts.length <= 1 || getResearchStage(parts[0]) >= parseInt(parts[1], 0);
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

     
    public int getResearchStage(@Nonnull String res) {
        if (!research.contains(res)) {
            return -1;
        }
        ResearchState state = states.get(res);
        return state == null ? 0 : state.stage();
    }








    public boolean setResearchStage(@Nonnull String res, int stage) {
        if (!research.contains(res) || stage <= 0) {
            return false;
        }
        states.merge(res, new ResearchState(stage, Set.of()), (old, ignored) -> old.withStage(stage));
        return true;
    }







    public boolean addResearch(@Nonnull String res) {



        if (isResearchKnown(res)) {
            return false;
        }
        research.add(res);
        return true;
    }







    public boolean removeResearch(@Nonnull String res) {
        if (!isResearchKnown(res)) {
            return false;
        }
        research.remove(res);
        states.remove(res);
        return true;
    }

     
    @Nonnull
    public Set<String> getResearchList() {
        return Collections.unmodifiableSet(research);
    }

     
    @Nonnull
    public ResearchState getResearchState(@Nonnull String res) {
        return states.getOrDefault(res, ResearchState.EMPTY);
    }

     
    @Nonnull
    public Map<String, ResearchState> researchStates() {
        Map<String, ResearchState> result = new LinkedHashMap<>();
        for (String key : research) {
            result.put(key, getResearchState(key));
        }
        return Collections.unmodifiableMap(result);
    }









    public boolean setResearchFlag(@Nonnull String res, @Nonnull IPlayerKnowledge.EnumResearchFlag flag) {
        ResearchState state = getResearchState(res);
        if (state.hasFlag(flag)) {
            return false;
        }
        states.put(res, state.withFlag(flag));
        return true;
    }








    public boolean clearResearchFlag(@Nonnull String res, @Nonnull IPlayerKnowledge.EnumResearchFlag flag) {
        ResearchState state = states.get(res);
        if (state == null || !state.hasFlag(flag)) {
            return false;
        }
        ResearchState updated = state.withoutFlag(flag);
        if (updated.equals(ResearchState.EMPTY)) {
            states.remove(res);
        } else {
            states.put(res, updated);
        }
        return true;
    }








    public boolean hasResearchFlag(@Nonnull String res, @Nonnull IPlayerKnowledge.EnumResearchFlag flag) {
        ResearchState state = states.get(res);
        return state != null && state.hasFlag(flag);
    }









    public boolean addPresentedDiscovery(@Nonnull String key) {
        return !key.isEmpty() && presentedDiscoveries.add(key);
    }







    public boolean hasPresentedDiscovery(@Nonnull String key) {
        return presentedDiscoveries.contains(key);
    }







    public boolean consumePresentedDiscovery(@Nonnull String key) {
        return presentedDiscoveries.remove(key);
    }

     
    public void clearPresentedDiscoveries() {
        presentedDiscoveries.clear();
    }

     
    @Nonnull
    public Set<String> getPresentedDiscoveries() {
        return Collections.unmodifiableSet(presentedDiscoveries);
    }







    public boolean addKnowledge(@Nonnull IPlayerKnowledge.EnumKnowledgeType type,
                                @Nullable String category, int amount) {
        KnowledgeKey key = KnowledgeKey.of(type, category);
        int current = getKnowledgeRaw(type, category);
        long updated = (long) current + amount;
        if (updated < 0) {
            return false;
        }
        knowledge.put(key, (int) Math.min(updated, Integer.MAX_VALUE));
        return true;
    }

     
    public int getKnowledge(@Nonnull IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {
        int raw = getKnowledgeRaw(type, category);
        return (int) Math.floor(raw / (double) type.getProgression());
    }

     
    public int getKnowledgeRaw(@Nonnull IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {
        return knowledge.getOrDefault(KnowledgeKey.of(type, category), 0);
    }

     
    @Nonnull
    public Map<KnowledgeKey, Integer> knowledgeEntries() {
        return Collections.unmodifiableMap(knowledge);
    }







    public void restoreResearch(@Nullable String key, @Nullable ResearchState state) {
        if (key == null || key.isEmpty() || isResearchKnown(key)) {
            return;
        }
        research.add(key);
        if (state != null && !state.equals(ResearchState.EMPTY)) {
            states.put(key, state);
        }
    }







    public void restoreKnowledge(@Nullable KnowledgeKey key, int amount) {
        if (key != null) {
            knowledge.put(key, Math.max(0, amount));
        }
    }






    public void restorePresentedDiscovery(@Nullable String key) {
        if (key != null && !key.isEmpty()) {
            presentedDiscoveries.add(key);
        }
    }

     
    public void copyFrom(@Nullable PlayerKnowledgeData other) {
        clear();
        if (other == null) {
            return;
        }
        research.addAll(other.research);
        states.putAll(other.states);
        knowledge.putAll(other.knowledge);
        presentedDiscoveries.addAll(other.presentedDiscoveries);
    }
}
