package arcaneresearch.common.lib.potions;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;







public class PotionLifeLeach extends MobEffect {
     
    public static final int COLOUR = 0x9E1B2F;





    public PotionLifeLeach() {
        super(MobEffectCategory.BENEFICIAL, COLOUR);
    }












    public static float healFor(int amplifier) {
        return (float) (1 + Math.max(0, amplifier));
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
