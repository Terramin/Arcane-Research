package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.parts.GolemArm;
import arcaneresearch.common.golems.ai.AIFollowOwner;
import arcaneresearch.common.golems.ai.AIGotoBlock;
import arcaneresearch.common.golems.ai.AIGotoEntity;
import arcaneresearch.common.golems.ai.AIGotoHome;
import arcaneresearch.common.golems.ai.AIOwnerHurtByTarget;
import arcaneresearch.common.golems.ai.AIOwnerHurtTarget;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;

/**
 * Builds the golem goal/target selectors from its current properties.
 */
public final class GolemGoals {

    private GolemGoals() {
    }

    public static void rebuild(EntityArcaneresearchGolem golem, GoalSelector goals, GoalSelector targets) {
        goals.removeAllGoals(goal -> true);
        targets.removeAllGoals(goal -> true);

        IGolemProperties props = golem.getProperties();

        if (golem.isFollowingOwner()) {
            goals.addGoal(4, new AIFollowOwner(golem, 1.0, 10.0f, 2.0f));
        } else {
            goals.addGoal(3, new AIGotoEntity(golem));
            goals.addGoal(4, new AIGotoBlock(golem));
            goals.addGoal(5, new AIGotoHome(golem));
        }
        goals.addGoal(8, new LookAtPlayerGoal(golem, Player.class, 8.0f));
        goals.addGoal(9, new RandomLookAroundGoal(golem));

        if (!props.hasTrait(EnumGolemTrait.FIGHTER)) {
            return;
        }
        if (golem.getNavigation() instanceof GroundPathNavigation) {
            goals.addGoal(0, new FloatGoal(golem));
        }
        if (props.hasTrait(EnumGolemTrait.RANGED)) {
            GolemArm arms = props.getArms();
            if (arms != null && arms.function != null) {
                Goal rangedGoal = arms.function.getRangedAttackAI(golem);
                if (rangedGoal != null) {
                    goals.addGoal(1, rangedGoal);
                }
            }
        }
        goals.addGoal(2, new MeleeAttackGoal(golem, 1.15, false));
        if (golem.isFollowingOwner()) {
            targets.addGoal(1, new AIOwnerHurtByTarget(golem));
            targets.addGoal(2, new AIOwnerHurtTarget(golem));
        }
        targets.addGoal(3, new HurtByTargetGoal(golem));
    }
}
