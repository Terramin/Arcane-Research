package arcaneresearch.api.lifesteal;

import arcaneresearch.api.lifesteal.events.LifestealAppliedEvent;
import arcaneresearch.api.lifesteal.events.LifestealEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;





public final class LifestealManager {
    private LifestealManager() {
    }





    public static LifestealStats resolveStats(Player player) {
        return LifestealModifiers.apply(player, LifestealStats.NONE);
    }





    public static boolean tryLifesteal(Player player, LivingEntity target, float damage) {
        return apply(player, target, resolveStats(player), damage);
    }





    public static boolean apply(Player player, LivingEntity target, LifestealStats stats, float damage) {
        if (damage <= 0.0F || player == target || !stats.canLifesteal()) {
            return false;
        }


        if (player.getRandom().nextFloat() >= stats.getChanceMultiplier()) {
            return false;
        }

        float heal = (float) stats.getHeal();
        LifestealEvent event = new LifestealEvent(player, target, stats, heal);


        if (LifestealEvent.BUS.post(event)) {
            return false;
        }
        return healAndNotify(player, target, event.getAmount());
    }














    public static boolean applyFlatHeal(Player player, LivingEntity target, float amount) {
        if (amount <= 0.0F || player == target) {
            return false;
        }
        LifestealEvent event = new LifestealEvent(player, target, LifestealStats.NONE, amount);
        if (LifestealEvent.BUS.post(event)) {
            return false;
        }
        return healAndNotify(player, target, event.getAmount());
    }






    private static boolean healAndNotify(Player player, LivingEntity target, float amount) {

        float finalHeal = Math.min(amount, player.getMaxHealth() - player.getHealth());

        if (!(finalHeal > 0.0F)) {
            return false;
        }
        player.heal(finalHeal);

        LifestealAppliedEvent.BUS.post(new LifestealAppliedEvent(player, target, finalHeal));
        return true;
    }
}
