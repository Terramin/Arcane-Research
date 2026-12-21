package arcaneresearch.common.lib.scan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Full-day simulation of the celestial scan for both platform models.
 *
 * <p>It mirrors the real angle sources: the 26.4 timeline attributes
 * ({@code SUN_ANGLE}/{@code MOON_ANGLE}/{@code MOON_PHASE} with the
 * {@code symmetricCubicBezier(0.362, 0.241)} easing from
 * {@code Timelines.OVERWORLD_DAY}) and the 1.20.1 linear day time. For every
 * instant it aims a simulated player exactly at a body and checks the shared
 * {@link ScanSkyModel} decision.</p>
 *
 * <p>The inherited zenith quirk is pinned on purpose: the historical rule
 * requires an east-facing player ({@code yaw 270}) even when the body is at
 * the zenith, because it checks {@code wrap(yaw + 90)}. The test asserts the
 * real behavior instead of an idealised one.</p>
 */
@DisplayName("Сканирование: симуляция полных суток")
class ScanSkySimulationTest {

    private static final int STEP = 100;
    private static final long DAY = 24000L;

    // ------------------------------------------------------------------
    // Platform models (mirrors of ScanPlatform.sky in each project)
    // ------------------------------------------------------------------

    /**
     * The 26.4 easing: cubic bezier x1=0.362, y1=0.241, x2=0.638, y2=0.759
     * (EasingType.symmetricCubicBezier).
     */
    static double ease(double x) {
        double x1 = 0.362, y1 = 0.241, x2 = 0.638, y2 = 0.759;
        double ax = 3 * x1 - 3 * x2 + 1, bx = -6 * x1 + 3 * x2, cx = 3 * x1;
        double ay = 3 * y1 - 3 * y2 + 1, by = -6 * y1 + 3 * y2, cy = 3 * y1;
        double t = x;
        for (int i = 0; i < 60; i++) {
            double error = ((ax * t + bx) * t + cx) * t - x;
            if (Math.abs(error) < 1.0E-9) {
                break;
            }
            double gradient = (3 * ax * t + 2 * bx) * t + cx;
            if (gradient < 1.0E-9) {
                break;
            }
            t = Math.max(0.0, Math.min(1.0, t - error / gradient));
        }
        return ((ay * t + by) * t + cy) * t;
    }

    /** Mirrors the 26.4 ScanPlatform.sky. */
    static ScanSkyModel.SkySample timelineSample(long ticks) {
        double alpha = ((ticks - 6000 + DAY) % DAY) / (double) DAY;
        double eased = ease(alpha);
        float sun = (float) (360.0 * eased);
        float moon = (float) (180.0 + 360.0 * eased);
        float sunElevation = ScanSkyAngles.elevation(sun);
        float moonElevation = ScanSkyAngles.elevation(moon);
        return new ScanSkyModel.SkySample(
                sunElevation < 0.0F,
                ScanSkyAngles.bodyAngleFromAttribute(sun),
                ScanSkyAngles.bodyAngleFromAttribute(moon),
                sunElevation >= 0.0F,
                moonElevation >= 0.0F,
                (int) (ticks / DAY % 8));
    }

    /** Mirrors the 1.20.1 ScanPlatform.sky. */
    static ScanSkyModel.SkySample legacySample(long dayTime) {
        int celestial = ScanSkyAngles.celestialAngle(dayTime);
        int phase = (int) (dayTime / DAY % 8);
        if (ScanSkyAngles.legacyNight(dayTime)) {
            return new ScanSkyModel.SkySample(true, celestial, celestial - 180,
                    false, true, phase);
        }
        return new ScanSkyModel.SkySample(false, celestial, celestial + 180,
                true, false, phase);
    }

    /**
     * Aims exactly at a body with this body angle. The yaw follows the
     * inherited rule: east for 0..90, west for 91..180 (the zenith quirk).
     */
    static ScanSkyModel.Aim aimAt(int bodyAngle) {
        int elevation = bodyAngle <= 90 ? bodyAngle : 180 - bodyAngle;
        float yaw = bodyAngle <= 90 ? 270.0F : 90.0F;
        Direction facing = bodyAngle <= 90 ? Direction.EAST : Direction.WEST;
        return new ScanSkyModel.Aim(yaw, -Math.max(-90, Math.min(90, elevation)), facing);
    }

    // ------------------------------------------------------------------
    // Simulation
    // ------------------------------------------------------------------

    private static void assertVisibleBody(long t, ScanSkyModel.SkySample sky,
                                          ScanSkyModel.Body expected, int bodyAngle, String key) {
        ScanSkyModel.Result result = ScanSkyModel.resolve(sky, aimAt(bodyAngle), 0);
        assertEquals(expected, result.body(), "visible body at t=" + t);
        assertEquals(key, result.key(), "key at t=" + t);
    }

