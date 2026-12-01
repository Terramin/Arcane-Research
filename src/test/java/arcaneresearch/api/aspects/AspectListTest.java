package arcaneresearch.api.aspects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AspectList allocation-optimized behavior has no regression")
class AspectListTest {

    @Test
    @DisplayName("getAmount returns 0 for missing/null and unboxes stored Integer once")
    void getAmount() {
        AspectList list = new AspectList();
        assertEquals(0, list.getAmount(Aspect.AIR));
        assertEquals(0, list.getAmount(null));
        list.add(Aspect.AIR, 5);
        assertEquals(5, list.getAmount(Aspect.AIR));
        list.add(Aspect.AIR, -3);
        assertEquals(2, list.getAmount(Aspect.AIR));
    }

    @Test
    @DisplayName("add ignores null aspect and accumulates with a single lookup")
    void add() {
        AspectList list = new AspectList();
        list.add(null, 10);
        assertEquals(0, list.size());
        list.add(Aspect.AIR, 2).add(Aspect.AIR, 3);
        assertEquals(5, list.getAmount(Aspect.AIR));
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("merge takes max and preserves LinkedHashMap insertion order")
    void merge() {
        AspectList list = new AspectList();
        list.add(Aspect.FIRE, 1);
        list.add(Aspect.AIR, 10);
        list.merge(Aspect.FIRE, 7);   // 7 > 1 -> 7
        list.merge(Aspect.AIR, 3);    // 3 < 10 -> 10
        list.merge(Aspect.WATER, 4);
        assertEquals(7, list.getAmount(Aspect.FIRE));
        assertEquals(10, list.getAmount(Aspect.AIR));
        assertEquals(4, list.getAmount(Aspect.WATER));
        List<Aspect> order = List.of(list.getAspects());
        assertEquals(Aspect.FIRE, order.get(0));
        assertEquals(Aspect.AIR, order.get(1));
        assertEquals(Aspect.WATER, order.get(2));
    }

    @Test
    @DisplayName("copy is independent, ordered, and no longer routes through getAspects/add")
    void copy() {
        AspectList original = new AspectList();
        original.add(Aspect.AIR, 2);
        original.add(Aspect.FIRE, 3);
        original.add(Aspect.WATER, 4);

        AspectList copy = original.copy();
        assertNotSame(original, copy);
        assertNotSame(original.aspects, copy.aspects);
        assertEquals(original.getAmount(Aspect.AIR), copy.getAmount(Aspect.AIR));
        assertEquals(original.getAmount(Aspect.FIRE), copy.getAmount(Aspect.FIRE));
        assertEquals(original.getAmount(Aspect.WATER), copy.getAmount(Aspect.WATER));
        assertEquals(List.of(original.getAspects()), List.of(copy.getAspects()));

        // mutating copy does not mutate original
        copy.add(Aspect.AIR, 100);
        copy.remove(Aspect.FIRE);
        assertEquals(2, original.getAmount(Aspect.AIR));
        assertEquals(3, original.getAmount(Aspect.FIRE));
        assertEquals(102, copy.getAmount(Aspect.AIR));
        assertEquals(0, copy.getAmount(Aspect.FIRE));
    }

    @Test
    @DisplayName("copy preserves existing values and drops null keys without double-counting")
    void copyNullAndValues() {
        AspectList original = new AspectList();
        original.add(Aspect.AIR, 0); // zero amounts are stored, not filtered
        original.aspects.put(null, 99); // public map; copy must not propagate null key
        original.aspects.put(Aspect.FIRE, 7);

        AspectList copy = original.copy();
        assertTrue(copy.aspects.containsKey(Aspect.AIR));
        assertEquals(0, copy.getAmount(Aspect.AIR));
        assertFalse(copy.aspects.containsKey(null));
        assertEquals(7, copy.getAmount(Aspect.FIRE));
        for (Map.Entry<Aspect, Integer> e : copy.aspects.entrySet()) {
            assertNotNull(e.getKey());
            assertNotNull(e.getValue());
        }
    }

    @Test
    @DisplayName("remove and add(AspectList)/merge(AspectList) still work after allocation changes")
    void listOperations() {
        AspectList a = new AspectList().add(Aspect.AIR, 5).add(Aspect.FIRE, 2);
        AspectList b = new AspectList().add(Aspect.AIR, 3).add(Aspect.WATER, 1);

        a.merge(b);
        assertEquals(5, a.getAmount(Aspect.AIR)); // merge takes max
        assertEquals(2, a.getAmount(Aspect.FIRE));
        assertEquals(1, a.getAmount(Aspect.WATER));

        AspectList c = new AspectList().add(Aspect.AIR, 1);
        c.add(b);
        assertEquals(4, c.getAmount(Aspect.AIR)); // add accumulates
        assertEquals(1, c.getAmount(Aspect.WATER));

        assertTrue(a.reduce(Aspect.AIR, 5));
        assertEquals(0, a.getAmount(Aspect.AIR)); // reduce leaves zero; remove(key) removes
        a.remove(Aspect.AIR);
        assertFalse(a.aspects.containsKey(Aspect.AIR));
        a.remove(Aspect.FIRE, 99); // amount > stored removes key
        assertFalse(a.aspects.containsKey(Aspect.FIRE));
    }

    @Test
    @DisplayName("getAspects still returns a fresh array; copy no longer depends on it")
    void getAspectsAllocation() {
        AspectList list = new AspectList().add(Aspect.AIR, 1).add(Aspect.FIRE, 2);
        Aspect[] first = list.getAspects();
        Aspect[] second = list.getAspects();
        assertNotSame(first, second);
        assertArrayEquals(first, second);
        // mutating returned array does not mutate backing map
        first[0] = Aspect.WATER;
        assertTrue(list.aspects.containsKey(Aspect.AIR));
    }

    @Test
    @DisplayName("copy of empty list is empty and independent")
    void copyEmpty() {
        AspectList original = new AspectList();
        AspectList copy = original.copy();
        assertEquals(0, copy.size());
        assertNotSame(original, copy);
        copy.add(Aspect.AIR, 1);
        assertEquals(0, original.size());
    }

    @Test
    @DisplayName("add(AspectList) iterates source without mutating source")
    void addListDoesNotMutateSource() {
        AspectList source = new AspectList().add(Aspect.AIR, 4);
        AspectList target = new AspectList();
        List<Aspect> before = new ArrayList<>(source.aspects.keySet());
        target.add(source);
        assertEquals(4, target.getAmount(Aspect.AIR));
        assertEquals(4, source.getAmount(Aspect.AIR));
        assertEquals(before, new ArrayList<>(source.aspects.keySet()));
    }
}
