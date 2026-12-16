package arcaneresearch.api.research.knowledge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
















public final class KnowledgeDataSerializer {

    public static final int CURRENT_VERSION = 1;

    private static final String TAG_VERSION = "DataVersion";
    private static final String TAG_RESEARCH = "research";
    private static final String TAG_KNOWLEDGE = "knowledge";
    private static final String TAG_PRESENTED = "presented";

    private static final String KEY = "key";
    private static final String STAGE = "stage";
    private static final String FLAGS = "flags";
    private static final String TYPE = "type";
    private static final String CATEGORY = "category";
    private static final String AMOUNT = "amount";

    private KnowledgeDataSerializer() {
    }







    public static CompoundTag write(PlayerKnowledgeData data) {
        CompoundTag root = new CompoundTag();
        root.putInt(TAG_VERSION, CURRENT_VERSION);

        ListTag researchList = new ListTag();



        for (Map.Entry<String, ResearchState> entry : data.researchStates().entrySet()) {
            ResearchState state = entry.getValue();
            CompoundTag researchTag = new CompoundTag();
            researchTag.putString(KEY, entry.getKey());
            if (state.stage() > 0) {
                researchTag.putInt(STAGE, state.stage());
            }
            if (!state.flags().isEmpty()) {
                ListTag flagList = new ListTag();
                state.flags().stream()
                        .sorted(Comparator.comparing(Enum::name))
                        .forEach(flag -> flagList.add(StringTag.valueOf(flag.name())));
                researchTag.put(FLAGS, flagList);
            }
            researchList.add(researchTag);
        }
        root.put(TAG_RESEARCH, researchList);

        ListTag knowledgeList = new ListTag();
        List<Map.Entry<KnowledgeKey, Integer>> knowledgeEntries = new ArrayList<>(data.knowledgeEntries().entrySet());
        knowledgeEntries.sort(Comparator.comparing(entry -> entry.getKey().id()));
        for (Map.Entry<KnowledgeKey, Integer> entry : knowledgeEntries) {
            if (entry.getValue() == null || entry.getValue() <= 0) {
                continue;
            }
            KnowledgeKey key = entry.getKey();
            CompoundTag knowledgeTag = new CompoundTag();
            knowledgeTag.putString(TYPE, key.type().getAbbreviation());
            if (key.category() != null) {
                knowledgeTag.putString(CATEGORY, key.category());
            }
            knowledgeTag.putInt(AMOUNT, entry.getValue());
            knowledgeList.add(knowledgeTag);
        }
        root.put(TAG_KNOWLEDGE, knowledgeList);

        ListTag presentedList = new ListTag();
        for (String key : data.getPresentedDiscoveries()) {
            CompoundTag presentedTag = new CompoundTag();
            presentedTag.putString(KEY, key);
            presentedList.add(presentedTag);
        }
        root.put(TAG_PRESENTED, presentedList);
        return root;
    }







    public static PlayerKnowledgeData read(@Nullable CompoundTag root) {
        PlayerKnowledgeData data = new PlayerKnowledgeData();
        if (root == null) {
            return data;
        }
        int version = root.contains(TAG_VERSION) ? root.getIntOr(TAG_VERSION, 0) : 0;


        if (version >= 1) {
            readVersioned(root, data);
        } else {
            readLegacy(root, data);
        }
        return data;
    }

    private static void readLegacy(CompoundTag root, PlayerKnowledgeData data) {
        readResearchEntries(root, data, false);
        readKnowledgeEntries(root, data, false);
        readPresentedEntries(root, data);
    }

    private static void readVersioned(CompoundTag root, PlayerKnowledgeData data) {
        readResearchEntries(root, data, true);
        readKnowledgeEntries(root, data, true);
        readPresentedEntries(root, data);
    }

    private static void readResearchEntries(CompoundTag root, PlayerKnowledgeData data, boolean versioned) {
        ListTag researchList = root.getListOrEmpty(TAG_RESEARCH);
        for (int i = 0; i < researchList.size(); i++) {
            CompoundTag tag = researchList.getCompoundOrEmpty(i);
            String key = tag.getStringOr(KEY, "");
            if (key.isEmpty() || data.isResearchKnown(key)) {
                continue;
            }
            if (key.equals("!gotcrystals")) {
                key = "!gotcrystal";
                if (data.isResearchKnown(key)) {
                    continue;
                }
            }
            ResearchState state = ResearchState.EMPTY;
            int stage = tag.getIntOr(STAGE, 0);
            if (stage > 0) {
                state = state.withStage(stage);
            }
            state = readFlags(tag, state, versioned);
            data.restoreResearch(key, state);
        }
    }

    private static ResearchState readFlags(CompoundTag tag, ResearchState state, boolean versioned) {
        ResearchState result = state;
        if (versioned && tag.contains(FLAGS)) {
            ListTag flags = tag.getListOrEmpty(FLAGS);
            for (int i = 0; i < flags.size(); i++) {
                result = applyFlag(result, flags.getStringOr(i, ""));
            }
        } else {
            String flags = tag.getStringOr(FLAGS, "");
            if (!flags.isEmpty()) {
                for (String flag : flags.split(",")) {
                    result = applyFlag(result, flag);
                }
            }
        }
        return result;
    }

    private static ResearchState applyFlag(ResearchState state, String name) {
        try {
            return state.withFlag(IPlayerKnowledge.EnumResearchFlag.valueOf(name));
        } catch (IllegalArgumentException ignored) {
            return state;
        }
    }

    private static void readKnowledgeEntries(CompoundTag root, PlayerKnowledgeData data, boolean versioned) {
        ListTag knowledgeList = root.getListOrEmpty(TAG_KNOWLEDGE);
        for (int i = 0; i < knowledgeList.size(); i++) {
            CompoundTag tag = knowledgeList.getCompoundOrEmpty(i);
            int amount = tag.getIntOr(AMOUNT, 0);
            KnowledgeKey key = null;
            if (versioned && tag.contains(TYPE)) {
                String category = tag.contains(CATEGORY) ? tag.getStringOr(CATEGORY, "") : null;
                key = KnowledgeKey.parse(tag.getStringOr(TYPE, "") + "_" + (category == null ? "" : category));
            } else if (tag.contains(KEY)) {
                key = KnowledgeKey.parse(tag.getStringOr(KEY, ""));
            }
            data.restoreKnowledge(key, amount);
        }
    }

    private static void readPresentedEntries(CompoundTag root, PlayerKnowledgeData data) {
        ListTag presentedList = root.getListOrEmpty(TAG_PRESENTED);
        for (int i = 0; i < presentedList.size(); i++) {
            data.restorePresentedDiscovery(presentedList.getCompoundOrEmpty(i).getStringOr(KEY, ""));
        }
    }
}
