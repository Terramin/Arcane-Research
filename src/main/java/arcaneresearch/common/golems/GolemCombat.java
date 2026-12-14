package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.parts.GolemArm;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

/**
 * Melee attack of a golem, including enchantments, trait effects and arm functions.
 */
public final class GolemCombat {

    private GolemCombat() {
    }

    public static boolean meleeAttack(EntityArcaneresearchGolem golem, Entity target) {
        AttributeInstance attack = golem.getAttribute(Attributes.ATTACK_DAMAGE);
        float damage = (float) (attack != null ? attack.getValue() : 0.0);
        int knockback = 0;
        if (target instanceof LivingEntity livingTarget) {
            damage += EnchantmentHelper.getDamageBonus(golem.getMainHandItem(), livingTarget.getMobType());
            knockback += EnchantmentHelper.getKnockbackBonus(golem);
        }

        boolean hit = target.hurt(golem.damageSources().mobAttack(golem), damage);
        if (!hit) {
            return false;
        }

        IGolemProperties props = golem.getProperties();
        if (target instanceof LivingEntity living && props.hasTrait(EnumGolemTrait.DEFT)) {
            living.invulnerableTime = 100;
        }
        if (knockback > 0) {
            float radians = golem.getYRot() * Mth.DEG_TO_RAD;
            target.setDeltaMovement(target.getDeltaMovement().add(
                    -Mth.sin(radians) * knockback * 0.5,
                    0.1,
                    Mth.cos(radians) * knockback * 0.5));
            Vec3 motion = golem.getDeltaMovement();
            golem.setDeltaMovement(motion.x * 0.6, motion.y, motion.z * 0.6);
        }
        int fire = EnchantmentHelper.getFireAspect(golem);
        if (fire > 0) {
            target.setSecondsOnFire(fire * 4);
        }
        EnchantmentHelper.doPostHurtEffects(golem, target);

        GolemArm arms = props.getArms();
        if (arms != null && arms.function != null) {
            arms.function.onMeleeAttack(golem, target);
        }
        if (target instanceof Mob && !target.isAlive()) {
            golem.addRankXp(8);
        }
        return true;
    }
}
