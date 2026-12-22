package arcaneresearch.common.world.maze;

import net.minecraft.world.phys.Vec3;








/**
 * Fog-colour helper for the Outer Lands.
 *
 * <p>1.20.1 registered this as a {@code DimensionSpecialEffects}; 26.4 removed that API and reads the fog
 * colour from the dimension type attributes instead. {@code data/arcaneresearch/dimension_type/outer_lands.json}
 * declares {@code minecraft:visual/fog_color} as {@code #181318}, the same colour computed here from
 * {@link WorldProviderOuter#FOG_COLOR}, so no registration is needed anymore.</p>
 */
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
