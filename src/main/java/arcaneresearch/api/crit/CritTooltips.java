package arcaneresearch.api.crit;

import arcaneresearch.api.items.ICriticalGear;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;





public final class CritTooltips {
    private CritTooltips() {
    }





    public static Component chanceLine(double percent) {
        return Component.translatable("tooltip.arcaneresearch.crit_chance", (int) Math.round(percent))
                .withStyle(ChatFormatting.GOLD);
    }





    public static Component damageLine(double percent) {
        return Component.translatable("tooltip.arcaneresearch.crit_damage", (int) Math.round(percent))
                .withStyle(ChatFormatting.GOLD);
    }





    public static void addGearTooltip(ItemStack stack, List<Component> tooltip) {


        if (!CritConfig.isEnabled()) {
            return;
        }


        if (stack.getItem() instanceof ICriticalGear gear) {
            double chance = gear.getCritChance(stack);
            double damage = gear.getCritDamage(stack);
            if (chance > 0.0D) {
                tooltip.add(chanceLine(chance));
            }
            if (damage > 0.0D) {
                tooltip.add(damageLine(damage));
            }
        }
    }
}
