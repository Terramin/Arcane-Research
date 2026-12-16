package arcaneresearch.common.lib.potions;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class PotionBlurredVision extends MobEffect {
    public PotionBlurredVision() {
        super(MobEffectCategory.HARMFUL, 0x888888);
    }

    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel serverLevel, LivingEntity target, int amplifier) {
        applyLegacyEffectTick(target, amplifier);
        return true;
    }
    private void applyLegacyEffectTick(LivingEntity target, int amplifier) {
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false;
    }
}
