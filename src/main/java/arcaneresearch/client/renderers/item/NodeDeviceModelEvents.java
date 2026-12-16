package arcaneresearch.client.renderers.item;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.items.aura.ItemNodeDevice;
import java.util.Map;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class NodeDeviceModelEvents {
    private NodeDeviceModelEvents() {
    }

    @SubscribeEvent
    public static void bakeNodeDeviceModels(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        wrap(models, "node_converter", ItemNodeDevice.Kind.CONVERTER);
        wrap(models, "node_stabilizer", ItemNodeDevice.Kind.STABILIZER);
        wrap(models, "node_stabilizer_advanced", ItemNodeDevice.Kind.ADVANCED);
        wrap(models, "node_transducer", ItemNodeDevice.Kind.TRANSDUCER);
        wrap(models, "vis_relay", ItemNodeDevice.Kind.RELAY);
    }

    private static void wrap(Map<Identifier, ItemModel> models, String path, ItemNodeDevice.Kind kind) {
        Identifier key = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
        if (models.containsKey(key)) {
            models.put(key, new CustomRendererItemModel(EmptyModel.INSTANCE,
                    new NodeDeviceItemRenderer(kind)));
        }
    }
}
