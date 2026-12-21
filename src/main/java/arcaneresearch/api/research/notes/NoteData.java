package arcaneresearch.api.research.notes;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable value of one research note ("записка") stored on an item stack.
 *
 * <p>A note is the carrier between the cognition table, the hex sheet, the
 * discovery item and the research book. It owns the research key, the aspect
 * requirements with their gathered amounts, the failure counters and the two
 * stage flags.</p>
 *
 * <p>Invariants:</p>
 * <ul>
 *   <li>Stages only advance: {@code stage1}/{@code stage2} are never cleared and
 *       {@link AspectRequirement#withHave(int)} never lowers a gathered amount.
 *       The transition helpers in {@code NotePipeline} are monotonic.</li>
 *   <li>Completeness is monotonic and has exactly one definition:
 *       {@link #isComplete()}. Every consumer (item, table, tooltip, renderer,
 *       slots, model predicate) must use it instead of re-deriving progress.</li>
 *   <li>The value never mutates an {@link ItemStack}; only
 *       {@link NoteStorage#write} changes the stack, and only the server does.</li>
 *   <li>Unknown aspect tags are dropped on read, so the remaining
 *       need/have entries stay aligned with their aspects.</li>
 * </ul>
 */
public record NoteData(
        @Nullable String key,
        List<AspectRequirement> requirements,
        Map<String, Byte> failed,
        boolean stage1,
        boolean stage2,
        boolean revealed) implements INoteData {

    /** Root compound shared with the hex sheet, see {@code HexResearchNoteData}. */
    public static final String NBT_ROOT = "DiscoveredNote";

    /** Value of a stack without note data. */
    public static final NoteData EMPTY =
            new NoteData(null, List.of(), Map.of(), false, false, false);

    public NoteData {
        List<AspectRequirement> cleanRequirements = new ArrayList<>();
        if (requirements != null) {
            for (AspectRequirement requirement : requirements) {
                if (requirement != null) {
                    cleanRequirements.add(requirement);
                }
            }
        }
        requirements = List.copyOf(cleanRequirements);

        Map<String, Byte> cleanFailed = new LinkedHashMap<>();
        if (failed != null) {
            failed.forEach((tag, amount) -> {
                if (tag != null && amount != null) {
                    cleanFailed.put(tag, amount);
                }
            });
        }
        failed = Map.copyOf(cleanFailed);

        if (key != null && key.isEmpty()) {
            key = null;
        }
    }

    /**
     * One aspect requirement of a note: the aspect, how many are needed and
     * how many were already gathered.
     */
    public record AspectRequirement(@Nullable Aspect aspect, int need, int have) {
        public AspectRequirement {
            need = Math.max(0, need);
            // Invariant: 0 <= have <= need. Values above the need carry no
            // extra progress, so legacy oversized data is normalized here.
            have = Math.max(0, Math.min(have, need));
        }

        /**
         * Returns a copy with at least {@code value} gathered, capped by the
         * need. Amounts never decrease, which keeps progress monotonic.
         */
        public AspectRequirement withHave(int value) {
            int next = Math.max(have, Math.min(need, value));
            return next == have ? this : new AspectRequirement(aspect, need, next);
        }

        /** @return gathered fraction in {@code [0, 1]}, 0 for a zero need */
        public float progress() {
            return need <= 0 ? 0.0F : (float) Math.min(have, need) / (float) need;
        }

        /** @return true when this aspect is fully gathered */
        public boolean isMet() {
            return need > 0 && have >= need;
        }
    }

    // ------------------------------------------------------------- progress

    /** @return overall gathered fraction in {@code [0, 1]} */
    @Override
    public float progress() {
        float done = 0.0F;
        float total = 0.0F;
        for (AspectRequirement requirement : requirements) {
            int want = requirement.need();
            int got = Math.min(requirement.have(), want);
            done += got;
            total += want;
        }
        return total <= 0.0F ? 0.0F : done / total;
    }

    /** @return gathered fraction of one aspect, 0 when it is not required */
    @Override
    public float tagProgress(@Nullable Aspect tag) {
        if (tag == null) {
            return 0.0F;
        }
        String tagName = tag.getTag();
        for (AspectRequirement requirement : requirements) {
            Aspect aspect = requirement.aspect();
            if (aspect == null) {
                continue;
            }
            String name = aspect.getTag();
            if (aspect == tag || (name != null && name.equals(tagName))) {
                return requirement.progress();
            }
        }
        return 0.0F;
    }

    /** @return true when every aspect need is met */
    public boolean isInsightComplete() {
        return !requirements.isEmpty() && progress() >= 1.0F;
    }

    /**
     * The single completeness predicate of the subsystem: every aspect is
     * gathered and, when the research has a hex sheet, both stages are done.
     */
    @Override
    public boolean isComplete() {
        return isInsightComplete() && (!requiresHex() || (stage1 && stage2));
    }

    @Override
    public NoteStage stage() {
        if (isComplete()) {
            return NoteStage.COMPLETE;
        }
        if (isInsightComplete() && requiresHex()) {
            return NoteStage.INSIGHT_COMPLETE;
        }
        return NoteStage.INCOMPLETE;
    }

    // -------------------------------------------------------------- aspects

    /** @return true when the aspect is one of this note's requirements */
    public boolean hasAspect(@Nullable Aspect aspect) {
        if (aspect == null) {
            return false;
        }
        for (AspectRequirement requirement : requirements) {
            if (requirement.aspect() == aspect) {
                return true;
            }
        }
        return false;
    }

    /** @return required aspects in requirement order, nulls dropped */
    public List<Aspect> aspects() {
        List<Aspect> out = new ArrayList<>(requirements.size());
        for (AspectRequirement requirement : requirements) {
            if (requirement.aspect() != null) {
                out.add(requirement.aspect());
            }
        }
        return out;
    }

    /**
     * The aspect that colours the note overlay: the first aspect with any
     * progress, falling back to the first required aspect.
     */
    @Nullable
    public Aspect tintAspect() {
        for (AspectRequirement requirement : requirements) {
            if (requirement.have() > 0 && requirement.aspect() != null) {
                return requirement.aspect();
            }
        }
        for (AspectRequirement requirement : requirements) {
            if (requirement.aspect() != null) {
                return requirement.aspect();
            }
        }
        return null;
    }

    // --------------------------------------------------------------- failed

    /** @return failure counter of an aspect tag, 0 when absent */
    public byte failed(@Nullable String aspectTag) {
        if (aspectTag == null) {
            return 0;
        }
        Byte amount = failed.get(aspectTag);
        return amount == null ? 0 : amount;
    }

    /**
     * Adds to a failure counter, clamped to {@code [0, 100]}. Only ever
     * increases.
     */
    public NoteData addFailed(@Nullable String aspectTag, byte amount) {
        if (aspectTag == null) {
            return this;
        }
        int current = Byte.toUnsignedInt(failed(aspectTag));
        int next = Math.min(100, current + Byte.toUnsignedInt(amount));
        if (next == current) {
            return this;
        }
        Map<String, Byte> updated = new LinkedHashMap<>(failed);
        updated.put(aspectTag, (byte) next);
        return new NoteData(key, requirements, updated, stage1, stage2, revealed);
    }

    // ----------------------------------------------------------- transitions

    /** Returns a copy whose gathered amounts are {@code updated}. */
    public NoteData withRequirements(List<AspectRequirement> updated) {
        return new NoteData(key, updated, failed, stage1, stage2, revealed);
    }

    /** Returns a copy with the insight stage marked done (monotonic). */
    public NoteData withStage1() {
        return stage1 ? this : new NoteData(key, requirements, failed, true, stage2, revealed);
    }

    /** Returns a copy with the hex stage marked done (monotonic). */
    public NoteData withStage2() {
        return stage2 ? this : new NoteData(key, requirements, failed, stage1, true, revealed);
    }

    /** Returns a copy whose note is always identifiable. */
    public NoteData withRevealed() {
        return revealed ? this : new NoteData(key, requirements, failed, stage1, stage2, true);
    }

    /** Returns a copy bound to another research key. */
    public NoteData withKey(@Nullable String newKey) {
        return java.util.Objects.equals(key, newKey)
                ? this
                : new NoteData(newKey, requirements, failed, stage1, stage2, revealed);
    }

    // ------------------------------------------------------------- research

    @Override
    public boolean requiresHex() {
        return requiresHex(key);
    }

    /**
     * @param key research or discovery key, may be null
     * @return true when the owning research has a hex stage
     */
    public static boolean requiresHex(@Nullable String key) {
        return NoteResearchIndex.requiresHex(key);
    }

    // ----------------------------------------------------------- stack codec

    /** @return true when the stack carries a note compound */
    public static boolean hasNote(@Nullable ItemStack stack) {
        return NoteStorage.has(stack);
    }

    /** Reads the note of a stack, {@link #EMPTY} when there is none. */
    public static NoteData read(@Nullable ItemStack stack) {
        return NoteStorage.read(stack);
    }

    /** Writes the note to a stack. Server side only. */
    public static void write(@Nullable ItemStack stack, NoteData data) {
        NoteStorage.write(stack, data);
    }

    /**
     * Creates a fresh note for a research key.
     *
     * @param key      research or discovery key
     * @param required required aspects and amounts, may be null
     */
    public static NoteData create(@Nullable String key, @Nullable AspectList required) {
        List<AspectRequirement> requirements = new ArrayList<>();
        if (required != null && !required.isEmpty()) {
            for (Aspect aspect : required.getAspects()) {
                if (aspect == null) {
                    continue;
                }
                requirements.add(new AspectRequirement(aspect,
                        Math.max(1, required.getAmount(aspect)), 0));
            }
        }
        return new NoteData(key, requirements, Map.of(), false, false, false);
    }
}
