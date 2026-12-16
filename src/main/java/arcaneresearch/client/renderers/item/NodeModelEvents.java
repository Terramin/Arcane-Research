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
public class NodeModelEvents {
    @SubscribeEvent
    public static void bakeNodeModels(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        for (String path : new String[]{"jar_node", "aura_node"}) {
            Identifier key = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
            ItemModel base = models.get(key);
            if (base != null && !(base instanceof CustomRendererItemModel)) {
                models.put(key, new CustomRendererItemModel(base,
                        new NodeItemRenderer("jar_node".equals(path)), true));
            }
        }
    }
}
