package arcaneresearch.api.research.knowledge;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import arcaneresearch.api.capabilities.IPlayerKnowledge;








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







    public boolean hasFlag(IPlayerKnowledge.EnumResearchFlag flag) {
        return flags.contains(flag);
    }







    public ResearchState withStage(int newStage) {
        return newStage == stage ? this : new ResearchState(newStage, flags);
    }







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







    public ResearchState withoutFlag(IPlayerKnowledge.EnumResearchFlag flag) {
        if (!flags.contains(flag)) {
            return this;
        }
        EnumSet<IPlayerKnowledge.EnumResearchFlag> copy = EnumSet.copyOf(flags);
        copy.remove(flag);
        return new ResearchState(stage, copy);
    }
}
