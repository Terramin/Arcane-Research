package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.IFocusHost;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import arcaneresearch.common.items.wands.foci.Foci;

/** Clears channeled focus state when the player stops using a wand. */
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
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
