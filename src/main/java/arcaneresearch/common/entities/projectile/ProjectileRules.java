package arcaneresearch.common.entities.projectile;

import net.minecraft.world.entity.Entity;
import arcaneresearch.api.entities.IEldritchMob;

public final class ProjectileRules {
    private ProjectileRules() {
    }

    public static boolean isFriendly(Entity owner, Entity target) {
        if (owner == null || target == null) {
            return false;
        }
        if (target == owner) {
            return true;
        }
        return owner instanceof IEldritchMob && target instanceof IEldritchMob;
    }
}
