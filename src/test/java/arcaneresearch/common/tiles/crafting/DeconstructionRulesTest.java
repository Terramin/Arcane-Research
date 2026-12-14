package arcaneresearch.common.tiles.crafting;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("Стол разборки: правила")
class DeconstructionRulesTest {

    @Test
    @DisplayName("составные аспекты разворачиваются до первооснов")
    void reduceToPrimals() {
        AspectList primals = AspectHelper.reduceToPrimals(new AspectList().add(Aspect.METAL, 2));
        assertEquals(2, primals.getAmount(Aspect.EARTH));
        assertEquals(2, primals.getAmount(Aspect.ORDER));
    }

    @Test
    @DisplayName("null-предмет стол не принимает")
    void nullStackHasNoAspects() {
        assertFalse(DeconstructionRules.hasAspects(null));
    }

    @Test
    @DisplayName("при полном весе аспект выпадает всегда")
    void rollAspectAlwaysDropsAtFullWeight() {
        AspectList primals = new AspectList().add(Aspect.AIR, DeconstructionRules.DROP_ROLL);
        assertNotNull(DeconstructionRules.rollAspect(RandomSource.create(42L), primals));
    }

    @Test
    @DisplayName("без аспектов ничего не выпадает")
    void rollAspectWithoutPrimals() {
        assertNull(DeconstructionRules.rollAspect(RandomSource.create(42L), new AspectList()));
        assertNull(DeconstructionRules.rollAspect(RandomSource.create(42L), null));
    }
}
