package arcaneresearch.common.crops;

import arcaneresearch.api.aspects.Aspect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Культура: KIND и стадии")
class CropKindRulesTest {

    @Test
    @DisplayName("шесть первоаспектов дают свои KIND")
    void primalKinds() {
        assertEquals(CropKind.AER, CropKind.of(Aspect.AIR));
        assertEquals(CropKind.IGNIS, CropKind.of(Aspect.FIRE));
        assertEquals(CropKind.AQUA, CropKind.of(Aspect.WATER));
        assertEquals(CropKind.TERRA, CropKind.of(Aspect.EARTH));
        assertEquals(CropKind.ORDO, CropKind.of(Aspect.ORDER));
        assertEquals(CropKind.PERDITIO, CropKind.of(Aspect.ENTROPY));
        assertEquals(CropKind.GENERIC, CropKind.of(null));
    }

    @Test
    @DisplayName("составной аспект наследует первый первоаспект")
    void compoundKinds() {
        assertEquals(CropKind.AER, CropKind.of(Aspect.LIGHT));
        assertEquals(CropKind.PERDITIO, CropKind.of(Aspect.FLUX));
        assertEquals(CropKind.TERRA, CropKind.of(Aspect.LIFE));
        assertEquals(Aspect.EARTH, CropKind.primalOf(Aspect.PLANT));
        assertEquals(Aspect.AIR, CropKind.primalOf(Aspect.LIGHT));
        assertEquals(null, CropKind.primalOf(null));
    }

    @Test
    @DisplayName("у каждого KIND есть имя и индекс модели")
    void namesAndModelIndexes() {
        for (CropKind kind : CropKind.values()) {
            assertNotNull(kind.getSerializedName());
            assertEquals(kind.ordinal() + 1, kind.modelIndex());
            assertEquals(kind, CropKind.valueOf(kind.name()));
        }
    }

    @Test
    @DisplayName("каждый зарегистрированный аспект классифицируется")
    void everyAspectHasAKind() {
        assertTrue(Aspect.aspects.size() > 30);
        for (Aspect aspect : Aspect.aspects.values()) {
            assertNotNull(CropKind.of(aspect), aspect.getTag());
            assertNotNull(CropKind.primalOf(aspect), aspect.getTag());
        }
    }
}
