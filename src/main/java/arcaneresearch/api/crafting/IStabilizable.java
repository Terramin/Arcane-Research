package arcaneresearch.api.crafting;

// TODO: Fully deprecated and unused (no implementations or references in the repo); EnumStability also
// duplicates EntityFluxRift.EnumStability - remove it or re-point consumers to the real enum.
@Deprecated
public interface IStabilizable {
    @Deprecated
    void addStability();

    @Deprecated
    EnumStability getStability();

    @Deprecated
    public enum EnumStability {
        VERY_STABLE, STABLE, UNSTABLE, VERY_UNSTABLE
    }
}
