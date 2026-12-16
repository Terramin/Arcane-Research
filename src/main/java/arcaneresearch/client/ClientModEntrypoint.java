package arcaneresearch.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.itemmodel.ItemModelPropertyTypes;
import arcaneresearch.client.tint.ItemTintSourceTypes;
import arcaneresearch.discovered.client.DiscoveredTableClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

 




@Mod(value = Arcaneresearch.MODID, dist = Dist.CLIENT)
public final class ClientModEntrypoint {
    public ClientModEntrypoint(IEventBus modEventBus) {
        Arcaneresearch.ClientModEvents.registerRegistries(modEventBus);
        modEventBus.addListener(ClientFluidModels::register);
        ItemModelPropertyTypes.register(modEventBus);
        ItemTintSourceTypes.register(modEventBus);
        WandClientSetup.register(modEventBus);
        DiscoveredTableClient.registerRegistries(modEventBus);
    }
}
