package arcaneresearch.api.portals;

import net.minecraft.world.phys.Vec3;

public interface IPortalShape {

    Vec3 getPortalPlanePos(float partialTicks);

    float getPortalYaw(float partialTicks);

    Vec3 getFacingNormal(float partialTicks);

    /**
     * Vertical contour of the portal opening.
     *
     * @return a three-element array: {@code {topY, bottomY, halfWidth}}
     */
    double[] getContourBounds(float partialTicks);
}