    @Test
    void timelineCycleAlwaysYieldsTheVisibleBody() {
        for (long t = 0; t < DAY; t += STEP) {
            ScanSkyModel.SkySample sky = timelineSample(t);
            if (sky.sunUp()) {
                assertVisibleBody(t, sky, ScanSkyModel.Body.SUN, sky.sunBodyAngle(),
                        "CEL_0_Sun");
            }
            if (sky.moonUp()) {
                assertVisibleBody(t, sky, ScanSkyModel.Body.MOON, sky.moonBodyAngle(),
                        "CEL_0_Moon" + sky.moonPhase());
            }
        }
    }

    @Test
    void legacyCycleAlwaysYieldsTheVisibleBody() {
        for (long t = 0; t < DAY; t += STEP) {
            ScanSkyModel.SkySample sky = legacySample(t);
            if (sky.sunUp()) {
                assertVisibleBody(t, sky, ScanSkyModel.Body.SUN, sky.sunBodyAngle(),
                        "CEL_0_Sun");
            }
            if (sky.moonUp()) {
                assertVisibleBody(t, sky, ScanSkyModel.Body.MOON, sky.moonBodyAngle(),
                        "CEL_0_Moon" + sky.moonPhase());
            }
        }
    }

    @Test
    void moonPhaseMatchesTheDay() {
        for (int day = 0; day < 8; day++) {
            long ticks = day * DAY + 18000L;
            ScanSkyModel.SkySample sky = timelineSample(ticks);
            assertTrue(sky.moonUp(), "moon up at midnight of day " + day);
            ScanSkyModel.Result result = ScanSkyModel.resolve(sky, aimAt(sky.moonBodyAngle()), day);
            assertEquals("CEL_" + day + "_Moon" + (day % 8), result.key());
            assertEquals(5 + day % 8, result.noteMeta());
        }
    }

    @Test
    void hiddenBodyIsNeverYielded() {
        for (long t = 0; t < DAY; t += STEP) {
            ScanSkyModel.SkySample timeline = timelineSample(t);
            if (!timeline.sunUp()) {
                assertNotEquals(ScanSkyModel.Body.SUN, ScanSkyModel
                        .resolve(timeline, aimAt(timeline.sunBodyAngle()), 0).body(), "sun t=" + t);
            }
            if (!timeline.moonUp()) {
                assertNotEquals(ScanSkyModel.Body.MOON, ScanSkyModel
                        .resolve(timeline, aimAt(timeline.moonBodyAngle()), 0).body(), "moon t=" + t);
            }
            ScanSkyModel.SkySample legacy = legacySample(t);
            if (!legacy.sunUp()) {
                assertNotEquals(ScanSkyModel.Body.SUN, ScanSkyModel
                        .resolve(legacy, aimAt(legacy.sunBodyAngle()), 0).body(), "legacy sun t=" + t);
            }
            if (!legacy.moonUp()) {
                assertNotEquals(ScanSkyModel.Body.MOON, ScanSkyModel
                        .resolve(legacy, aimAt(legacy.moonBodyAngle()), 0).body(), "legacy moon t=" + t);
            }
        }
    }

    @Test
    void starsOnlyWhenNoBodyIsAimedAt() {
        for (long t = 0; t < DAY; t += STEP) {
            ScanSkyModel.SkySample sky = timelineSample(t);
            if (sky.sunUp()) {
                assertNotEquals(ScanSkyModel.Body.STAR, ScanSkyModel
                        .resolve(sky, aimAt(sky.sunBodyAngle()), 0).body(), "sun t=" + t);
            }
            if (sky.moonUp()) {
                assertNotEquals(ScanSkyModel.Body.STAR, ScanSkyModel
                        .resolve(sky, aimAt(sky.moonBodyAngle()), 0).body(), "moon t=" + t);
            }
            if (sky.night()) {
                // Straight up facing south never satisfies the historical yaw
                // rule, so at night it must fall back to a star.
                assertEquals(ScanSkyModel.Body.STAR, ScanSkyModel
                        .resolve(sky, new ScanSkyModel.Aim(0.0F, -90.0F, Direction.SOUTH), 0)
                        .body(), "star t=" + t);
            }
        }
    }

    @Test
    void zenithYawQuirkIsPinned() {
        // Historical rule: |wrap(yaw + 90)| < 10, so the zenith needs yaw 270 (east).
        assertTrue(ScanSkyAngles.aligned(270.0F, -90.0F, 90));
        assertFalse(ScanSkyAngles.aligned(0.0F, -90.0F, 90));
        assertFalse(ScanSkyAngles.aligned(90.0F, -90.0F, 90));
        assertFalse(ScanSkyAngles.aligned(180.0F, -90.0F, 90));
    }
}
