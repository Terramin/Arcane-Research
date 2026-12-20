package arcaneresearch.client.renderers.item;

import arcaneresearch.Arcaneresearch;
import java.util.Map;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

/**
 * Adds the focus-on-gauntlet overlay to the caster item model. The base model keeps rendering
 * normally; the special renderer only draws the slotted focus on top of it.
 */
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class CasterItemModelEvents {
    private CasterItemModelEvents() {
    }

    @SubscribeEvent
    public static void bakeItemModel(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        Identifier key = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "caster_basic");
        ItemModel base = models.get(key);
        if (base != null && !(base instanceof CustomRendererItemModel)) {
            models.put(key, new CustomRendererItemModel(base, new CasterItemRenderer()));
        }
    }
}
