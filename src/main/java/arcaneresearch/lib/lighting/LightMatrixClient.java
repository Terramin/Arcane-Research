package arcaneresearch.lib.lighting;

import arcaneresearch.Arcaneresearch;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;







@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class LightMatrixClient {

    private LightMatrixClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> LightMatrix.ambientOcclusion =
                () -> Minecraft.getInstance().options.ambientOcclusion().get());
    }
}
