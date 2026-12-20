package arcaneresearch.client.fx;

import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public interface LegacyVertexConsumer {
    LegacyVertex vertex(float x, float y, float z);

    default LegacyVertex vertex(double x, double y, double z) {
        return this.vertex((float) x, (float) y, (float) z);
    }

    default LegacyVertex vertex(Matrix4f matrix, float x, float y, float z) {
        Vector3f pos = matrix.transformPosition(new Vector3f(x, y, z));
        return this.vertex(pos.x(), pos.y(), pos.z());
    }

    default LegacyVertex vertex(Matrix4f matrix, double x, double y, double z) {
        return this.vertex(matrix, (float) x, (float) y, (float) z);
    }

    default void setTexture(Identifier texture) {
    }

    default void setBlend(boolean additive) {
    }

    default void setDepthTest(boolean depthTest) {
    }

    default void setDepthWrite(boolean depthWrite) {
    }

    default void setTriangles(boolean triangles) {
    }

    interface LegacyVertex {
        LegacyVertex uv(float u, float v);

        LegacyVertex color(float r, float g, float b, float a);

        LegacyVertex color(int r, int g, int b, int a);

        LegacyVertex uv2(int packedLight);

        default LegacyVertex normal(float x, float y, float z) {
            return this;
        }

        default LegacyVertex overlayCoords(int packedOverlay) {
            return this;
        }

        void endVertex();
    }
}
