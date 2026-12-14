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

/**
 * In-memory research knowledge of one player.
 *
 * <p>This is the domain model behind {@link IPlayerKnowledge}: it owns the
 * known research entries, their stage/flags, the knowledge point pools and the
 * presented discoveries. It has no Minecraft capability, network or registry
 * dependencies, so it can be unit tested directly. Persistence lives in
 * {@link KnowledgeDataSerializer}.</p>
 */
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

    // ------------------------------------------------------------- research

    /**
     * Checks a research key. Supports the legacy {@code "KEY@stage"} form,
     * which is known when KEY is known and its stage is at least the given
     * number.
     */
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

    /** @return stage, 0 for a known entry without progress, -1 when unknown */
    public int getResearchStage(@Nonnull String res) {
        if (!research.contains(res)) {
            return -1;
        }
        ResearchState state = states.get(res);
        return state == null ? 0 : state.stage();
    }

    /**
     * Updates the stage of a known research entry.
     *
     * @param res research key
     * @param stage new stage, must be positive
     * @return true when the entry is known and the stage was updated
     */
    public boolean setResearchStage(@Nonnull String res, int stage) {
        if (!research.contains(res) || stage <= 0) {
            return false;
        }
        states.merge(res, new ResearchState(stage, Set.of()), (old, ignored) -> old.withStage(stage));
        return true;
    }

    /**
     * Marks a research entry as known.
     *
     * @param res research key
     * @return true when it was not known before
     */
    public boolean addResearch(@Nonnull String res) {
        // TODO: legacy "KEY@stage" input is accepted by isResearchKnown but stored literally here,
        // so the new entry is never reported known; removeResearch("KEY@stage") also returns true
        // without removing anything. Normalize the "@stage" suffix in both methods.
        if (isResearchKnown(res)) {
            return false;
        }
        research.add(res);
        return true;
    }

    /**
     * Forgets a research entry together with its stage and flags.
     *
     * @param res research key
     * @return true when it was known before
     */
    public boolean removeResearch(@Nonnull String res) {
        if (!isResearchKnown(res)) {
            return false;
        }
        research.remove(res);
        states.remove(res);
        return true;
    }

    /** @return unmodifiable view of known research keys in insertion order */
    @Nonnull
    public Set<String> getResearchList() {
        return Collections.unmodifiableSet(research);
    }

    /** @return state of a research entry, {@link ResearchState#EMPTY} when absent */
    @Nonnull
    public ResearchState getResearchState(@Nonnull String res) {
        return states.getOrDefault(res, ResearchState.EMPTY);
    }

    /** @return state per known research entry, in research order */
    @Nonnull
    public Map<String, ResearchState> researchStates() {
        Map<String, ResearchState> result = new LinkedHashMap<>();
        for (String key : research) {
            result.put(key, getResearchState(key));
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Sets a flag on a research entry. Flags may exist for entries that are
     * not known yet, matching the legacy behavior.
     *
     * @param res research key
     * @param flag flag to set
     * @return true when the flag was not set before
     */
    public boolean setResearchFlag(@Nonnull String res, @Nonnull IPlayerKnowledge.EnumResearchFlag flag) {
        ResearchState state = getResearchState(res);
        if (state.hasFlag(flag)) {
            return false;
        }
        states.put(res, state.withFlag(flag));
        return true;
    }

    /**
     * Clears a flag from a research entry.
     *
     * @param res research key
     * @param flag flag to clear
     * @return true when the flag was set before
     */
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

    /**
     * Checks a flag on a research entry.
     *
     * @param res research key
     * @param flag flag to check
     * @return true when the flag is set
     */
    public boolean hasResearchFlag(@Nonnull String res, @Nonnull IPlayerKnowledge.EnumResearchFlag flag) {
        ResearchState state = states.get(res);
        return state != null && state.hasFlag(flag);
    }

    // ---------------------------------------------------------- discoveries

    /**
     * Marks a discovery note as presented.
     *
     * @param key discovery key
     * @return true when it was not presented before
     */
    public boolean addPresentedDiscovery(@Nonnull String key) {
        return !key.isEmpty() && presentedDiscoveries.add(key);
    }

    /**
     * Checks whether a discovery was already presented.
     *
     * @param key discovery key
     * @return true when present
     */
    public boolean hasPresentedDiscovery(@Nonnull String key) {
        return presentedDiscoveries.contains(key);
    }

    /**
     * Forgets a presented discovery.
     *
     * @param key discovery key
     * @return true when it was present
     */
    public boolean consumePresentedDiscovery(@Nonnull String key) {
        return presentedDiscoveries.remove(key);
    }

    /** Clears every presented discovery. */
    public void clearPresentedDiscoveries() {
        presentedDiscoveries.clear();
    }

    /** @return unmodifiable view of presented discoveries in insertion order */
    @Nonnull
    public Set<String> getPresentedDiscoveries() {
        return Collections.unmodifiableSet(presentedDiscoveries);
    }

    // ------------------------------------------------------------ knowledge

    /**
     * Adds (or subtracts) raw knowledge points. The total never becomes
     * negative; when it would, nothing changes and false is returned.
     */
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

    /** @return whole knowledge levels, i.e. raw points divided by progression */
    public int getKnowledge(@Nonnull IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {
        int raw = getKnowledgeRaw(type, category);
        return (int) Math.floor(raw / (double) type.getProgression());
    }

    /** @return raw knowledge points */
    public int getKnowledgeRaw(@Nonnull IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {
        return knowledge.getOrDefault(KnowledgeKey.of(type, category), 0);
    }

    /** @return unmodifiable view of the raw knowledge point pools */
    @Nonnull
    public Map<KnowledgeKey, Integer> knowledgeEntries() {
        return Collections.unmodifiableMap(knowledge);
    }

    // ---------------------------------------------------------- persistence

    /**
     * Restores one research entry. Duplicate or empty keys are ignored, like
     * the legacy NBT reader did.
     */
    public void restoreResearch(@Nullable String key, @Nullable ResearchState state) {
        if (key == null || key.isEmpty() || isResearchKnown(key)) {
            return;
        }
        research.add(key);
        if (state != null && !state.equals(ResearchState.EMPTY)) {
            states.put(key, state);
        }
    }

    /**
     * Restores one knowledge pool from persistence.
     *
     * @param key pool key, ignored when null
     * @param amount raw amount
     */
    public void restoreKnowledge(@Nullable KnowledgeKey key, int amount) {
        if (key != null) {
            knowledge.put(key, Math.max(0, amount));
        }
    }

    /**
     * Restores one presented discovery from persistence.
     *
     * @param key discovery key, empty keys are ignored
     */
    public void restorePresentedDiscovery(@Nullable String key) {
        if (key != null && !key.isEmpty()) {
            presentedDiscoveries.add(key);
        }
    }

    /** Replaces this model's contents with a copy of another model. */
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
