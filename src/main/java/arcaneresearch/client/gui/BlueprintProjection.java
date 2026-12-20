package arcaneresearch.client.gui;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BlueprintProjection {
    public static final float ROT_X = 25.0f;
    public static final float ROT_Y = -45.0f;
    public static final float BOOKMARK_SCALE = 4.0f;
    /**
     * Half of the usable Thaumonomicon recipe page around the preview anchor.
     * The paper is 255x255, so 120 keeps a margin to the page border.
     */
    public static final float PAGE_HALF = 120.0f;
    /** Vertical room kept even for structures taller than the page. */
    private static final float MIN_PAGE_HALF = 8.0f;

    private BlueprintProjection() {
    }

    // The book page uses the original 1.20.1 formula with no lower bound (the
    // floor was removed in 1.20.1's Beta Build v23 so large structures shrink
    // instead of overflowing). Only when that formula still leaves the page -
    // 8..11 block structures overflow slightly, and past 19 blocks the scale
    // turns negative and mirrors the structure - is it reduced further so the
    // preview always fits the page.
    public static float pageScale(int xSize, int ySize, int zSize) {
        float scale = 38.0f - Math.max(ySize, Math.max(xSize, zSize)) * 2.0f;
        float[] unit = bounds(transform(1.0f, -1.0f, 1.0f, xSize, ySize, zSize),
                xSize, ySize, zSize);
        float unitX = Math.max(Math.abs(unit[0]), Math.abs(unit[2]));
        float unitY = Math.max(Math.abs(unit[1]), Math.abs(unit[3]));
        // The preview is anchored half the structure diagonal above the page
        // centre (the 1.20.1 translate), so that offset comes off the vertical room.
        float diagonal = (float) Math.sqrt(xSize * xSize + ySize * ySize + zSize * zSize) / 2.0f;
        float fitX = unitX > 1.0E-4f ? PAGE_HALF / unitX : Float.MAX_VALUE;
        float fitY = unitY > 1.0E-4f
                ? Math.max(MIN_PAGE_HALF, PAGE_HALF - diagonal) / unitY
                : Float.MAX_VALUE;
        float fit = Math.min(fitX, fitY);
        return scale > 0.0f ? Math.min(scale, fit) : fit;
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
