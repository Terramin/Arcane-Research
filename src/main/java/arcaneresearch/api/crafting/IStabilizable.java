package arcaneresearch.api.crafting;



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
