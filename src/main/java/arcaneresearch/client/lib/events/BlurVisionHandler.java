package arcaneresearch.client.lib.events;

import arcaneresearch.Arcaneresearch;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class BlurVisionHandler {

    private BlurVisionHandler() {
    }

    @SubscribeEvent
    public static void onRenderGuiOverlayPre(RenderHudLayerEvent.Pre event) {
        if (ArcaneShaderHandler.isBlurActive() && VanillaHudLayers.CAMERA_OVERLAYS.equals(event.getName())) {
            event.setCanceled(true);
        }
    }
}
