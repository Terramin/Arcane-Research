package arcaneresearch.common.lib.utils;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import arcaneresearch.init.ModEffects;

public final class WarpRules {

    private WarpRules() {
    }

    public static int nextCounter(int counter, int gearWarp) {
        return (int) (counter - Math.max(5.0, Math.sqrt(counter) * 2.0 - gearWarp * 2));
    }

    public static boolean isMilkImmune(Holder<MobEffect> effect) {
        if (effect == null) {
            return false;
        }
        return effect.equals(ModEffects.VIS_EXHAUST.holder())
                || effect.equals(ModEffects.THAUMARHIA.holder())
                || effect.equals(ModEffects.UNNATURAL_HUNGER.holder())
                || effect.equals(ModEffects.SUN_SCORNED.holder())
                || effect.equals(ModEffects.INFECTIOUS_VIS_EXHAUST.holder())
                || effect.equals(ModEffects.DEATH_GAZE.holder());
    }

    public static MobEffectInstance applyWarpCuratives(MobEffectInstance effect, boolean hunger) {
        return effect;
    }
}
