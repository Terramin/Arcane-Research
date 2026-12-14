package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.parts.GolemMaterial;

/**
 * Pure stat calculations for a golem. Keeping these free of Minecraft state makes the balance
 * numbers easy to review and test.
 */
public final class GolemStats {

    public static final int BASE_HEALTH = 10;

    private GolemStats() {
    }

    public static int maxHealth(IGolemProperties props) {
        GolemMaterial material = props.getMaterial();
        int health = BASE_HEALTH + (material != null ? material.healthMod : 0);
        if (props.hasTrait(EnumGolemTrait.FRAGILE)) {
            health = (int) (health * 0.75);
        }
        return health + props.getRank();
    }

    public static int armor(IGolemProperties props) {
        GolemMaterial material = props.getMaterial();
        int armor = material != null ? material.armor : 0;
        if (props.hasTrait(EnumGolemTrait.ARMORED)) {
            armor = (int) Math.max(armor * 1.5, armor + 1);
        }
        if (props.hasTrait(EnumGolemTrait.FRAGILE)) {
            armor = (int) (armor * 0.75);
        }
        return armor;
    }

    public static double attackDamage(IGolemProperties props) {
        if (!props.hasTrait(EnumGolemTrait.FIGHTER)) {
            return 0.0;
        }
        GolemMaterial material = props.getMaterial();
        double damage = material != null ? material.damage : 0.0;
        if (props.hasTrait(EnumGolemTrait.BRUTAL)) {
            damage = Math.max(damage * 1.5, damage + 1.0);
        }
        return damage + props.getRank() * 0.25;
    }

    public static double followRange(IGolemProperties props) {
        return props.hasTrait(EnumGolemTrait.SCOUT) ? 56.0 : 40.0;
    }

    public static int homeRadius(IGolemProperties props) {
        return props.hasTrait(EnumGolemTrait.SCOUT) ? 48 : 32;
    }

    public static float stepHeight(IGolemProperties props) {
        return props.hasTrait(EnumGolemTrait.WHEELED) ? 0.5f : 0.6f;
    }

    public static float moveSpeed(IGolemProperties props) {
        float speed = 1.0f + props.getRank() * 0.025f;
        if (props.hasTrait(EnumGolemTrait.LIGHT)) {
            speed += 0.2f;
        }
        if (props.hasTrait(EnumGolemTrait.HEAVY)) {
            speed -= 0.175f;
        }
        if (props.hasTrait(EnumGolemTrait.FLYER)) {
            speed -= 0.33f;
        }
        if (props.hasTrait(EnumGolemTrait.WHEELED)) {
            speed += 0.25f;
        }
        return speed;
    }
}
