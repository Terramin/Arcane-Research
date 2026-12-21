package arcaneresearch.api.research.notes;

import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.api.research.ResearchStage;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Read-only lookups of research entries used by the note subsystem.
 *
 * <p>Discovery notes may carry either a research key or a discovery key (the
 * string declared by a {@link ResearchStage#getDiscovery()}). Both resolve to
 * the same owning entry here, so note code never scans the research graph on
 * its own.</p>
 */
public final class NoteResearchIndex {
    private NoteResearchIndex() {
    }

    /**
     * Resolves a research key or a discovery key to its research entry.
     *
     * @param key research or discovery key, may be null
     * @return the owning entry, or null when nothing matches
     */
    @Nullable
    public static ResearchEntry entryFor(@Nullable String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }
        ResearchEntry entry = ResearchCategories.getResearch(key);
        return entry != null ? entry : requiringResearch(key);
    }

    /**
     * Finds the research entry whose stage declares the given discovery key.
     *
     * @param discoveryKey discovery key, may be null
     * @return the owning entry, or null when nothing matches
     */
    @Nullable
    public static ResearchEntry requiringResearch(@Nullable String discoveryKey) {
        if (discoveryKey == null) {
            return null;
        }
        for (ResearchEntry entry : allEntries()) {
            ResearchStage[] stages = entry.getStages();
            if (stages == null) {
                continue;
            }
            for (ResearchStage stage : stages) {
                if (stage == null || stage.getDiscovery() == null) {
                    continue;
                }
                for (String discovery : stage.getDiscovery()) {
                    if (discoveryKey.equals(discovery)) {
                        return entry;
                    }
                }
            }
        }
        return null;
    }

    /**
     * @param key research or discovery key, may be null
     * @return true when the owning research has a hex stage
     */
    public static boolean requiresHex(@Nullable String key) {
        try {
            ResearchEntry entry = entryFor(key);
            if (entry == null || entry.getStages() == null) {
                return false;
            }
            for (ResearchStage stage : entry.getStages()) {
                if (stage != null && stage.isHex()) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /** @return every research entry of every category, in registration order */
    public static List<ResearchEntry> allEntries() {
        List<ResearchEntry> out = new ArrayList<>();
        for (ResearchCategory category : ResearchCategories.researchCategories.values()) {
            if (category != null && category.research != null) {
                out.addAll(category.research.values());
            }
        }
        return out;
    }

    /** @return every distinct discovery key declared by a research stage */
    public static List<String> discoveryKeys() {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (ResearchEntry entry : allEntries()) {
            ResearchStage[] stages = entry.getStages();
            if (stages == null) {
                continue;
            }
            for (ResearchStage stage : stages) {
                if (stage == null || stage.getDiscovery() == null) {
                    continue;
                }
                for (String discovery : stage.getDiscovery()) {
                    if (discovery != null && !discovery.isEmpty()) {
                        out.add(discovery);
                    }
                }
            }
        }
        return new ArrayList<>(out);
    }
}
