package arcaneresearch.common.tiles.essentia;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;









public final class JarBrainRules {

     
    public static final int DEFAULT_MAX_XP = 2000;
     
    public static final int EAT_DELAY = 40;
     
    public static final long INITIAL_SIGH_DELAY = 1500L;
     
    public static final long SIGH_BASE_DELAY = 5000L;
     
    public static final int SIGH_JITTER = 25000;
     
    public static final double PULL_RADIUS = 8.0;
     
    public static final double PULL_DIVISOR = 25.0;
     
    public static final double PULL_HORIZONTAL = 0.3;
     
    public static final double PULL_VERTICAL = 0.5;
     
    public static final double EAT_HALF_SIZE = 0.6;
     
    public static final float ROTATION_SPEED = 0.04f;
     
    public static final float IDLE_DRIFT = 0.01f;
     
    public static final float BOB_STEP = 1.0f / 14.0f;
     
    public static final float BOB_AMPLITUDE = 0.03f;
     
    public static final int COMPARATOR_STEPS = 14;
     
    public static final int ORB_VALUE_CAP = 64;

    private JarBrainRules() {
    }








    public record Pull(double x, double y, double z) {
    }







    public record Bounds(double minX, double minY, double minZ,
                         double maxX, double maxY, double maxZ) {
    }

     
    public static boolean serverMayEat(int xp, int maxXp, int eatDelay) {
        return xp < maxXp && eatDelay == 0;
    }






    public static boolean serverMayPull(int xp, int maxXp, int eatDelay, boolean orbNearby) {
        return orbNearby && serverMayEat(xp, maxXp, eatDelay);
    }





    public static boolean clientMayWatch(int xp, int maxXp, boolean orbNearby) {
        return !(xp < maxXp && orbNearby);
    }

     
    public static boolean clientMayPull(int xp, int maxXp, int eatDelay, boolean orbNearby) {
        return serverMayPull(xp, maxXp, eatDelay, orbNearby);
    }





    public static int clampXp(int xp, int maxXp) {
        if (xp < 0) {
            return 0;
        }
        return Math.min(xp, Math.max(maxXp, 0));
    }







    public static float fillPercent(int xp, int maxXp) {
        if (maxXp <= 0) {
            return 0.0f;
        }
        return (float) clampXp(xp, maxXp) / maxXp;
    }





    public static int comparatorOutput(int xp, int maxXp) {
        if (xp <= 0 || maxXp <= 0) {
            return 0;
        }
        return 1 + (int) (fillPercent(xp, maxXp) * COMPARATOR_STEPS);
    }

     
    public static float wrapAngle(float angle) {
        if (!Float.isFinite(angle)) {
            return 0.0f;
        }
        float twoPi = (float) (Math.PI * 2.0);
        angle %= twoPi;
        if (angle >= (float) Math.PI) {
            angle -= twoPi;
        }
        if (angle < -(float) Math.PI) {
            angle += twoPi;
        }
        return angle;
    }

     
    public static float chaseTarget(float current, float target, float speed) {
        float wrapped = wrapAngle(current);
        return wrapped + wrapAngle(target - wrapped) * speed;
    }

     
    public static float idleTarget(float target) {
        return wrapAngle(target + IDLE_DRIFT);
    }

     
    public static float advanceBob(float phase) {
        return phase + BOB_STEP;
    }





    public static float bobY(float phase) {
        if (!Float.isFinite(phase)) {
            return 0.0f;
        }
        return (float) Math.sin(phase) * BOB_AMPLITUDE;
    }





    public static Pull orbPull(double cx, double cy, double cz,
                               double ox, double oy, double oz) {
        double dx = (cx - ox) / PULL_DIVISOR;
        double dy = (cy - oy) / PULL_DIVISOR;
        double dz = (cz - oz) / PULL_DIVISOR;
        if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(dz)) {
            return new Pull(0.0, 0.0, 0.0);
        }
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double strength = 1.0 - dist;
        if (strength <= 0.0 || dist <= 1e-6) {
            return new Pull(0.0, 0.0, 0.0);
        }
        strength *= strength;
        return new Pull(
                dx / dist * strength * PULL_HORIZONTAL,
                dy / dist * strength * PULL_VERTICAL,
                dz / dist * strength * PULL_HORIZONTAL);
    }

     
    public static Bounds eatBox(double cx, double cy, double cz) {
        return new Bounds(cx - EAT_HALF_SIZE, cy - EAT_HALF_SIZE, cz - EAT_HALF_SIZE,
                cx + EAT_HALF_SIZE, cy + EAT_HALF_SIZE, cz + EAT_HALF_SIZE);
    }

     
    public static Bounds pullBox(double blockX, double blockY, double blockZ) {
        return new Bounds(blockX - PULL_RADIUS, blockY - PULL_RADIUS, blockZ - PULL_RADIUS,
                blockX + 1.0 + PULL_RADIUS, blockY + 1.0 + PULL_RADIUS, blockZ + 1.0 + PULL_RADIUS);
    }

     
    public static long nextSigh(long now, IntSupplier jitter) {
        return now + SIGH_BASE_DELAY + jitter.getAsInt();
    }

     
    public static int orbValueCap(int xp) {
        return Math.min(Math.max(xp, 0) + 1, ORB_VALUE_CAP);
    }

     
    public static int[] splitOrbValues(int xp) {
        if (xp <= 0) {
            return new int[0];
        }
        List<Integer> parts = new ArrayList<>();
        int remaining = xp;
        while (remaining > 0) {
            int part = orbSplit(remaining);
            parts.add(part);
            remaining -= part;
        }
        int[] result = new int[parts.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = parts.get(i);
        }
        return result;
    }

     
    private static int orbSplit(int xp) {
        if (xp >= 2477) return 2477;
        if (xp >= 1237) return 1237;
        if (xp >= 617) return 617;
        if (xp >= 307) return 307;
        if (xp >= 149) return 149;
        if (xp >= 73) return 73;
        if (xp >= 37) return 37;
        if (xp >= 17) return 17;
        if (xp >= 7) return 7;
        if (xp >= 3) return 3;
        return 1;
    }

     
    public static int xpForLevel(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level <= 16) {
            return level * level + 6 * level;
        }
        if (level <= 31) {
            return (int) (2.5 * level * level - 40.5 * level + 360);
        }
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }








    public static int dispenseAmount(int xp, int level, boolean all) {
        if (xp <= 0) {
            return 0;
        }
        if (all) {
            return xp;
        }
        int needed = xpForLevel(level + 1) - xpForLevel(level);
        return Math.min(xp, Math.max(needed, 0));
    }
}
