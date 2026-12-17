package arcaneresearch.api.crit;

import arcaneresearch.Arcaneresearch;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;





@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class CritEventHandler {
    private CritEventHandler() {
    }





    @SubscribeEvent
    public static void onItemAttributeModifiers(net.neoforged.neoforge.event.ItemAttributeModifierEvent event) {
        CritManager.addGearModifiers(event);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {


        Player original = event.getOriginal();


        Player clone = event.getEntity();
        clone.getAttribute(CritAttributes.CRIT_CHANCE.holder()).setBaseValue(
                original.getAttribute(CritAttributes.CRIT_CHANCE.holder()).getBaseValue());
        clone.getAttribute(CritAttributes.CRIT_DAMAGE.holder()).setBaseValue(
                original.getAttribute(CritAttributes.CRIT_DAMAGE.holder()).getBaseValue());
    }
}
