package arcaneresearch.client.gui;

import org.joml.Matrix4f;

public final class BlueprintProjection {
    public static final float ROT_X = 25.0f;
    public static final float ROT_Y = -45.0f;
    public static final float BOOKMARK_SCALE = 4.0f;

    private BlueprintProjection() {
    }

    public static float pageScale(int xSize, int ySize, int zSize) {
        return 38.0f - Math.max(ySize, Math.max(xSize, zSize)) * 2.0f;
    }

    public static Matrix4f page(int xSize, int ySize, int zSize, float unit) {
        float scale = pageScale(xSize, ySize, zSize) * unit;
        return transform(scale, scale, scale, xSize, ySize, zSize);
    }

    public static Matrix4f bookmark(int xSize, int ySize, int zSize, float unit) {
        return transform(BOOKMARK_SCALE * unit, BOOKMARK_SCALE * unit, unit,
                xSize, ySize, zSize);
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
