package arcaneresearch.discovered.table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.api.research.ResearchStage;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.research.ResearchManager;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.api.research.notes.NoteResearchIndex;
import arcaneresearch.discovered.note.NotePipeline;

public final class DiscoveredTableResearch {
    private static final Aspect[] EMPTY_ASPECTS = new Aspect[0];
    private static final int[] EMPTY_INTS = new int[0];

    private DiscoveredTableResearch() {
    }

    private static List<String> orderedTags;

    public static synchronized List<String> orderedTags() {
        if (orderedTags == null) {
            orderedTags = new ArrayList<>(new TreeSet<>(Aspect.aspects.keySet()));
        }
        return orderedTags;
    }

    public static int aspectIndex(Aspect aspect) {
        if (aspect == null) {
            return 0;
        }
        String tag = aspect.getTag();
        if (tag == null) {
            return 0;
        }
        int i = Collections.binarySearch(orderedTags(), tag);
        return i < 0 ? 0 : i + 1;
    }

    public static Aspect aspectByIndex(int index) {
        List<String> order = orderedTags();
        if (index <= 0 || index > order.size()) {
            return null;
        }
        return Aspect.getAspect(order.get(index - 1));
    }

    public static AspectList requiredAspects(String key) {
        AspectList exact = DiscoveredResearchAspects.get(key);
        if (exact != null && !exact.isEmpty()) {
            return exact;
        }
        ResearchEntry entry = ResearchCategories.getResearch(key);
        if (entry == null) {
            entry = requiringResearch(key);
        }
        if (entry == null || entry.getCategory() == null) {
            return null;
        }
        ResearchCategory category = ResearchCategories.getResearchCategory(entry.getCategory());
        if (category == null || category.formula == null || category.formula.isEmpty()) {
            return null;
        }
        return category.formula.copy();
    }

    public static ResearchEntry requiringResearch(String discoveryKey) {
        return NoteResearchIndex.requiringResearch(discoveryKey);
    }

    public static boolean hasDiscoveryRequirement(ResearchEntry entry) {
        if (entry == null || entry.getStages() == null) {
            return false;
        }
        for (ResearchStage stage : entry.getStages()) {
            if (stage != null && stage.getDiscovery() != null && stage.getDiscovery().length > 0) {
                return true;
            }
        }
        return false;
    }

    public static boolean isDiscoverySpent(Player player, String discoveryKey) {
        if (player == null || discoveryKey == null) {
            return false;
        }
        var knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge.map(k -> k.hasPresentedDiscovery(discoveryKey)).orElse(false)) {
            return true;
        }
        boolean needed = false;
        for (ResearchEntry entry : allEntries()) {
            if (entry.getStages() == null) {
                continue;
            }
            int current = knowledge.map(k -> k.getResearchStage(entry.getKey()) - 1).orElse(-2);
            ResearchStage[] stages = entry.getStages();
            for (int i = 0; i < stages.length; i++) {
                if (stages[i] == null || stages[i].getDiscovery() == null) {
                    continue;
                }
                for (String d : stages[i].getDiscovery()) {
                    if (discoveryKey.equals(d)) {
                        if (current <= i) {
                            return false;
                        }
                        needed = true;
                    }
                }
            }
        }
        return needed;
    }

    public static List<String> discoveryKeys() {
        return NoteResearchIndex.discoveryKeys();
    }

    public static List<ResearchEntry> allEntries() {
        return NoteResearchIndex.allEntries();
    }

    public static String findMatchingResearch(Player player, Aspect[] tags, int[] amounts) {
        if (player == null) {
            return null;
        }
        if (tags == null) {
            tags = EMPTY_ASPECTS;
        }
        if (amounts == null) {
            amounts = EMPTY_INTS;
        }
        int bestMatch = 0;
        String best = null;
        for (ResearchEntry entry : allEntries()) {
            if (entry.hasMeta(ResearchEntry.EnumResearchMeta.HIDDEN)) {
                continue;
            }
            if (ArcaneresearchCapabilities.isResearchComplete(player, entry.getKey())) {
                continue;
            }
            if (!hasDiscoveryRequirement(entry)) {
                continue;
            }
            if (isDiscoverySpent(player, entry.getKey())) {
                continue;
            }
            if (!ResearchManager.doesPlayerHaveRequisites(player, entry.getKey())) {
                continue;
            }
            AspectList required = requiredAspects(entry.getKey());
            if (required == null) {
                continue;
            }
            int match = 0;
            for (int i = 0; i < 5 && i < tags.length && i < amounts.length; i++) {
                if (tags[i] != null && amounts[i] > 0 && required.getAmount(tags[i]) > 0) {
                    match++;
                }
            }
            if (match > 0 && match > bestMatch) {
                bestMatch = match;
                best = entry.getKey();
            }
        }
        return best;
    }

    public static String findLostResearch(Player player) {
        if (player == null) {
            return null;
        }
        List<String> choices = new ArrayList<>();
        for (ResearchEntry entry : allEntries()) {
            if (!entry.hasMeta(ResearchEntry.EnumResearchMeta.HIDDEN)) {
                continue;
            }
            if (ArcaneresearchCapabilities.isResearchComplete(player, entry.getKey())) {
                continue;
            }
            if (!hasDiscoveryRequirement(entry)) {
                continue;
            }
            if (isDiscoverySpent(player, entry.getKey())) {
                continue;
            }
            if (!ResearchManager.doesPlayerHaveRequisites(player, entry.getKey())) {
                continue;
            }
            choices.add(entry.getKey());
        }
        if (choices.isEmpty()) {
            return null;
        }
        return choices.get(player.getRandom().nextInt(choices.size()));
    }

    public static int researchIterations(int amount) {
        return NotePipeline.researchIterations(amount);
    }

    public static boolean progressTableResearch(Level level, Player researcher, ItemStack note,
                                                int baseChance, int baseLoss, Aspect[] inTags, int[] inAmounts) {
        if (level == null || researcher == null || note == null) {
            return false;
        }
        if (inTags == null) {
            inTags = EMPTY_ASPECTS;
        }
        if (inAmounts == null) {
            inAmounts = EMPTY_INTS;
        }
        if (baseLoss <= 0) {
            baseLoss = 1;
        }
        var rng = level.getRandom();
        NoteData data = NoteData.read(note);
        if (data.key() == null) {
            String key = findLostResearch(researcher);
            AspectList required = key == null ? null : requiredAspects(key);
            if (key == null || required == null) {
                return false;
            }
            NoteData.write(note, NoteData.create(key, required));
            data = NoteData.read(note);
        } else if (ArcaneresearchCapabilities.isResearchComplete(researcher, data.key())
                || isDiscoverySpent(researcher, data.key())) {
            return false;
        }
        NotePipeline.Progress progress =
                NotePipeline.study(data, inTags, inAmounts, baseChance, baseLoss, rng);
        NoteData.write(note, progress.data());
        return progress.progressed();
    }
}