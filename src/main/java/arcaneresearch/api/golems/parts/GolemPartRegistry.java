package arcaneresearch.api.golems.parts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ObjIntConsumer;

/**
 * Shared registry for golem parts.
 *
 * <p>Ids are plain ints assigned in registration order. The golem data format stores each id in
 * one byte of a long, so registration past {@link #MAX_SERIALIZABLE_ID} is rejected instead of
 * silently corrupting saves. Registration is amortized O(1) and lookups are bounds-checked.</p>
 */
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

    /**
     * @return the part with this id, or the first registered part for unknown ids, or null when
     * nothing is registered yet
     */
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
