package arcaneresearch.api.potions;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class PotionVisExhaust extends MobEffect {
    public PotionVisExhaust() {
        super(MobEffectCategory.HARMFUL, 0x555577);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false;
    }
}
