package arcaneresearch.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.client.renderer.rendertype.RenderType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Слои рендера: классификация RenderType")
class LayerClassTest {

    @Test
    @DisplayName("неизвестный непрозрачный тип считается SOLID")
    void unknownOpaqueTypeIsSolid() {
        assertEquals(LayerClass.SOLID, LayerClass.of(TestRenderTypes.opaque()));
    }

    @Test
    @DisplayName("неизвестный тип с блендингом считается ALPHA")
    void unknownBlendedTypeIsAlpha() {
        assertEquals(LayerClass.ALPHA, LayerClass.of(TestRenderTypes.blended()));
    }

    @Test
    @DisplayName("зарегистрированный класс важнее блендинга")
    void registeredClassWinsOverBlending() {
        RenderType opaque = TestRenderTypes.opaque();
        LayerClass.register(opaque, LayerClass.ADDITIVE);
        assertEquals(LayerClass.ADDITIVE, LayerClass.of(opaque));

        RenderType blended = TestRenderTypes.blended();
        LayerClass.register(blended, LayerClass.SOLID);
        assertEquals(LayerClass.SOLID, LayerClass.of(blended));

        RenderType xray = TestRenderTypes.blended();
        LayerClass.register(xray, LayerClass.XRAY);
        assertEquals(LayerClass.XRAY, LayerClass.of(xray));
    }

    @Test
    @DisplayName("регистрация null игнорируется")
    void nullRegistrationIsIgnored() {
        RenderType type = TestRenderTypes.opaque();
        LayerClass.register(type, null);
        LayerClass.register(null, LayerClass.XRAY);
        assertEquals(LayerClass.SOLID, LayerClass.of(type));
    }

    @Test
    @DisplayName("blended() истинно для всех классов, кроме SOLID")
    void blendedSemantics() {
        assertFalse(LayerClass.SOLID.blended());
        assertTrue(LayerClass.ADDITIVE.blended());
        assertTrue(LayerClass.ALPHA.blended());
        assertTrue(LayerClass.XRAY.blended());
    }
}
