package arcaneresearch.api.aspects;

import net.neoforged.bus.api.Event;
import arcaneresearch.api.event.ModEventBus;

public class AspectRegistryEvent extends Event {
    public static final ModEventBus<AspectRegistryEvent> BUS = ModEventBus.create(AspectRegistryEvent.class);


    public AspectEventProxy register;

    public AspectRegistryEvent() {
        this.register = new AspectEventProxy();
    }
}
