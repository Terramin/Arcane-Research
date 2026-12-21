package arcaneresearch.common.lib.scan;

import net.minecraft.core.Direction;

/**
 * Pure geometry behind the celestial scan.
 *
 * <p>Two coordinate conventions meet here:</p>
 * <ul>
 *   <li><b>body angle</b> - degrees above the horizon of the sun/moon as the
 *       1.20.1 code defined it: 0 = horizon, 90 = zenith, 180 = opposite
 *       horizon. This is the value the yaw/pitch tolerances are written
 *       against and never changes between platforms.</li>
 *   <li><b>26.4 sky attribute angle</b> - {@code SUN_ANGLE}/{@code MOON_ANGLE}
 *       as consumed by {@code SkyRenderer}: 0 = zenith, 90 = setting/west
 *       horizon, 180 = nadir, 270 = rising/east horizon.</li>
 * </ul>
 *
 * <p>Invariant: the 26.4 conversion reproduces the 1.20.1 body angle for the
 * same point of the day (linear part), so the 10 degree yaw and 7 degree
 * pitch tolerances keep their original meaning.</p>
 */
public final class ScanSkyAngles {

    /** Kept from the original sky scan. */
    public static final int YAW_TOLERANCE = 10;
    /** Kept from the original sky scan. */
    public static final int PITCH_TOLERANCE = 7;

    private ScanSkyAngles() {
    }

    /** Wraps degrees into [-180, 180). */
    public static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0F;
        if (wrapped >= 180.0F) {
            wrapped -= 360.0F;
        }
        if (wrapped < -180.0F) {
            wrapped += 360.0F;
        }
        return wrapped;
    }

    /** 1.20.1 celestial angle: 0 at sunrise, 90 at noon, 180 at sunset, 270 at midnight. */
    public static int celestialAngle(long dayTime) {
        return (int) ((dayTime % 24000L) * 360.0D / 24000.0D) % 360;
    }

    /** 1.20.1 night test: after sunset and before sunrise. */
    public static boolean legacyNight(long dayTime) {
        return celestialAngle(dayTime) > 180;
    }

    /** 1.20.1 body angle: elevation of the visible body above the horizon. */
    public static int bodyAngleFromLegacy(long dayTime) {
        int angle = celestialAngle(dayTime);
        return angle > 180 ? angle - 180 : angle;
    }

    /**
     * Height of a celestial body above the horizon, in degrees, from the 26.4
     * sun/moon angle attribute (0 = zenith, 90 = west horizon, 180 = nadir,
     * 270 = east horizon).
     */
    public static float elevation(float angle) {
        float wrapped = angle % 360.0F;
        if (wrapped < 0.0F) {
            wrapped += 360.0F;
        }
        return wrapped <= 180.0F ? 90.0F - wrapped : wrapped - 270.0F;
    }

    /**
     * Converts a 26.4 sky attribute angle to the 1.20.1 body angle used by
     * {@link #aligned}. The moon attribute is offset by 180 degrees from the
     * sun attribute, so the caller passes the attribute of the visible body.
     */
    public static int bodyAngleFromAttribute(float angle) {
        int body = (int) wrapDegrees(angle - 270.0F);
        return body < 0 ? body + 360 : body;
    }

    /**
     * Whether the player is looking at the body.
     *
     * @param playerYaw   player {@code getYRot()} (0 = south, 90 = west)
     * @param playerPitch player {@code getXRot()} (-90 = up)
     * @param bodyAngle   body elevation, 0..180 (see class docs)
     */
    public static boolean aligned(float playerYaw, float playerPitch, int bodyAngle) {
        int yaw = (int) wrapDegrees(playerYaw + 90.0F);
        int pitch = (int) Math.abs(playerPitch);
        if (bodyAngle > 90) {
            return Math.abs(Math.abs(yaw) - 180) < YAW_TOLERANCE
                    && Math.abs(180 - bodyAngle - pitch) < PITCH_TOLERANCE;
        }
        return Math.abs(yaw) < YAW_TOLERANCE
                && Math.abs(bodyAngle - pitch) < PITCH_TOLERANCE;
    }

    /** Star note direction, kept from the original mapping. */
    public static int starDirection(Direction direction) {
        if (direction == null) {
            return 3;
        }
        return switch (direction) {
            case NORTH -> 0;
            case SOUTH -> 1;
            case WEST -> 2;
            default -> 3;
        };
    }
}
