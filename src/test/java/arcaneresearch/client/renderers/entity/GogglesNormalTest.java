package arcaneresearch.client.renderers.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Очки: нормаль из кэша меша не мутируется при трансформации")
class GogglesNormalTest {

    private static final float EPS = 1.0E-5F;

    @Test
    @DisplayName("повторная трансформация не меняет исходную нормаль")
    void cachedNormalIsNotMutated() {
        Vector3f cached = new Vector3f(0.0F, 1.0F, 0.0F);
        Matrix3f rotation = new Matrix3f().rotateX((float) (Math.PI / 3.0));

        Vector3f first = GogglesCurioLayer.transformedNormal(cached, rotation);
        Vector3f second = GogglesCurioLayer.transformedNormal(cached, rotation);

        assertEquals(0.0F, cached.x, EPS, "cached normal x drifted");
        assertEquals(1.0F, cached.y, EPS, "cached normal y drifted");
        assertEquals(0.0F, cached.z, EPS, "cached normal z drifted");

        assertEquals(first.x, second.x, EPS);
        assertEquals(first.y, second.y, EPS);
        assertEquals(first.z, second.z, EPS);
        assertEquals(1.0F, first.length(), EPS);
    }

    @Test
    @DisplayName("нормаль трансформируется матрицей позы и нормализуется")
    void normalFollowsThePoseMatrix() {
        Vector3f cached = new Vector3f(0.0F, 1.0F, 0.0F);
        Matrix3f mirroredY = new Matrix3f().scale(0.85F, -0.85F, 0.85F);

        Vector3f normal = GogglesCurioLayer.transformedNormal(cached, mirroredY);

        assertEquals(0.0F, normal.x, EPS);
        assertEquals(-1.0F, normal.y, EPS);
        assertEquals(0.0F, normal.z, EPS);
        assertEquals(1.0F, normal.length(), EPS);
    }
}
