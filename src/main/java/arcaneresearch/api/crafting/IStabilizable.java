package arcaneresearch.api.crafting;

// TODO: Fully deprecated and unused (no implementations or references in the repo); EnumStability also
// duplicates EntityFluxRift.EnumStability - remove it or re-point consumers to the real enum.

/**
 * Legacy infusion stability hook.
 * <p>
 * Kept as-is: there is no current stabilizer API to delegate to. Infusion stability is now
 * computed from {@link IInfusionStabiliser} and {@link IInfusionStabiliserExt} by the infusion
 * matrix, and {@link EnumStability} is a distinct nested type duplicating
 * {@code EntityFluxRift.EnumStability} that cannot alias an enum.
 *
 * @deprecated has no implementations or callers; use {@link IInfusionStabiliser} instead.
 */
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
