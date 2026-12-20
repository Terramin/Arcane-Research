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




public final class GolemCombat {

    private GolemCombat() {
    }

    public static boolean meleeAttack(EntityArcaneresearchGolem golem, Entity target) {
        AttributeInstance attack = golem.getAttribute(Attributes.ATTACK_DAMAGE);
        float damage = (float) (attack != null ? attack.getValue() : 0.0);
        int knockback = (int) golem.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        net.minecraft.world.damagesource.DamageSource source = golem.damageSources().mobAttack(golem);
        if (target instanceof LivingEntity livingTarget
                && golem.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(serverLevel, golem.getMainHandItem(), livingTarget, source, damage);
            knockback += (int) EnchantmentHelper.modifyKnockback(
                    serverLevel, golem.getMainHandItem(), livingTarget, source, 0.0F);
        }

        boolean hit = target.hurtOrSimulate(source, damage);
        if (!hit) {
            return false;
        }

        IGolemProperties props = golem.getProperties();
        if (target instanceof LivingEntity living && props.hasTrait(EnumGolemTrait.DEFT)) {
            living.setInvulnerableTime(100);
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
        if (golem.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            EnchantmentHelper.doPostAttackEffects(serverLevel, target, source);
        }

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
