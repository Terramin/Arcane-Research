package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.IFocusHost;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.common.items.wands.foci.Foci;

 
@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class FociEvents {
    private FociEvents() {
    }

    @SubscribeEvent
    public static void onStopUsing(LivingEntityUseItemEvent.Stop event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = event.getItem();
        if (!(stack.getItem() instanceof IFocusHost host)) {
            return;
        }
        if (host.getFocus(stack) instanceof Foci.HealFocus) {
            Foci.HealFocus.reset(player);
        }
        if (host.getFocus(stack) instanceof Foci.SmeltFocus) {
            Foci.SmeltFocus.clearState(player.getUUID());
        }
    }
}
