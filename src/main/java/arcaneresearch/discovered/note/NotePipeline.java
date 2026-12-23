package arcaneresearch.discovered.note;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.api.research.notes.NoteResearchIndex;
import arcaneresearch.api.research.notes.Notes;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.helper.StackNbtHelper;
import arcaneresearch.message.api.StoryMessage;
import arcaneresearch.message.api.StoryTellingAPI;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The note content pipeline: table -&gt; note -&gt; discovery -&gt; presented
 * -&gt; research progress.
 *
 * <p>Every step is one transition function. Tables, items and screens call
 * these helpers instead of re-deriving progress or stage conditions, which
 * keeps the completeness predicate in exactly one place
 * ({@link NoteData#isComplete()}).</p>
 *
 * <p>Invariants: transitions are monotonic, a note is consumed at most once
 * and clients never write stacks.</p>
 */
public final class NotePipeline {
    private NotePipeline() {
    }

    /** Outcome of one study/fill transition. */
    public record Progress(NoteData data, boolean progressed) {
    }

    /** Source of aspects for {@link #fillFromInputs}; implemented by the table. */
    public interface AspectSource {
        /** @return amount the next {@link #consume} of the aspect provides, 0 when absent */
        int amount(Aspect aspect);

        /** Consumes one source unit of the aspect. @return true when something was consumed */
        boolean consume(Aspect aspect);
    }

    /** What happens to the note or discovery after presentation. */
    public enum Feedback {
        /** No announcement. */
        NONE,
        /** Story message, used when a note itself is presented. */
        STORY,
        /** Discovery toast flag, used when a discovery item is presented. */
        TOAST
    }

    /** Outcome of {@link #present}. */
    public enum Presentation {
        PRESENTED,
        ALREADY_PRESENTED,
        NOT_READY
    }

    /** @return {@code 1 + amount / 2} study attempts per input aspect */
    public static int researchIterations(int amount) {
        return 1 + amount / 2;
    }

    /**
     * Advances a note with the aspects offered by the table: records failures
     * for aspects the note does not need and increments gathered amounts.
     *
     * @param data       current note
     * @param inTags     aspects available from the table inputs
     * @param inAmounts  matching amounts
     * @param baseChance success chance in percent
     * @param baseLoss   failure magnitude, at least 1
     * @param random     level random
     * @return the updated note and whether a gathered amount increased
     */
    public static Progress study(NoteData data, @Nullable Aspect[] inTags,
                                 @Nullable int[] inAmounts, int baseChance, int baseLoss,
                                 @Nullable RandomSource random) {
        if (data == null) {
            return new Progress(NoteData.EMPTY, false);
        }
        Aspect[] tags = inTags == null ? new Aspect[0] : inTags;
        int[] amounts = inAmounts == null ? new int[0] : inAmounts;
        int loss = baseLoss <= 0 ? 1 : baseLoss;
        RandomSource rng = random == null ? RandomSource.create() : random;

        NoteData working = data;
        for (Aspect tag : tags) {
            if (tag != null && !working.hasAspect(tag)
                    && Byte.toUnsignedInt(working.failed(tag.getTag())) < 100) {
                working = working.addFailed(tag.getTag(), failureWeight(rng, loss));
            }
        }

        boolean progressed = false;
        List<NoteData.AspectRequirement> requirements =
                new ArrayList<>(working.requirements());
        for (int index = 0; index < requirements.size(); index++) {
            NoteData.AspectRequirement requirement = requirements.get(index);
            Aspect tag = requirement.aspect();
            if (tag == null) {
                continue;
            }
            int input = -1;
            for (int i = 0; i < tags.length; i++) {
                if (tags[i] == tag) {
                    input = i;
                    break;
                }
            }
            if (input < 0) {
                continue;
            }
            float chance = baseChance / 100.0F;
            int tries = researchIterations(input < amounts.length ? amounts[input] : 0);
            for (int attempt = 0; attempt < tries; attempt++) {
                if (rng.nextFloat() <= chance && requirement.have() < requirement.need()) {
                    requirement = requirement.withHave(requirement.have() + 1);
                    requirements.set(index, requirement);
                    progressed = true;
                    break;
                }
            }
        }
        NoteData updated = markInsightStage(working.withRequirements(requirements));
        return new Progress(updated, progressed);
    }

    /**
     * Failure mark of one wrong aspect. The roll is a fraction of a point, but
     * the counter is a byte and the UI only reacts at whole steps, so it is
     * rounded up to at least one - otherwise every real loss value (1..3)
     * produced 0 and the counter never moved.
     */
    private static byte failureWeight(RandomSource rng, int loss) {
        return (byte) Math.max(1, Math.round((2 + rng.nextInt(loss)) / 10.0F));
    }

    /**
     * Consumes matching input aspects into the note's remaining needs.
     *
     * @param data   current note
     * @param source table inputs
     * @return the updated note and whether something was consumed
     */
    public static Progress fillFromInputs(NoteData data, @Nullable AspectSource source) {
        if (data == null || source == null || data.key() == null) {
            return new Progress(data == null ? NoteData.EMPTY : data, false);
        }
        boolean filled = false;
        List<NoteData.AspectRequirement> requirements = new ArrayList<>(data.requirements());
        for (int index = 0; index < requirements.size(); index++) {
            NoteData.AspectRequirement requirement = requirements.get(index);
            Aspect aspect = requirement.aspect();
            if (aspect == null) {
                continue;
            }
            int want = requirement.need();
            int have = Math.min(requirement.have(), want);
            while (have < want) {
                int available = source.amount(aspect);
                if (available <= 0) {
                    break;
                }
                int add = Math.min(available, want - have);
                if (!source.consume(aspect)) {
                    break;
                }
                have += add;
                filled = true;
                requirement = requirement.withHave(have);
                requirements.set(index, requirement);
            }
        }
        NoteData updated = markInsightStage(data.withRequirements(requirements));
        return new Progress(updated, filled);
    }

    /**
     * Marks the insight stage once every aspect need is met. Monotonic.
     *
     * @param data current note
     * @return the same note or one with {@code stage1} set
     */
    public static NoteData markInsightStage(NoteData data) {
        if (data == null || data.stage1() || !data.isInsightComplete()) {
            return data;
        }
        return data.withStage1();
    }

    /**
     * Marks the hex sheet as solved. Monotonic.
     *
     * @param data current note
     * @return the same note or one with {@code stage2} set
     */
    public static NoteData markHexSolved(NoteData data) {
        if (data == null || data.stage2()) {
            return data;
        }
        return data.withStage2();
    }

    /**
     * Converts a complete note stack into its discovery item, keeping the
     * whole note compound (research value and hex sheet).
     *
     * @param note note stack
     * @return the discovery stack, or the input when no discovery item exists
     */
    public static ItemStack toDiscovery(@Nullable ItemStack note) {
        if (note == null || DiscoveredNoteSetup.getDiscoveryItem() == null) {
            return note == null ? ItemStack.EMPTY : note;
        }
        ItemStack out = new ItemStack(DiscoveredNoteSetup.getDiscoveryItem(), note.getCount());
        StackNbtHelper.copyStackTag(note, out);
        return out;
    }

    /**
     * Records a discovery in the player's knowledge and synchronizes it once.
     *
     * <p>The note path announces through a story message; the discovery item
     * path sets the {@code DISCOVERY} flag that the client turns into a toast.
     * Both share this transition.</p>
     *
     * @param player   player using the note
     * @param key      discovery key
     * @param feedback how to announce the presentation
     * @return presentation outcome
     */
    public static Presentation present(@Nullable Player player, @Nullable String key,
                                       Feedback feedback) {
        if (player == null || key == null || key.isEmpty()) {
            return Presentation.NOT_READY;
        }
        // 1.20.1 exposes the capability as a LazyOptional; 26.4 returns it directly.
        var knowledgeOptional = ArcaneresearchCapabilities.getKnowledge(player);
        if (!knowledgeOptional.isPresent()) {
            return Presentation.NOT_READY;
        }
        IPlayerKnowledge knowledge = knowledgeOptional.orElse(null);
        boolean added = knowledge.addPresentedDiscovery(key);
        Feedback mode = feedback == null ? Feedback.NONE : feedback;

        if (mode == Feedback.TOAST) {
            if (!added) {
                return Presentation.ALREADY_PRESENTED;
            }
            String target = NoteResearchIndex.entryFor(key) == null
                    ? null : NoteResearchIndex.entryFor(key).getKey();
            if (target != null && knowledge.isResearchKnown(target)) {
                knowledge.setResearchFlag(target, IPlayerKnowledge.EnumResearchFlag.DISCOVERY);
            }
        } else if (mode == Feedback.STORY && player instanceof ServerPlayer) {
            Component title = Notes.researchName(key);
            StoryTellingAPI.send(new StoryMessage(
                    title != null ? title : Component.literal(key),
                    Component.translatable("message.arcaneresearch.discovery"),
                    StoryMessage.NONE,
                    0xFFFFD700, 0xFFFFFFFF,
                    180, 900, false, true), (ServerPlayer) player);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            knowledge.sync(serverPlayer);
        }
        return added ? Presentation.PRESENTED : Presentation.ALREADY_PRESENTED;
    }

    /**
     * Consumes one note after it was used. Platform seam: 1.20.1 shrinks the
     * stack and lets the game mode restore it for creative players.
     *
     * @param player using player
     * @param stack  used note stack
     */
    public static void consume(@Nullable Player player, @Nullable ItemStack stack) {
        arcaneresearch.api.research.notes.NoteStorage.consume(player, stack);
    }
}
