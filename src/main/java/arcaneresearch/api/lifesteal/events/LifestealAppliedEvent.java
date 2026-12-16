package arcaneresearch.api.lifesteal.events;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import arcaneresearch.api.event.ModEventBus;





public class LifestealAppliedEvent extends Event {
    public static final ModEventBus<LifestealAppliedEvent> BUS = ModEventBus.create(LifestealAppliedEvent.class);
     
    private final Player player;
     
    private final LivingEntity target;
     
    private final float amount;

    public LifestealAppliedEvent(Player player, LivingEntity target, float amount) {
        this.player = player;
        this.target = target;
        this.amount = amount;
    }

     
    public Player getPlayer() {
        return player;
    }

     
    public LivingEntity getTarget() {
        return target;
    }

     
    public float getAmount() {
        return amount;
    }
}
