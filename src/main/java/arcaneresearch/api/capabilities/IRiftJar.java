package arcaneresearch.api.capabilities;

import arcaneresearch.api.util.FluxRiftReconstructor;

/**
 * A container that holds a flux rift inside a pocket of folded space.
 * Implemented by the Rift in a Jar block entity, and exposed as a Forge
 * capability so other devices can move rifts in and out.
 */
public interface IRiftJar {
    void setRift(FluxRiftReconstructor rift);

    FluxRiftReconstructor getRift();

    boolean hasRift();
}
