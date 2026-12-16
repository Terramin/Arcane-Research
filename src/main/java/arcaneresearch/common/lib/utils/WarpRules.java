package arcaneresearch.common.lib.utils;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import arcaneresearch.init.ModItems;

 
public final class WarpRules {

    private WarpRules() {
    }










    public static int nextCounter(int counter, int gearWarp) {
        return (int) (counter - Math.max(5.0, Math.sqrt(counter) * 2.0 - gearWarp * 2));
    }









    public static MobEffectInstance applyWarpCuratives(MobEffectInstance effect, boolean hunger) {

        return effect;
    }
}
