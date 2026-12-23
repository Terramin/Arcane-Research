package arcaneresearch.api.capabilities;

/**
 * Read-only view of a flux rift.
 *
 * <p>Implemented both by the live rift entity and by the rift stored inside a
 * Rift in a Jar, so display devices (the Extradimensional Monitor) can read
 * either one through the same small interface instead of depending on the
 * concrete entity class.</p>
 *
 * <p>The stability limits are shared with {@code EntityFluxRift} so a stored
 * rift can never report a value the live entity would clamp away.</p>
 */
public interface IRiftState {
    float MIN_STABILITY = -100.0f;
    float MAX_STABILITY = 100.0f;

    int getRiftSeed();

    int getRiftSize();

    float getRiftStability();

    boolean isCollapsing();

    /**
     * Ticks the rift has existed: the entity's tick count in the world, or the
     * time the rift has been held inside a jar.
     */
    int getRiftAge();
}
