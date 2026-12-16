package arcaneresearch.client.renderers.item;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.items.wands.WandItems;
import arcaneresearch.init.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ItemClientExtensions {
    private ItemClientExtensions() {
    }

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(WandUseAnimation.HAND_EXTENSION, WandItems.WAND.get());
        event.registerItem(SwordBlockAnimation.HAND_EXTENSION, ModItems.ELEMENTAL_SWORD.get());
    }
}
