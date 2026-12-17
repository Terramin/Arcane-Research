package arcaneresearch.helper;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.crops.CropKind;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("Тинты: непрозрачный ARGB")
class TintHelperArgbTest {

    private static int alpha(int color) {
        return color >>> 24;
    }

    @Test
    @DisplayName("opaque добавляет альфу, не теряя цвет")
    void opaqueAddsAlpha() {
        assertEquals(0xFF123456, TintHelper.opaque(0x123456));
        assertEquals(0xFF123456, TintHelper.opaque(0x80123456));
        assertEquals(0xFF000000, TintHelper.opaque(0));
        assertEquals(-1, TintHelper.opaque(-1));
    }

    @Test
    @DisplayName("тинт аспекта всегда непрозрачный")
    void aspectTintIsOpaque() {
        for (Aspect aspect : new Aspect[]{Aspect.AIR, Aspect.FIRE, Aspect.WATER, Aspect.EARTH,
                Aspect.ORDER, Aspect.ENTROPY, Aspect.PLANT, Aspect.FLUX}) {
            int tint = TintHelper.aspectTint(aspect);
            assertEquals(0xFF, alpha(tint), aspect.getTag());
            assertEquals(0xFF000000 | aspect.getColor(), tint, aspect.getTag());
        }
        assertEquals(0xFF, alpha(TintHelper.aspectTint(null)));
    }

    @Test
    @DisplayName("тинт культуры берёт аспект из BE или из KIND")
    void cropTintUsesAspectOrKind() {
        assertEquals(0xFF000000 | Aspect.FIRE.getColor(),
                TintHelper.cropTint(Aspect.FIRE, CropKind.TERRA, 0));
        assertEquals(0xFF000000 | Aspect.EARTH.getColor(),
                TintHelper.cropTint(null, CropKind.TERRA, 0));
        assertEquals(0xFF000000 | Aspect.PLANT.getColor(),
                TintHelper.cropTint(null, CropKind.GENERIC, 0));
        assertEquals(-1, TintHelper.cropTint(Aspect.FIRE, CropKind.TERRA, 1));
    }

    @Test
    @DisplayName("листья не получают прозрачный тинт")
    void leavesTintIsOpaque() {
        assertEquals(-1, TintHelper.leavesTint(true, 0x123456, 0));
        assertEquals(0xFF123456, TintHelper.leavesTint(false, 0x123456, 0));
        assertEquals(0xFF, alpha(TintHelper.leavesTint(false, 0x123456, 0)));
        assertEquals(0xFF, alpha(TintHelper.leavesTint(true, 0x123456, 0)));
        assertEquals(0xFF, alpha(TintHelper.leavesTint(false, 0x123456, 1)));
    }

    @Test
    @DisplayName("каждый KIND отображается в аспект")
    void kindAspectCoversEveryKind() {
        for (CropKind kind : CropKind.values()) {
            assertNotNull(TintHelper.kindAspect(kind), kind.name());
        }
        assertEquals(Aspect.AIR, TintHelper.kindAspect(CropKind.AER));
        assertEquals(Aspect.FIRE, TintHelper.kindAspect(CropKind.IGNIS));
        assertEquals(Aspect.WATER, TintHelper.kindAspect(CropKind.AQUA));
        assertEquals(Aspect.EARTH, TintHelper.kindAspect(CropKind.TERRA));
        assertEquals(Aspect.ORDER, TintHelper.kindAspect(CropKind.ORDO));
        assertEquals(Aspect.ENTROPY, TintHelper.kindAspect(CropKind.PERDITIO));
        assertEquals(Aspect.PLANT, TintHelper.kindAspect(CropKind.GENERIC));
        assertEquals(Aspect.PLANT, TintHelper.kindAspect(null));
    }
}
