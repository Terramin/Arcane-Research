package arcaneresearch.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.client.gui.BlueprintProjection;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Регрессия на изометрическое превью чертежа в Таумономиконе: масштаб из
 * 1.20.1 сохраняется дословно, пока структура помещается на страницу, и
 * ужимается только при выходе за её границы.
 */
@DisplayName("Таумономикон: изометрия чертежа и вписывание в страницу")
class BlueprintProjectionTest {

    @Test
    @DisplayName("масштаб 1.20.1 сохраняется, пока превью помещается на страницу")
    void keepsOriginalScaleWhenItFits() {
        assertEquals(36.0F, BlueprintProjection.pageScale(1, 1, 1), 1.0E-4F);
        assertEquals(38.0F - 5.0F * 2.0F, BlueprintProjection.pageScale(5, 3, 4), 1.0E-4F);
        assertEquals(38.0F - 5.0F * 2.0F, BlueprintProjection.pageScale(5, 3, 5), 1.0E-4F);
        assertEquals(38.0F - 4.0F * 2.0F, BlueprintProjection.pageScale(3, 4, 3), 1.0E-4F);
        assertEquals(38.0F - 3.0F * 2.0F, BlueprintProjection.pageScale(1, 3, 1), 1.0E-4F);
    }

    @Test
    @DisplayName("матрица совпадает с последовательностью позы 1.20.1")
    void projectionEqualsLiteral1201Sequence() {
        int xSize = 5;
        int ySize = 3;
        int zSize = 4;
        float scale = 38.0F - Math.max(ySize, Math.max(xSize, zSize)) * 2.0F;
        Matrix4f expected = new Matrix4f()
                .scale(scale, -scale, scale)
                .rotateX((float) Math.toRadians(25.0F))
                .rotateY((float) Math.toRadians(-45.0F))
                .translate(-xSize / 2.0F, -ySize / 2.0F, -zSize / 2.0F);
        Matrix4f actual = BlueprintProjection.page(xSize, ySize, zSize);
        Vector3f e = new Vector3f();
        Vector3f a = new Vector3f();
        for (int x = 0; x <= xSize; x++) {
            for (int y = 0; y <= ySize; y++) {
                for (int z = 0; z <= zSize; z++) {
                    expected.transformPosition(new Vector3f(x, y, z), e);
                    actual.transformPosition(new Vector3f(x, y, z), a);
                    assertEquals(e.x, a.x, 1.0E-4F);
                    assertEquals(e.y, a.y, 1.0E-4F);
                    assertEquals(e.z, a.z, 1.0E-4F);
                }
            }
        }
    }

    @Test
    @DisplayName("крупные структуры ужимаются до границ страницы")
    void shrinksLargeStructuresToFitThePage() {
        float previous = Float.MAX_VALUE;
        for (int size : new int[]{10, 20, 50}) {
            float largeScale = BlueprintProjection.pageScale(size, size, size);
            assertTrue(largeScale > 0.0F,
                    "структура " + size + " блоков должна сохранить положительный масштаб");
            assertTrue(largeScale < previous,
                    "более крупная структура не должна получать больший масштаб (" + size + ")");
            previous = largeScale;
            if (size == 10) {
                assertTrue(largeScale < 18.0F,
                        "структура 10 блоков должна ужаться сильнее формулы 1.20.1");
            }
            float[] largeBounds = BlueprintProjection.bounds(
                    BlueprintProjection.page(size, size, size), size, size, size);
            float diagonal = (float) Math.sqrt(3.0 * size * size) / 2.0F;
            assertTrue(largeBounds[2] <= BlueprintProjection.PAGE_HALF + 0.01F,
                    "превью " + size + " выходит за страницу по горизонтали");
            assertTrue(largeBounds[3] <= BlueprintProjection.PAGE_HALF - diagonal + 0.01F,
                    "превью " + size + " выходит за страницу Таумономикона по вертикали");
        }
    }
}
