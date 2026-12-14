package arcaneresearch.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

/**
 * Shared geometry for the starfield glass block and item renderers. The
 * original shader drew inward facing quads; the mode travels as vertex red.
 */
@OnlyIn(Dist.CLIENT)
public final class StarfieldGeometry {
    public static final float INSET = 0.005f;

    private StarfieldGeometry() {
    }

    public static void emitFace(VertexConsumer consumer, Matrix4f matrix, Direction direction, float mode) {
        float low = INSET;
        float high = 1.0f - INSET;
        switch (direction) {
            case DOWN -> quad(consumer, matrix, mode,
                    0, low, 0,
                    1, low, 0,
                    1, low, 1,
                    0, low, 1);
            case UP -> quad(consumer, matrix, mode,
                    0, high, 0,
                    1, high, 0,
                    1, high, 1,
                    0, high, 1);
            case NORTH -> quad(consumer, matrix, mode,
                    0, 0, low,
                    1, 0, low,
                    1, 1, low,
                    0, 1, low);
            case SOUTH -> quad(consumer, matrix, mode,
                    0, 0, high,
                    1, 0, high,
                    1, 1, high,
                    0, 1, high);
            case WEST -> quad(consumer, matrix, mode,
                    low, 0, 0,
                    low, 0, 1,
                    low, 1, 1,
                    low, 1, 0);
            case EAST -> quad(consumer, matrix, mode,
                    high, 0, 0,
                    high, 0, 1,
                    high, 1, 1,
                    high, 1, 0);
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix, float mode,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3) {
        consumer.vertex(matrix, x0, y0, z0).color(mode, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(matrix, x1, y1, z1).color(mode, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(matrix, x2, y2, z2).color(mode, 0.0f, 0.0f, 1.0f).endVertex();
        consumer.vertex(matrix, x3, y3, z3).color(mode, 0.0f, 0.0f, 1.0f).endVertex();
    }
}
