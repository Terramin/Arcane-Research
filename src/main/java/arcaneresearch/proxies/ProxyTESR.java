package arcaneresearch.proxies;

import arcaneresearch.Arcaneresearch;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

@Deprecated
public class ProxyTESR {

    @Deprecated
    public void setupTESR() {
        if (!Arcaneresearch.ClientModEvents.BLOCK_ENTITY_RENDERERS.getEntries().isEmpty()) {
            return;
        }
        IEventBus bus = ModList.get().getModContainerById(Arcaneresearch.MODID)
                .map(container -> container.getEventBus())
                .orElse(null);
        if (bus != null) {
            Arcaneresearch.ClientModEvents.registerRegistries(bus);
        }
    }
}
