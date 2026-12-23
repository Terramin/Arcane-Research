package arcaneresearch.api.aspects;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * Mutable, insertion-ordered map of aspects to amounts.
 *
 * <p>This is the storage type used by every aspect container (items, block
 * entities, recipes, research notes). The backing map is private: callers go
 * through the methods below, and {@link #asMap()} exposes a read-only view.
 * Entries with an amount of zero may be present after {@link #reduce}; use
 * {@link #remove(Aspect)} to drop them.</p>
 *
 * <p>NBT handling lives in {@link AspectListCodec}; the methods here are kept
 * for source compatibility with the legacy API.</p>
 */
public class AspectList implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LinkedHashMap<Aspect, Integer> aspects = new LinkedHashMap<>();

    /**
     * Sorted views are rebuilt lazily after a mutation instead of being
     * sorted on every tooltip frame.
     */
    private transient Aspect[] sortedByName;
    private transient Aspect[] sortedByAmount;

    /**
     * Creates a list from the aspects registered for an item stack.
     * Unregistered items produce an empty list.
     *
     * @param stack item to resolve aspects for
     */
    public AspectList(ItemStack stack) {
        try {
            AspectList temp = AspectHelper.getObjectAspects(stack);
            if (temp != null) {
                add(temp);
            }
        } catch (Exception ignored) {
        }
    }

    /** Creates an empty list. */
    public AspectList() {
    }

    /**
     * Copies the list. Null keys and values are dropped, zero amounts are kept.
     *
     * @return an independent copy
     */
    public AspectList copy() {
        AspectList out = new AspectList();
        for (Map.Entry<Aspect, Integer> entry : aspects.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                out.aspects.put(entry.getKey(), entry.getValue());
            }
        }
        return out;
    }

    /** @return read-only view of the stored aspects */
    public Map<Aspect, Integer> asMap() {
        return Collections.unmodifiableMap(aspects);
    }

    /** @return true when no aspect is stored */
    public boolean isEmpty() {
        return aspects.isEmpty();
    }

    /** Removes every stored aspect. */
    public void clear() {
        aspects.clear();
        invalidateViews();
    }

    /**
     * Checks whether an aspect has an entry, even with a zero amount.
     *
     * @param aspect aspect to look up, may be null
     * @return true when the key is present
     */
    public boolean containsKey(Aspect aspect) {
        return aspects.containsKey(aspect);
    }

    /** @return number of stored entries */
    public int size() {
        return aspects.size();
    }

    /** @return sum of all stored amounts */
    public int visSize() {
        int total = 0;
        for (int amount : aspects.values()) {
            total += amount;
        }
        return total;
    }

    /** @return a fresh array of the stored aspects in insertion order */
    public Aspect[] getAspects() {
        // TODO: add a zero-allocation keySet()/entrySet() accessor and migrate
        // internal callers here; keep this method for API compatibility.
        return aspects.keySet().toArray(new Aspect[0]);
    }

    /** @return a fresh array sorted alphabetically by aspect tag */
    public Aspect[] getAspectsSortedByName() {
        Aspect[] cached = sortedByName;
        if (cached == null) {
            cached = aspects.keySet().stream()
                    .sorted(Comparator.comparing(Aspect::getTag))
                    .toArray(Aspect[]::new);
            sortedByName = cached;
        }
        return cached.clone();
    }

    /** @return a fresh array sorted by descending amount */
    public Aspect[] getAspectsSortedByAmount() {
        Aspect[] cached = sortedByAmount;
        if (cached == null) {
            cached = aspects.entrySet().stream()
                    .sorted(Map.Entry.<Aspect, Integer>comparingByValue().reversed())
                    .map(Map.Entry::getKey)
                    .toArray(Aspect[]::new);
            sortedByAmount = cached;
        }
        return cached.clone();
    }

    /** Drops the cached sorted views after a mutation. */
    private void invalidateViews() {
        sortedByName = null;
        sortedByAmount = null;
    }

    /**
     * Returns the amount stored for an aspect.
     *
     * @param key aspect to look up, may be null
     * @return the amount, or 0 when absent
     */
    public int getAmount(Aspect key) {
        Integer amount = aspects.get(key);
        return amount == null ? 0 : amount;
    }

    /**
     * Subtracts an amount, leaving a zero entry behind when the list is
     * exhausted. Use {@link #remove(Aspect)} to drop the entry.
     *
     * @param key aspect to reduce
     * @param amount amount to subtract
     * @return true when enough was stored
     */
    public boolean reduce(Aspect key, int amount) {
        if (getAmount(key) >= amount) {
            aspects.put(key, getAmount(key) - amount);
            invalidateViews();
            return true;
        }
        return false;
    }

    /**
     * Subtracts an amount and drops the entry when nothing remains.
     *
     * @param key aspect to remove
     * @param amount amount to subtract
     * @return this list, for chaining
     */
    public AspectList remove(Aspect key, int amount) {
        int remaining = getAmount(key) - amount;
        if (remaining <= 0) {
            aspects.remove(key);
        } else {
            aspects.put(key, remaining);
        }
        invalidateViews();
        return this;
    }

    /**
     * Removes an aspect entirely.
     *
     * @param key aspect to remove
     * @return this list, for chaining
     */
    public AspectList remove(Aspect key) {
        aspects.remove(key);
        invalidateViews();
        return this;
    }

    /**
     * Adds an amount to the stored one. Null aspects are ignored; zero and
     * negative amounts are stored as given.
     *
     * @param aspect aspect to add
     * @param amount amount to add
     * @return this list, for chaining
     */
    public AspectList add(Aspect aspect, int amount) {
        if (aspect == null) {
            return this;
        }
        Integer oldAmount = aspects.get(aspect);
        if (oldAmount != null) {
            amount += oldAmount;
        }
        aspects.put(aspect, amount);
        invalidateViews();
        return this;
    }

    /**
     * Keeps the larger of the stored and given amount.
     *
     * @param aspect aspect to merge
     * @param amount candidate amount
     * @return this list, for chaining
     */
    public AspectList merge(Aspect aspect, int amount) {
        if (aspect == null) {
            return this;
        }
        Integer oldAmount = aspects.get(aspect);
        if (oldAmount != null && amount < oldAmount) {
            amount = oldAmount;
        }
        aspects.put(aspect, amount);
        invalidateViews();
        return this;
    }

    /**
     * Adds every entry of another list to this one.
     *
     * @param in source list, not mutated
     * @return this list, for chaining
     */
    public AspectList add(AspectList in) {
        for (Aspect aspect : in.getAspects()) {
            add(aspect, in.getAmount(aspect));
        }
        return this;
    }

    /**
     * Subtracts every entry of another list.
     *
     * @param in source list, not mutated
     * @return this list, for chaining
     */
    public AspectList remove(AspectList in) {
        for (Aspect aspect : in.getAspects()) {
            remove(aspect, in.getAmount(aspect));
        }
        return this;
    }

    /**
     * Merges every entry of another list, keeping the maximum amount.
     *
     * @param in source list, not mutated
     * @return this list, for chaining
     */
    public AspectList merge(AspectList in) {
        for (Aspect aspect : in.getAspects()) {
            merge(aspect, in.getAmount(aspect));
        }
        return this;
    }

    /**
     * Checks whether this list holds at least the required amounts.
     *
     * @param required minimum amounts
     * @return true when every requirement is satisfied
     */
    public boolean contains(AspectList required) {
        for (Aspect aspect : required.getAspects()) {
            if (getAmount(aspect) < required.getAmount(aspect)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether an aspect is stored with a positive amount.
     *
     * @param aspect aspect to check
     * @return true when the stored amount is greater than zero
     */
    public boolean contains(Aspect aspect) {
        Integer amount = aspects.get(aspect);
        return amount != null && amount > 0;
    }

    /**
     * Replaces the contents with the aspects stored under the default
     * {@code "Aspects"} label.
     *
     * @param nbt source tag
     */
    public void readFromNBT(CompoundTag nbt) {
        readFromNBT(nbt, AspectListCodec.DEFAULT_LABEL);
    }

    /**
     * Replaces the contents with the aspects stored under a custom label.
     * Unknown aspects are skipped.
     *
     * @param nbt source tag
     * @param label list label
     */
    public void readFromNBT(CompoundTag nbt, String label) {
        AspectList loaded = AspectListCodec.read(nbt, label);
        aspects.clear();
        aspects.putAll(loaded.aspects);
    }

    /**
     * Writes the list under the default {@code "Aspects"} label.
     *
     * @param nbt target tag
     */
    public void writeToNBT(CompoundTag nbt) {
        AspectListCodec.write(this, nbt);
    }

    /**
     * Writes the list under a custom label.
     *
     * @param nbt target tag
     * @param label list label
     */
    public void writeToNBT(CompoundTag nbt, String label) {
        AspectListCodec.write(this, nbt, label);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof AspectList other && aspects.equals(other.aspects);
    }

    @Override
    public int hashCode() {
        return Objects.hash(aspects);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("AspectList[");
        boolean first = true;
        for (Aspect aspect : getAspects()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(aspect.getTag()).append('=').append(getAmount(aspect));
            first = false;
        }
        return sb.append(']').toString();
    }
}
