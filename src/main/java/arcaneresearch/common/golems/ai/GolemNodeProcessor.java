package arcaneresearch.common.golems.ai;

import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/**
 * Node evaluator for walking golems: they squeeze through open doors but never open or break
 * them. Installed by {@link PathNavigateGolemGround#createPathFinder(int)}.
 */
public class GolemNodeProcessor extends WalkNodeEvaluator {

    public GolemNodeProcessor() {
        super();
        setCanPassDoors(true);
        setCanOpenDoors(false);
    }
}
