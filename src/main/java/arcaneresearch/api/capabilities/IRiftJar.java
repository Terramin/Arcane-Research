package arcaneresearch.api.capabilities;

import arcaneresearch.api.util.FluxRiftReconstructor;

import javax.annotation.Nullable;






public interface IRiftJar {
    void setRift(FluxRiftReconstructor rift);

    @Nullable
    FluxRiftReconstructor getRift();

    boolean hasRift();
}
