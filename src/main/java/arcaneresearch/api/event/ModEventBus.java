package arcaneresearch.api.event;

import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.IEventBus;







public final class ModEventBus<T extends Event> {
    private final IEventBus bus = BusBuilder.builder().build();

    private ModEventBus() {}

    public static <T extends Event> ModEventBus<T> create(Class<T> type) {
        return new ModEventBus<>();
    }


    public void register(Object target) {
        bus.register(target);
    }


    public void addListener(java.util.function.Consumer<T> consumer) {
        bus.addListener(consumer);
    }





    public boolean post(T event) {
        bus.post(event);
        return event instanceof ICancellableEvent cancellable && cancellable.isCanceled();
    }
}
