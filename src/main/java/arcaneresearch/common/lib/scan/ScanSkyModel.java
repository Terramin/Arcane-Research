package arcaneresearch.common.lib.scan;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * The one celestial-scan decision: which body the player is aiming at, the
 * research key and the note meta.
 *
 * <p>It is pure math over a {@link SkySample} provided by the platform seam
 * ({@link ScanPlatform#sky}), so the full day cycle can be simulated in
 * tests on both code bases.</p>
 *
 * <p>Invariants:</p>
 * <ul>
 *   <li>a body is only selectable while it is above the horizon
 *       ({@code sunUp}/{@code moonUp}) - the historical yaw/pitch test alone
 *       accepts a body below the horizon because it uses {@code abs(xRot)};</li>
 *   <li>the moon wins over the sun only at night or when the sun is not
 *       aimed at, so a visible moon is never shadowed by the day/night flag;</li>
 *   <li>the key and the note meta come from the same selected body
 *       ({@code CEL_<day>_Sun}, {@code CEL_<day>_Moon<phase>},
 *       {@code CEL_<day>_Star<dir>}).</li>
 * </ul>
 */
public final class ScanSkyModel {

    private ScanSkyModel() {
    }

    /**
     * One instant of the sky in the shared convention.
     *
     * @param night         true when the sun is below the horizon
     * @param sunBodyAngle  body angle of the sun (0 horizon, 90 zenith, 180 far horizon)
     * @param moonBodyAngle body angle of the moon, same convention
     * @param sunUp         sun above the horizon
     * @param moonUp        moon above the horizon
     * @param moonPhase     0..7, 0 = full moon
     */
    public record SkySample(boolean night, int sunBodyAngle, int moonBodyAngle,
                            boolean sunUp, boolean moonUp, int moonPhase) {
    }

    /** Where the player looks. */
    public record Aim(float yaw, float pitch, Direction facing) {
    }

    public enum Body {
        NONE, SUN, MOON, STAR
    }

    /**
     * @param body     selected body
     * @param key      research key ("" for none)
     * @param noteMeta celestial note meta index, -1 for none
     */
    public record Result(Body body, String key, int noteMeta) {
        public boolean isNone() {
            return body == Body.NONE;
        }
    }

    private static final Result NONE = new Result(Body.NONE, "", -1);

    /**
     * Resolves the sky scan.
     *
     * @param sky      platform sample
     * @param aim      player aim
     * @param worldDay day number for the key prefix
     */
    public static Result resolve(@Nullable SkySample sky, @Nullable Aim aim, long worldDay) {
        if (sky == null || aim == null) {
            return NONE;
        }
        String prefix = "CEL_" + worldDay + "_";
        boolean sun = sky.sunUp()
                && ScanSkyAngles.aligned(aim.yaw(), aim.pitch(), sky.sunBodyAngle());
        boolean moon = sky.moonUp()
                && ScanSkyAngles.aligned(aim.yaw(), aim.pitch(), sky.moonBodyAngle());
        if (moon && (sky.night() || !sun)) {
            return new Result(Body.MOON, prefix + "Moon" + sky.moonPhase(), 5 + sky.moonPhase());
        }
        if (sun) {
            return new Result(Body.SUN, prefix + "Sun", 0);
        }
        if (sky.night()) {
            int direction = ScanSkyAngles.starDirection(aim.facing());
            return new Result(Body.STAR, prefix + "Star" + direction, 1 + direction);
        }
        return NONE;
    }
}
