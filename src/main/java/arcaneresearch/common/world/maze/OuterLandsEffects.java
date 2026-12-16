package arcaneresearch.common.world.maze;

import net.minecraft.world.phys.Vec3;








public class OuterLandsEffects {

    private static final Vec3 FOG = computeFog();

    public OuterLandsEffects() {
    }

    private static Vec3 computeFog() {
        float[] fog = WorldProviderOuter.getFogColor();
        if (fog.length < 3) {
            return Vec3.ZERO;
        }
        return new Vec3(fog[0], fog[1], fog[2]);
    }


    public static Vec3 getFogColor() {
        return FOG;
    }

    public static Vec3 getBrightnessDependentFogColor(Vec3 biomeFogColor, float daylight) {
        return FOG;
    }

    public static boolean isFoggyAt(int x, int y) {
        return false;
    }
}
