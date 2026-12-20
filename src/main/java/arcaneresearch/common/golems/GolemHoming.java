package arcaneresearch.common.golems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;





public final class GolemHoming {

    private GolemHoming() {
    }

    public static void teleportToRestriction(Mob mob) {
        if (!mob.hasHome()) {
            return;
        }
        BlockPos home = mob.getHomePosition();
        double oldX = mob.getX();
        double oldY = mob.getY();
        double oldZ = mob.getZ();
        double newX = home.getX() + 0.5;
        double newY = home.getY();
        double newZ = home.getZ() + 0.5;

        boolean foundCeiling = false;
        BlockPos check = home;
        while (!foundCeiling && check.getY() < mob.level().getMaxY()) {
            net.minecraft.world.level.block.state.BlockState above =
                    mob.level().getBlockState(check.above());
            if (above.isSolid()
                    && !above.is(net.minecraft.world.level.block.Blocks.COBWEB)
                    && !above.is(net.minecraft.world.level.block.Blocks.BAMBOO_SAPLING)) {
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
