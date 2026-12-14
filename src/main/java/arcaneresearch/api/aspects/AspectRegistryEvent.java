package arcaneresearch.api.aspects;

import net.minecraftforge.eventbus.api.Event;

public class AspectRegistryEvent extends Event {
    // TODO: make this final with a getter; it is a mutable public field.
    public AspectEventProxy register;

    public AspectRegistryEvent() {
        this.register = new AspectEventProxy();
    }
}
