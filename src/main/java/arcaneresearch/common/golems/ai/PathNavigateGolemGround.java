package arcaneresearch.common.golems.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;

/**
 * Ground navigation for golems. It floats through water and uses a node evaluator that lets
 * golems pass open doors without opening or breaking them.
 *
 * <p>Target lifting (positions in the air or inside blocks) and cauldron node lifting are
 * already done by {@link GroundPathNavigation#createPath} and {@code PathNavigation#trimPath()}
 * in 1.20.1, so they are not duplicated here.</p>
 */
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
        return canPassDoors();
    }

    public void setEnterDoors(boolean enterDoors) {
        setCanPassDoors(enterDoors);
    }

    @Override
    public void setAvoidSun(boolean avoidSun) {
        // Golems ignore sunlight, matching the original mod.
    }
}
