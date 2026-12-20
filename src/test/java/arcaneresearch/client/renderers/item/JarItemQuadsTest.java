package arcaneresearch.client.renderers.item;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Jar: liquid quads are separated from the glass")
class JarItemQuadsTest {
    private static BakedQuad quad(int tintIndex) {
        return quad(tintIndex, null);
    }

    private static BakedQuad quad(int tintIndex, RenderType itemRenderType) {
        BakedQuad.MaterialInfo material = new BakedQuad.MaterialInfo(
                null, null, itemRenderType, null, null, tintIndex, null, 0, true);
        return new BakedQuad(new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f(),
                0L, 0L, 0L, 0L, Direction.SOUTH, material);
    }

    @Test
    void liquidHasTintIndexOne() {
        assertTrue(JarItemQuads.isLiquid(quad(1)));
        assertFalse(JarItemQuads.isLiquid(quad(-1)));
        assertFalse(JarItemQuads.isLiquid(quad(0)));
    }

    @Test
    void partitionSeparatesLiquidFromGlass() {
        BakedQuad liquid = quad(1);
        BakedQuad glassBody = quad(-1);
        BakedQuad glassLid = quad(-1);
        List<BakedQuad> liquidOut = new ArrayList<>();
        List<BakedQuad> glassOut = new ArrayList<>();

        JarItemQuads.partition(List.of(liquid, glassBody, glassLid), liquidOut, glassOut);

        assertEquals(List.of(liquid), liquidOut);
        assertEquals(List.of(glassBody, glassLid), glassOut);
    }

    @Test
    void liquidQuadsAreRetypedAndDrawnBeforeTheGlass() {
        BakedQuad glassSolid = quad(-1);
        BakedQuad liquidA = quad(JarItemQuads.LIQUID_TINT);
        BakedQuad glassTrans = quad(-1);
        BakedQuad liquidB = quad(JarItemQuads.LIQUID_TINT);
        ItemQuads input = new ItemQuads(
                List.of(glassSolid, liquidA, glassTrans, liquidB),
                List.of(glassSolid, liquidA),
                List.of(glassTrans, liquidB));

        ItemQuads out = JarItemQuads.withLiquidRenderType(input);

        assertEquals(4, out.all().size());
        assertSame(glassSolid, out.all().get(0));
        assertNotSame(liquidA, out.all().get(1), "the liquid quad must be retyped");
        assertSame(glassTrans, out.all().get(2));
        assertNotSame(liquidB, out.all().get(3), "the liquid quad must be retyped");

        assertEquals(List.of(glassSolid), out.solid(), "liquid must leave the solid pass");

        assertEquals(3, out.translucent().size());
        assertSame(out.all().get(1), out.translucent().get(0));
        assertSame(out.all().get(3), out.translucent().get(1));
        assertSame(glassTrans, out.translucent().get(2),
                "glass must stay behind the liquid");
        for (BakedQuad liquid : out.translucent().subList(0, 2)) {
            RenderType type = liquid.materialInfo().itemRenderType();
            assertNotNull(type, "liquid quads need a render type");
            assertTrue(type.hasBlending(), "the liquid pass must be translucent");
            assertEquals(JarItemQuads.LIQUID_TINT, liquid.materialInfo().tintIndex());
        }
    }

    @Test
    void quadsWithoutLiquidAreReturnedUnchanged() {
        ItemQuads glassOnly = new ItemQuads(
                List.of(quad(-1)), List.of(quad(-1)), List.of());

        assertSame(glassOnly, JarItemQuads.withLiquidRenderType(glassOnly));
        assertSame(ItemQuads.EMPTY, JarItemQuads.withLiquidRenderType(ItemQuads.EMPTY));
        assertNull(JarItemQuads.withLiquidRenderType(null));
    }
}
