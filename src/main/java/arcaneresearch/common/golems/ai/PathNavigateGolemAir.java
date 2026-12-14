package arcaneresearch.common.golems.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Air navigation for flying golems. The direct-movement check starts the ray at the middle of
 * the golem's body, so wide golems do not clip their head or feet on blocks they can actually fly past.
 */
public class PathNavigateGolemAir extends net.minecraft.world.entity.ai.navigation.FlyingPathNavigation {

    public PathNavigateGolemAir(Mob mob, Level level) {
        super(mob, level);
        setCanFloat(true);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new FlightNodeProcessor();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    /**
     * The original golem navigator raised both ends of the ray by half the golem height:
     * the start through its {@code getTempMobPos} override and the end inside the raycast.
     * Raising both here keeps that behavior without changing path-following distances.
     */
    @Override
    protected boolean canMoveDirectly(Vec3 start, Vec3 end) {
        Vec3 from = new Vec3(start.x, start.y + this.mob.getBbHeight() * 0.5, start.z);
        Vec3 to = new Vec3(end.x, end.y + this.mob.getBbHeight() * 0.5, end.z);
        BlockHitResult hit = this.level.clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob));
        return hit.getType() == HitResult.Type.MISS;
    }
}
