package arcaneresearch.client.renderers.item;

import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Jar: liquid quads are separated from the glass")
class JarItemQuadsTest {
    private static BakedQuad quad(int tintIndex) {
        
        
        BakedQuad.MaterialInfo material = new BakedQuad.MaterialInfo(
                null, null, null, null, null, tintIndex, null, 0);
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
}
