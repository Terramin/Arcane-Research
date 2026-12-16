package arcaneresearch.api.lifesteal.events;

import arcaneresearch.api.lifesteal.LifestealStats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import arcaneresearch.api.event.ModEventBus;







public class LifestealEvent extends Event implements ICancellableEvent {
    public static final ModEventBus<LifestealEvent> BUS = ModEventBus.create(LifestealEvent.class);
     
    private final Player player;
     
    private final LivingEntity target;
     
    private LifestealStats stats;
     
    private float amount;

    public LifestealEvent(Player player, LivingEntity target, LifestealStats stats, float amount) {
        this.player = player;
        this.target = target;
        this.stats = stats;
        this.amount = amount;
    }

     
    public Player getPlayer() {
        return player;
    }

     
    public LivingEntity getTarget() {
        return target;
    }

     
    public LifestealStats getStats() {
        return stats;
    }

     
    public void setStats(LifestealStats stats) {



        this.stats = stats;
    }

     
    public float getAmount() {
        return amount;
    }

     
    public void setAmount(float amount) {
        this.amount = amount;
    }
}
