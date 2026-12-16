package arcaneresearch.client.renderers.model;

import arcaneresearch.Arcaneresearch;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

 





@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ConnectedGlassModelEvents {
    private ConnectedGlassModelEvents() {
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        int replaced = ConnectedGlassModel.install(event.getBakingResult().blockStateModels());
        if (replaced > 0) {
            Arcaneresearch.LOGGER.info("Wrapped {} connected glass block state models", replaced);
        }
    }
}
