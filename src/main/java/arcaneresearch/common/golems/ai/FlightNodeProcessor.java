package arcaneresearch.common.golems.ai;

import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;

/**
 * Node evaluator for flying golems. Installed by
 * {@link PathNavigateGolemAir#createPathFinder(int)}.
 */
public class FlightNodeProcessor extends FlyNodeEvaluator {

    public FlightNodeProcessor() {
        super();
        setCanPassDoors(true);
    }
}
