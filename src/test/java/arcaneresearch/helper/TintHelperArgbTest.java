package arcaneresearch.helper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Тинты: непрозрачный ARGB")
class TintHelperArgbTest {

    @Test
    @DisplayName("opaque добавляет альфу, не теряя цвет")
    void opaqueAddsAlpha() {
        assertEquals(0xFF123456, TintHelper.opaque(0x123456));
        assertEquals(0xFF123456, TintHelper.opaque(0x80123456));
        assertEquals(0xFF000000, TintHelper.opaque(0));
        assertEquals(-1, TintHelper.opaque(-1));
    }
}
