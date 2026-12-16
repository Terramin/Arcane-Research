package arcaneresearch.common.lib.utils;









public final class WarpVisionRules {

    private WarpVisionRules() {
    }











    public static boolean isLyingInCone(double[] target, double[] apex, double[] axisEnd,
                                        float aperture) {
        double[] apexToTarget = difference(apex, target);
        double[] axis = difference(apex, axisEnd);
        double axisLength = magnitude(axis);
        double targetLength = magnitude(apexToTarget);
        if (axisLength <= 0.0 || targetLength <= 0.0) {
            return false;
        }
        double dot = dotProduct(apexToTarget, axis);
        double cosine = dot / targetLength / axisLength;
        if (cosine <= Math.cos(aperture / 2.0)) {
            return false;
        }

        return dot / axisLength < axisLength;
    }

    private static double[] difference(double[] a, double[] b) {
        return new double[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    private static double dotProduct(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static double magnitude(double[] a) {
        return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
    }
}
