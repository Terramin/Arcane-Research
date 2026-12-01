package arcaneresearch.api.aspects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import arcaneresearch.common.lib.crafting.AspectTagRules;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AspectHelper.capAndCull is equivalent to cullTags(cap(...))")
class AspectHelperCapAndCullTest {

    @Test
    @DisplayName("capAndCull matches cap + cull ordering, caps, zero and negative preservation")
    void capAndCullEquivalent() {
        AspectList source = new AspectList();
        source.add(Aspect.AIR, 1000);      // >500 cap
        source.add(Aspect.FIRE, 3);
        source.add(Aspect.WATER, 0);       // zero preserved if no culling needed
        source.add(Aspect.ORDER, -4);      // negative preserved by cap; cull only removes if over cap
        source.add(Aspect.EARTH, 2);
        source.add(Aspect.LIFE, 900);
        source.add(Aspect.DEATH, 1);
        source.add(Aspect.MAGIC, 7);
        source.add(Aspect.CRAFT, 5);
        source.add(Aspect.MECHANISM, 6);
        source.add(Aspect.TRAP, 8);
        source.add(Aspect.SOUL, 4);        // 12 entries -> cull to 10

        AspectList legacy = AspectHelper.cullTags(AspectTagRules.cap(source, 500), 10);
        AspectList optimized = AspectHelper.capAndCull(source, 500, 10);

        assertEquals(legacy.getAspects().length, optimized.getAspects().length);
        assertEquals(java.util.List.of(legacy.getAspects()), java.util.List.of(optimized.getAspects()));
        for (Aspect a : legacy.getAspects()) {
            assertEquals(legacy.getAmount(a), optimized.getAmount(a));
        }
        assertFalse(optimized.aspects.containsKey(null));
    }

    @Test
    @DisplayName("null source yields empty; maxAspects=0 drops all")
    void nullAndZero() {
        assertEquals(0, AspectHelper.capAndCull(null, 500, 10).size());
        assertEquals(0, AspectHelper.capAndCull(new AspectList().add(Aspect.AIR, 1), 500, 0).size());
    }

    @Test
    @DisplayName("capAndCull returns independent copy")
    void independentCopy() {
        AspectList source = new AspectList().add(Aspect.AIR, 2);
        AspectList out = AspectHelper.capAndCull(source, 500, 10);
        out.add(Aspect.AIR, 100);
        assertEquals(2, source.getAmount(Aspect.AIR));
    }
}
