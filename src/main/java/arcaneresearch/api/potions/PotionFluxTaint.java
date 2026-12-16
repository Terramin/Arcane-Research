package arcaneresearch.api.potions;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.api.damagesource.DamageSourceArcaneresearch;
import arcaneresearch.api.entities.ITaintedMob;
import arcaneresearch.common.entities.monster.mods.ChampionModifier;

public class PotionFluxTaint extends MobEffect {
    public PotionFluxTaint() {
        super(MobEffectCategory.HARMFUL, 0x6600AA);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity target, int amplifier) {
        if (target instanceof ITaintedMob) {
            target.heal(1);
            return true;
        }
        if (ChampionModifier.getChampionId(target) == ChampionModifier.TAINTED_ID) {
            target.heal(1);
            return true;
        }
        if (!target.isInvertedHealAndHarm()
                && (target.getMaxHealth() > 1 || target instanceof Player)) {
            target.hurt(DamageSourceArcaneresearch.createTaint(serverLevel), 1);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int k = 40 >> amplifier;
        return k > 0 ? duration % k == 0 : true;
    }
}
