package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.common.golems.ai.PathNavigateGolemAir;
import arcaneresearch.common.golems.ai.PathNavigateGolemGround;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.level.Level;

/**
 * Chooses the navigator that matches the golem's movement traits.
 */
public final class GolemNavigator {

    private GolemNavigator() {
    }

    public static PathNavigation create(IGolemProperties props, Mob mob, Level level) {
        if (props.hasTrait(EnumGolemTrait.FLYER)) {
            return new PathNavigateGolemAir(mob, level);
        }
        if (props.hasTrait(EnumGolemTrait.CLIMBER)) {
            return new WallClimberNavigation(mob, level);
        }
        return new PathNavigateGolemGround(mob, level);
    }

    public static boolean matches(PathNavigation navigation, IGolemProperties props) {
        if (props.hasTrait(EnumGolemTrait.FLYER)) {
            return navigation instanceof PathNavigateGolemAir;
        }
        if (props.hasTrait(EnumGolemTrait.CLIMBER)) {
            return navigation instanceof WallClimberNavigation;
        }
        return navigation instanceof PathNavigateGolemGround;
    }
}
