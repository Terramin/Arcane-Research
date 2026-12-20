package arcaneresearch.client.gui;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Изометрическая проекция структуры мультиблока в Таумономиконе.
 * Формула страницы из 1.20.1 сохраняется дословно; превью ужимается
 * дополнительно только тогда, когда эта формула выводит его за страницу.
 */
public final class BlueprintProjection {
    public static final float ROT_X = 25.0f;
    public static final float ROT_Y = -45.0f;
    /**
     * Половина полезной площади страницы рецепта вокруг якоря превью.
     * Бумага 255x255, поэтому 120 оставляет отступ до края страницы.
     */
    public static final float PAGE_HALF = 120.0f;
    /** Место по вертикали, которое остаётся даже структурам выше страницы. */
    private static final float MIN_PAGE_HALF = 8.0f;

    private BlueprintProjection() {
    }

    // Формула страницы из 1.20.1 без нижнего ограничения (в Beta Build v23
    // убрали floor, чтобы крупные структуры ужимались, а не вылезали).
    // Только если и она выводит превью за страницу - структуры 8..11 блоков
    // немного вылезают, а после 19 блоков масштаб становится отрицательным и
    // зеркалит структуру - масштаб уменьшается дальше, чтобы превью поместилось.
    public static float pageScale(int xSize, int ySize, int zSize) {
        float scale = 38.0f - Math.max(ySize, Math.max(xSize, zSize)) * 2.0f;
        float[] unit = bounds(transform(1.0f, -1.0f, 1.0f, xSize, ySize, zSize),
                xSize, ySize, zSize);
        float unitX = Math.max(Math.abs(unit[0]), Math.abs(unit[2]));
        float unitY = Math.max(Math.abs(unit[1]), Math.abs(unit[3]));
        // Превью стоит на половину диагонали структуры выше центра страницы
        // (перенос из 1.20.1), поэтому этот отступ вычитается из места по вертикали.
        float diagonal = (float) Math.sqrt(xSize * xSize + ySize * ySize + zSize * zSize) / 2.0f;
        float fitX = unitX > 1.0E-4f ? PAGE_HALF / unitX : Float.MAX_VALUE;
        float fitY = unitY > 1.0E-4f
                ? Math.max(MIN_PAGE_HALF, PAGE_HALF - diagonal) / unitY
                : Float.MAX_VALUE;
        float fit = Math.min(fitX, fitY);
        return scale > 0.0f ? Math.min(scale, fit) : fit;
    }

    public static Matrix4f page(int xSize, int ySize, int zSize) {
        float scale = pageScale(xSize, ySize, zSize);
        return transform(scale, -scale, scale, xSize, ySize, zSize);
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
