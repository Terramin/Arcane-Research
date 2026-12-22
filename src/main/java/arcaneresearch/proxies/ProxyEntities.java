package arcaneresearch.proxies;

import arcaneresearch.Arcaneresearch;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Compatibility facade for the client entity renderer registration.
 *
 * @deprecated registrations are declared in {@link Arcaneresearch.ClientModEvents}; this proxy only
 *             forwards to {@link Arcaneresearch.ClientModEvents#registerRegistries(net.neoforged.bus.api.IEventBus)}.
 */
@Deprecated
public class ProxyEntities {

    @Deprecated
    public void setupEntityRenderers() {
        if (!Arcaneresearch.ClientModEvents.ENTITY_RENDERERS.getEntries().isEmpty()) {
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
