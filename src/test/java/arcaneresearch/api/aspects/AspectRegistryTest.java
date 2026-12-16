package arcaneresearch.api.aspects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AspectRegistry: единый реестр аспектов")
class AspectRegistryTest {

    @Test
    void lookupByTag() {
        assertSame(Aspect.AIR, Aspect.getAspect("aer"));
        assertSame(Aspect.LIGHT, AspectRegistry.byTag("lux"));
        assertNull(Aspect.getAspect("not_an_aspect"));
        assertNull(Aspect.getAspect(null));
    }

    @Test
    void primalsAndCompoundsAreClassified() {
        assertTrue(Aspect.getPrimalAspects().contains(Aspect.AIR));
        assertFalse(Aspect.getPrimalAspects().contains(Aspect.LIGHT));
        assertTrue(Aspect.getCompoundAspects().contains(Aspect.LIGHT));
        assertFalse(Aspect.getCompoundAspects().contains(Aspect.AIR));
    }

    @Test
    void combinationsAreOrderIndependent() {
        assertSame(Aspect.LIGHT, AspectRegistry.combination(Aspect.AIR, Aspect.FIRE));
        assertSame(Aspect.LIGHT, AspectRegistry.combination(Aspect.FIRE, Aspect.AIR));
        assertNull(AspectRegistry.combination(Aspect.AIR, null));
        assertNull(AspectRegistry.combination(null, Aspect.AIR));
        assertNull(AspectRegistry.combination(Aspect.AIR, Aspect.AIR));
    }

    @Test
    void viewIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> AspectRegistry.view().put("x", Aspect.AIR));
        assertThrows(UnsupportedOperationException.class,
                () -> Aspect.getPrimalAspects().add(Aspect.AIR));
    }

    @Test
    void duplicateRegistrationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Aspect("aer", 0xffffff, new Aspect[0]));
        assertSame(Aspect.AIR, Aspect.getAspect("aer"));
    }

    @Test
    void componentArrayIsDefensive() {
        Aspect[] first = Aspect.LIGHT.getComponents();
        assertNotNull(first);
        Aspect[] second = Aspect.LIGHT.getComponents();
        assertNotSame(first, second);
        first[0] = null;
        assertSame(Aspect.AIR, Aspect.LIGHT.getComponents()[0]);
    }

    @Test
    void aspectsCompareByTag() {
        assertEquals(Aspect.AIR, Aspect.getAspect("aer"));
        assertEquals(Aspect.AIR.hashCode(), Aspect.getAspect("aer").hashCode());
    }
}
