package arcaneresearch.proxies;

import arcaneresearch.Arcaneresearch;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Compatibility facade for the client block entity renderer registration.
 *
 * @deprecated registrations are declared in {@link Arcaneresearch.ClientModEvents}; this proxy only
 *             forwards to {@link Arcaneresearch.ClientModEvents#registerRegistries(net.neoforged.bus.api.IEventBus)}.
 */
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
