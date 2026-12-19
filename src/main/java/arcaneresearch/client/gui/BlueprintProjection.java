package arcaneresearch.client.gui;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BlueprintProjection {
    public static final float ROT_X = 25.0f;
    public static final float ROT_Y = -45.0f;
    public static final float BOOKMARK_SCALE = 4.0f;

    private BlueprintProjection() {
    }

    // The book page uses the original 1.20.1 formula with no lower bound.
    public static float pageScale(int xSize, int ySize, int zSize) {
        return 38.0f - Math.max(ySize, Math.max(xSize, zSize)) * 2.0f;
    }

    // JEI's multiblock page used a slightly smaller formula with a floor.
    public static float jeiScale(int xSize, int ySize, int zSize) {
        return Math.max(6.0f, 26.0f - Math.max(ySize, Math.max(xSize, zSize)) * 2.0f);
    }

    public static Matrix4f page(int xSize, int ySize, int zSize) {
        float scale = pageScale(xSize, ySize, zSize);
        return transform(scale, -scale, scale, xSize, ySize, zSize);
    }

    public static Matrix4f jei(int xSize, int ySize, int zSize) {
        float scale = jeiScale(xSize, ySize, zSize);
        return transform(scale, -scale, scale, xSize, ySize, zSize);
    }

    public static Matrix4f bookmark(int xSize, int ySize, int zSize) {
        return transform(BOOKMARK_SCALE, -BOOKMARK_SCALE, 1.0f, xSize, ySize, zSize);
    }

    public static float[] bounds(Matrix4f transform, int xSize, int ySize, int zSize) {
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        Vector3f corner = new Vector3f();
        for (int x = 0; x <= xSize; x++) {
            for (int y = 0; y <= ySize; y++) {
                for (int z = 0; z <= zSize; z++) {
                    corner.set(x, y, z);
                    transform.transformPosition(corner);
                    minX = Math.min(minX, corner.x);
                    minY = Math.min(minY, corner.y);
                    maxX = Math.max(maxX, corner.x);
                    maxY = Math.max(maxY, corner.y);
                }
            }
        }
        return new float[]{minX, minY, maxX, maxY};
    }

    private static Matrix4f transform(float sx, float sy, float sz,
                                     int xSize, int ySize, int zSize) {
        return new Matrix4f()
                .scale(sx, sy, sz)
                .rotateX((float) Math.toRadians(ROT_X))
                .rotateY((float) Math.toRadians(ROT_Y))
                .translate(-xSize / 2.0f, -ySize / 2.0f, -zSize / 2.0f);
    }
}
