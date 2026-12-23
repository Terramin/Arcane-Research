package arcaneresearch.api.aspects;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;













public class AspectList implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LinkedHashMap<Aspect, Integer> aspects = new LinkedHashMap<>();

    /**
     * Sorted views are rebuilt lazily after a mutation instead of being
     * sorted on every tooltip frame.
     */
    private transient Aspect[] sortedByName;
    private transient Aspect[] sortedByAmount;







    public AspectList(ItemStack stack) {
        try {
            AspectList temp = AspectHelper.getObjectAspects(stack);
            if (temp != null) {
                add(temp);
            }
        } catch (Exception ignored) {
        }
    }

     
    public AspectList() {
    }






    public AspectList copy() {
        AspectList out = new AspectList();
        for (Map.Entry<Aspect, Integer> entry : aspects.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                out.aspects.put(entry.getKey(), entry.getValue());
            }
        }
        return out;
    }

     
    public Map<Aspect, Integer> asMap() {
        return Collections.unmodifiableMap(aspects);
    }

     
    public boolean isEmpty() {
        return aspects.isEmpty();
    }

     
    public void clear() {
        aspects.clear();
        invalidateViews();
    }







    public boolean containsKey(Aspect aspect) {
        return aspects.containsKey(aspect);
    }

     
    public int size() {
        return aspects.size();
    }

     
    public int visSize() {
        int total = 0;
        for (int amount : aspects.values()) {
            total += amount;
        }
        return total;
    }

     
    public Aspect[] getAspects() {


        return aspects.keySet().toArray(new Aspect[0]);
    }

     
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







    public int getAmount(Aspect key) {
        Integer amount = aspects.get(key);
        return amount == null ? 0 : amount;
    }









    public boolean reduce(Aspect key, int amount) {
        if (getAmount(key) >= amount) {
            aspects.put(key, getAmount(key) - amount);
            invalidateViews();
            return true;
        }
        return false;
    }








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







    public AspectList remove(Aspect key) {
        aspects.remove(key);
        invalidateViews();
        return this;
    }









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







    public AspectList add(AspectList in) {
        for (Aspect aspect : in.getAspects()) {
            add(aspect, in.getAmount(aspect));
        }
        return this;
    }







    public AspectList remove(AspectList in) {
        for (Aspect aspect : in.getAspects()) {
            remove(aspect, in.getAmount(aspect));
        }
        return this;
    }







    public AspectList merge(AspectList in) {
        for (Aspect aspect : in.getAspects()) {
            merge(aspect, in.getAmount(aspect));
        }
        return this;
    }







    public boolean contains(AspectList required) {
        for (Aspect aspect : required.getAspects()) {
            if (getAmount(aspect) < required.getAmount(aspect)) {
                return false;
            }
        }
        return true;
    }







    public boolean contains(Aspect aspect) {
        Integer amount = aspects.get(aspect);
        return amount != null && amount > 0;
    }







    public void readFromNBT(CompoundTag nbt) {
        readFromNBT(nbt, AspectListCodec.DEFAULT_LABEL);
    }








    public void readFromNBT(CompoundTag nbt, String label) {
        AspectList loaded = AspectListCodec.read(nbt, label);
        aspects.clear();
        aspects.putAll(loaded.aspects);
        invalidateViews();
    }






    public void writeToNBT(CompoundTag nbt) {
        AspectListCodec.write(this, nbt);
    }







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
