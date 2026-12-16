package arcaneresearch.api.golems.parts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ObjIntConsumer;








public final class GolemPartRegistry<T> {

    public static final int MAX_SERIALIZABLE_ID = 0xFF;

    private final List<T> entries = new ArrayList<>();
    private final ObjIntConsumer<T> setId;

    public GolemPartRegistry(ObjIntConsumer<T> setId) {
        this.setId = setId;
    }

    public T register(T entry) {
        int id = entries.size();
        if (id > MAX_SERIALIZABLE_ID) {
            throw new IllegalStateException("Too many golem parts registered (max "
                    + (MAX_SERIALIZABLE_ID + 1) + "): " + entry.getClass().getName());
        }
        setId.accept(entry, id);
        entries.add(entry);
        return entry;
    }





    public T get(int id) {
        if (id >= 0 && id < entries.size()) {
            return entries.get(id);
        }
        return entries.isEmpty() ? null : entries.get(0);
    }

    public T[] toArray(T[] empty) {
        return entries.toArray(empty);
    }
}
