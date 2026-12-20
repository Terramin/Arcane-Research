package arcaneresearch.client.gui;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Isometric projection of a multiblock structure on the Thaumonomicon page.
 *
 * <p>The 1.20.1 scale formula is kept verbatim while its preview fits the
 * page. The page rectangle below is measured from the actual artwork
 * ({@code textures/gui/paper.png}) instead of guessed, so oversized
 * structures are shrunk until all eight corners of the block volume are
 * inside the visible sheet.</p>
 */
public final class BlueprintProjection {
    public static final float ROT_X = 25.0f;
    public static final float ROT_Y = -45.0f;
    public static final float BOOKMARK_SCALE = 4.0f;

    /*
     * The recipe page blits paper.png (256x256) 1:1 as a 255x255 quad at
     * (pageX, pageY); the recipe anchor is its (128, 128) point. The sheet in
     * the texture is not the full quad: its opaque pixels are x 26..229 and
     * y 7..246 inclusive, i.e. the visible paper covers [26, 230) x [7, 247).
     * Relative to the anchor that is:
     */
    public static final float PAGE_LEFT = 26.0f - 128.0f;    // -102
    public static final float PAGE_RIGHT = 230.0f - 128.0f;  // +102
    public static final float PAGE_TOP = 7.0f - 128.0f;      // -121
    public static final float PAGE_BOTTOM = 247.0f - 128.0f; // +119
    public static final float PAGE_CENTER_X = (PAGE_LEFT + PAGE_RIGHT) / 2.0f;
    public static final float PAGE_CENTER_Y = (PAGE_TOP + PAGE_BOTTOM) / 2.0f;
    public static final float PAGE_WIDTH = PAGE_RIGHT - PAGE_LEFT;
    public static final float PAGE_HEIGHT = PAGE_BOTTOM - PAGE_TOP;

    private BlueprintProjection() {
    }

    /**
     * The visible paper sheet in GUI coordinates for a recipe page whose
     * preview anchor is {@code (anchorX, anchorY)}. Callers must still clip
     * this to the screen before using it as a scissor: 26.4's
     * {@code FrontendRenderPass.enableScissor} throws on a rectangle that is
     * not fully inside the render area.
     */
    public static ScreenRectangle pageRect(int anchorX, int anchorY) {
        return new ScreenRectangle(
                Math.round(anchorX + PAGE_LEFT),
                Math.round(anchorY + PAGE_TOP),
                Math.round(PAGE_WIDTH),
                Math.round(PAGE_HEIGHT));
    }

    /**
     * Scale for the book page. The 1.20.1 formula ({@code 38 - max * 2}) is
     * used as-is while its projected block volume fits the visible sheet; if
     * it does not (large structures, and past 19 blocks the formula turns
     * negative and mirrors the structure) the scale is reduced to the largest
     * one that keeps all eight corners of the volume on the page. The preview
     * is centred on the sheet, so the full page size is available on each axis.
     */
    public static float pageScale(int xSize, int ySize, int zSize) {
        float scale = 38.0f - Math.max(ySize, Math.max(xSize, zSize)) * 2.0f;
        float[] unit = bounds(transform(1.0f, -1.0f, 1.0f, xSize, ySize, zSize),
                xSize, ySize, zSize);
        float fitX = unit[2] - unit[0] > 1.0E-4f ? PAGE_WIDTH / (unit[2] - unit[0]) : Float.MAX_VALUE;
        float fitY = unit[3] - unit[1] > 1.0E-4f ? PAGE_HEIGHT / (unit[3] - unit[1]) : Float.MAX_VALUE;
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
