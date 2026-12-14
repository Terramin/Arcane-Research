package arcaneresearch.api.research.knowledge;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import arcaneresearch.api.capabilities.IPlayerKnowledge;

/**
 * Immutable progress state of one research entry: the current stage and the
 * UI flags attached to it.
 *
 * @param stage current stage, 0 when the entry is known but not progressed
 * @param flags research flags
 */
public record ResearchState(int stage, Set<IPlayerKnowledge.EnumResearchFlag> flags) {

    public static final ResearchState EMPTY = new ResearchState(0, Set.of());

    public ResearchState {
        if (stage < 0) {
            stage = 0;
        }
        flags = flags == null || flags.isEmpty()
                ? Set.of()
                : Collections.unmodifiableSet(EnumSet.copyOf(flags));
    }

    /**
     * Checks a flag.
     *
     * @param flag flag to check
     * @return true when the flag is set
     */
    public boolean hasFlag(IPlayerKnowledge.EnumResearchFlag flag) {
        return flags.contains(flag);
    }

    /**
     * Returns a state with another stage.
     *
     * @param newStage stage to set
     * @return this state when the stage is unchanged, otherwise a new state
     */
    public ResearchState withStage(int newStage) {
        return newStage == stage ? this : new ResearchState(newStage, flags);
    }

    /**
     * Returns a state with a flag added.
     *
     * @param flag flag to add
     * @return this state when the flag is already set, otherwise a new state
     */
    public ResearchState withFlag(IPlayerKnowledge.EnumResearchFlag flag) {
        if (flags.contains(flag)) {
            return this;
        }
        EnumSet<IPlayerKnowledge.EnumResearchFlag> copy = flags.isEmpty()
                ? EnumSet.noneOf(IPlayerKnowledge.EnumResearchFlag.class)
                : EnumSet.copyOf(flags);
        copy.add(flag);
        return new ResearchState(stage, copy);
    }

    /**
     * Returns a state with a flag removed.
     *
     * @param flag flag to remove
     * @return this state when the flag is absent, otherwise a new state
     */
    public ResearchState withoutFlag(IPlayerKnowledge.EnumResearchFlag flag) {
        if (!flags.contains(flag)) {
            return this;
        }
        EnumSet<IPlayerKnowledge.EnumResearchFlag> copy = EnumSet.copyOf(flags);
        copy.remove(flag);
        return new ResearchState(stage, copy);
    }
}
