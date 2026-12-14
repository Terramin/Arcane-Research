package arcaneresearch.api.aspects;

/**
 * Aspect container that can be blocked.
 *
 * <p>TODO: {@code isBlocked()} also exists on IEssentiaTransport with a
 * default implementation; unify the semantics of the two contracts.</p>
 */
public interface IAspectSource extends IAspectContainer {
    boolean isBlocked();
}
