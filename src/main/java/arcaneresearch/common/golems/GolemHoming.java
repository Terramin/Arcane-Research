package arcaneresearch.common.golems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;

/**
 * Moves a golem back to its restricted home area when it gets stuck inside blocks or falls out
 * of the world.
 */
public final class GolemHoming {

    private GolemHoming() {
    }

    public static void teleportToRestriction(Mob mob) {
        if (!mob.hasRestriction()) {
            return;
        }
        BlockPos home = mob.getRestrictCenter();
        double oldX = mob.getX();
        double oldY = mob.getY();
        double oldZ = mob.getZ();
        double newX = home.getX() + 0.5;
        double newY = home.getY();
        double newZ = home.getZ() + 0.5;

        boolean foundCeiling = false;
        BlockPos check = home;
        while (!foundCeiling && check.getY() < mob.level().getMaxBuildHeight()) {
            if (mob.level().getBlockState(check.above()).blocksMotion()) {
                foundCeiling = true;
            } else {
                newY++;
                check = check.above();
            }
        }

        if (foundCeiling) {
            mob.setPos(newX, newY, newZ);
            if (mob.level().noCollision(mob)) {
                mob.getNavigation().stop();
                mob.resetFallDistance();
                return;
            }
            mob.setPos(oldX, oldY, oldZ);
        }
        mob.resetFallDistance();
    }
}
