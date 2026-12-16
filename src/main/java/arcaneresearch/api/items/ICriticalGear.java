package arcaneresearch.api.items;

import arcaneresearch.api.crit.CritStats;
import net.minecraft.world.item.ItemStack;







public interface ICriticalGear {




    double getCritChance(ItemStack stack);





    double getCritDamage(ItemStack stack);







    default CritStats getCritStats(ItemStack stack) {
        return CritStats.of(getCritChance(stack), getCritDamage(stack));
    }
}
