package arcaneresearch.common.lib.aura;

 
public final class VisRange {

    private VisRange() {
    }




    public static float inRange(Object dimension1, Object dimension2, double distanceSquared, int range) {
        if (dimension1 == null || dimension2 == null || !dimension1.equals(dimension2)) {
            return -1.0f;
        }
        return distanceSquared > (double) range * range ? -1.0f : (float) distanceSquared;
    }
}
