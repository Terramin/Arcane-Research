package arcaneresearch.api.capabilities;

import arcaneresearch.api.util.FluxRiftReconstructor;

import javax.annotation.Nullable;

/**
 * A container that holds a flux rift inside a pocket of folded space.
 * Implemented by the Rift in a Jar block entity, and exposed as a Forge
 * capability so other devices can move rifts in and out.
 *
 * <p>Besides the rift geometry the container owns the complete state of the
 * stored rift: instability, collapse flag and age. See {@link IRiftState} for
 * the read-only part.</p>
 */
public interface IRiftJar extends IRiftState {
    void setRift(FluxRiftReconstructor rift);

    @Nullable
    FluxRiftReconstructor getRift();

    boolean hasRift();

    void setRiftStability(float stability);

    void addRiftStability(float amount);

    void setCollapsing(boolean collapsing);

    void setRiftAge(int age);

    /**
     * Advances the stored rift by one game tick: ages it and recovers
     * instability over the elapsed time. Returns {@code true} when the
     * stability changed and listeners should sync.
     */
    boolean tick(long gameTime);
}
