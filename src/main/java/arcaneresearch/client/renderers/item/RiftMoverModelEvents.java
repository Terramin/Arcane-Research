package arcaneresearch.client.renderers.item;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.tile.RiftMoverModels;
import java.util.Map;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class RiftMoverModelEvents {
    private RiftMoverModelEvents() {
    }

    @SubscribeEvent
    public static void bakeRiftMoverModels(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        wrap(models, "rift_mover_input", RiftMoverModels.Kind.INPUT);
        wrap(models, "rift_mover_output", RiftMoverModels.Kind.OUTPUT);
    }

    private static void wrap(Map<Identifier, ItemModel> models, String path, RiftMoverModels.Kind kind) {
        Identifier key = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
        if (models.containsKey(key)) {
            models.put(key, new CustomRendererItemModel(EmptyModel.INSTANCE,
                    new RiftMoverItemRenderer(kind)));
        }
    }
}
