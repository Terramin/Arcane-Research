package arcaneresearch.client.renderers.item;

import arcaneresearch.Arcaneresearch;
import java.util.Map;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class HungryChestItemModelEvents {
    private HungryChestItemModelEvents() {
    }

    @SubscribeEvent
    public static void bakeItemModel(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        Identifier key = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "hungry_chest");
        ItemModel base = models.get(key);
        if (base != null && !(base instanceof CustomRendererItemModel)) {
            models.put(key, new CustomRendererItemModel(base, new HungryChestItemRenderer(), true));
        }
    }
}
