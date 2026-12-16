package arcaneresearch.api.crit.events;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import arcaneresearch.api.event.ModEventBus;





public class CriticalHitAppliedEvent extends Event {
    public static final ModEventBus<CriticalHitAppliedEvent> BUS = ModEventBus.create(CriticalHitAppliedEvent.class);


    private final Player player;


    private final Entity target;


    private final float damage;

    public CriticalHitAppliedEvent(Player player, Entity target, float damage) {
        this.player = player;
        this.target = target;
        this.damage = damage;
    }

     
    public Player getPlayer() {
        return player;
    }

     
    public Entity getTarget() {
        return target;
    }

     
    public float getDamage() {
        return damage;
    }
}
