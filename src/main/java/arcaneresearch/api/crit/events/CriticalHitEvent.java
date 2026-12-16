package arcaneresearch.api.crit.events;

import arcaneresearch.api.crit.CritStats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import arcaneresearch.api.event.ModEventBus;







public class CriticalHitEvent extends Event implements ICancellableEvent {
    public static final ModEventBus<CriticalHitEvent> BUS = ModEventBus.create(CriticalHitEvent.class);




    private final Player player;


    private final Entity target;


    private CritStats stats;


    private float damage;

    public CriticalHitEvent(Player player, Entity target, CritStats stats, float damage) {
        this.player = player;
        this.target = target;
        this.stats = stats;
        this.damage = damage;
    }

     
    public Player getPlayer() {
        return player;
    }

     
    public Entity getTarget() {
        return target;
    }

     
    public CritStats getStats() {
        return stats;
    }

     
    public void setStats(CritStats stats) {


        this.stats = stats;
    }

     
    public float getDamage() {
        return damage;
    }

     
    public void setDamage(float damage) {
        this.damage = damage;
    }
}
