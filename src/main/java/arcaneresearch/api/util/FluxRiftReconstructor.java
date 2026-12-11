package arcaneresearch.api.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Random;

/**
 * Rebuilds the Rift shape from its seed and size. This is the same algorithm
 * used by {@code EntityFluxRift}, kept separately so the Extradimensional
 * Monitor can display a rift without depending on the entity's render state.
 */
public class FluxRiftReconstructor {
    protected int seed;
    protected int size;
    protected Vec3[] points;
    protected float[] widths;
    protected AABB dimensions;

    protected FluxRiftReconstructor(int riftSeed, int riftSize, Vec3[] rPoints, float[] rWidths) {
        this.seed = riftSeed;
        this.size = riftSize;
        this.points = rPoints;
        this.widths = rWidths;
        this.dimensions = calculateDimensions(rPoints);
    }

    public FluxRiftReconstructor(int riftSeed, int riftSize) {
        this.seed = riftSeed;
        this.size = riftSize;
        Random rand = new Random(riftSeed);
        Vec3 right = new Vec3(rand.nextGaussian(), rand.nextGaussian(), rand.nextGaussian()).normalize();
        Vec3 left = right.scale(-1.0);
        Vec3 currentRight = Vec3.ZERO;
        Vec3 currentLeft = Vec3.ZERO;
        int steps = Mth.ceil(size / 3.0);
        ArrayList<Vec3> p = new ArrayList<>();
        ArrayList<Float> w = new ArrayList<>();
        float girth = size / 300.0f;
        float girthReduction = steps > 0 ? girth / steps : 0.0f;
        for (int j = 0; j < steps; j++) {
            girth -= girthReduction;
            right = right.xRot((float) (rand.nextGaussian() * 0.33))
                    .yRot((float) (rand.nextGaussian() * 0.33));
            currentRight = currentRight.add(right.scale(0.2));
            p.add(currentRight);
            w.add(girth);
            left = left.xRot((float) (rand.nextGaussian() * 0.33))
                    .yRot((float) (rand.nextGaussian() * 0.33));
            currentLeft = currentLeft.add(left.scale(0.2));
            p.add(0, currentLeft);
            w.add(0, girth);
        }
        currentRight = currentRight.add(right.scale(0.1));
        p.add(currentRight);
        w.add(0.0f);
        currentLeft = currentLeft.add(left.scale(0.1));
        p.add(0, currentLeft);
        w.add(0, girth);
        this.points = p.toArray(new Vec3[0]);
        this.widths = new float[w.size()];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = w.get(i);
        }
        this.dimensions = calculateDimensions(points);
    }

    private static AABB calculateDimensions(Vec3[] points) {
        double x1 = Double.MAX_VALUE;
        double y1 = Double.MAX_VALUE;
        double z1 = Double.MAX_VALUE;
        double x2 = -Double.MAX_VALUE;
        double y2 = -Double.MAX_VALUE;
        double z2 = -Double.MAX_VALUE;
        for (Vec3 point : points) {
            x1 = Math.min(x1, point.x);
            y1 = Math.min(y1, point.y);
            z1 = Math.min(z1, point.z);
            x2 = Math.max(x2, point.x);
            y2 = Math.max(y2, point.y);
            z2 = Math.max(z2, point.z);
        }
        return new AABB(x1, y1, z1, x2, y2, z2);
    }

    public int getRiftSeed() {
        return seed;
    }

    public int getRiftSize() {
        return size;
    }

    public Vec3[] getPoints() {
        return points;
    }

    public float[] getWidths() {
        return widths;
    }

    public AABB getBoundingBox() {
        return dimensions;
    }

    public FluxRiftReconstructor onlyCenterPoints(int num) {
        if (num < 0 || num > points.length) {
            throw new IndexOutOfBoundsException(
                    "Requested " + num + " rift points when max is " + points.length);
        }
        if (num % 2 != 0) {
            throw new IllegalArgumentException("Point number must be multiple of 2");
        }
        Vec3[] newPoints = new Vec3[num];
        float[] newWidths = new float[num];
        for (int i = 0; i < num; i++) {
            newPoints[i] = points[i + (points.length / 2 - num / 2)];
            newWidths[i] = widths[i + (points.length / 2 - num / 2)];
        }
        return new FluxRiftReconstructor(seed, size, newPoints, newWidths);
    }
}
