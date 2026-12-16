package arcaneresearch.lib.render;

import arcaneresearch.Arcaneresearch;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.io.IOException;









@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class CCModelClient {

    private CCModelClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> CCModel.setResourceOpener(id -> {
            try {
                return Minecraft.getInstance().getResourceManager().getResource(id)
                        .orElseThrow(() -> new IOException("Missing model: " + id)).open();
            } catch (IOException e) {
                throw new RuntimeException("failed to open model: " + id, e);
            }
        }));
    }
}
