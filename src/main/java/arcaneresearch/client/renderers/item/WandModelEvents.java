package arcaneresearch.client.renderers.item;

import arcaneresearch.Arcaneresearch;
import java.util.Map;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public class WandModelEvents {
    @SubscribeEvent
    public static void prepareWandModels(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        Identifier wandKey = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "wand");
        Identifier staffKey = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "staff");
        ItemModel wandBase = models.get(wandKey);
        if (wandBase == null) {
            return;
        }
        ItemModel staffBase = models.get(staffKey);
        ItemModel staff = staffBase != null
                ? new CustomRendererItemModel(staffBase, new WandItemRenderer(), true)
                : new CustomRendererItemModel(wandBase, new WandItemRenderer(), true);
        models.put(wandKey, new WandDisplayModel(
                new CustomRendererItemModel(wandBase, new WandItemRenderer(), true), staff));
    }
}
