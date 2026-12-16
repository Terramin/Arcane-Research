package arcaneresearch.common.golems.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;









public class PathNavigateGolemGround extends GroundPathNavigation {

    public PathNavigateGolemGround(Mob mob, Level level) {
        super(mob, level);
        setCanFloat(true);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new GolemNodeProcessor();
        this.nodeEvaluator.setCanPassDoors(true);
        this.nodeEvaluator.setCanOpenDoors(false);
        this.nodeEvaluator.setCanFloat(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    public boolean getEnterDoors() {
        return this.nodeEvaluator.canPassDoors();
    }

    public void setEnterDoors(boolean enterDoors) {
        this.nodeEvaluator.setCanPassDoors(enterDoors);
    }

    @Override
    public void setAvoidSun(boolean avoidSun) {

    }
}
