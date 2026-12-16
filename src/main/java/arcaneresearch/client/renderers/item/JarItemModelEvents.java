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
public final class JarItemModelEvents {
    private JarItemModelEvents() {
    }

    @SubscribeEvent
    public static void bakeJarItemModels(ModelEvent.ModifyBakingResult event) {
        Map<Identifier, ItemModel> models = event.getBakingResult().itemStackModels();
        for (String path : new String[]{"jar_normal", "jar_gold", "jar_brass", "jar_thaumium", "jar_void"}) {
            Identifier key = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
            ItemModel base = models.get(key);
            if (base != null && !(base instanceof JarItemModel)) {
                models.put(key, new JarItemModel(base, new JarItemRenderer()));
            }
        }
        Identifier riftKey = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "rift_jar");
        ItemModel riftBase = models.get(riftKey);
        if (riftBase != null) {
            models.put(riftKey, new CustomRendererItemModel(riftBase, new RiftJarItemRenderer(),
                    false, true));
        }
    }
}
