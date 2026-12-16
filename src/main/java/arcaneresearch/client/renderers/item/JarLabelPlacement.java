package arcaneresearch.client.renderers.item;

 



public final class JarLabelPlacement {
    public static final float BLOCK_Y = -0.1F;
    public static final float BLOCK_FORWARD = 0.315F;
    public static final float BLOCK_HALF_SIZE = 0.25F;

     
    private static final float VERTICAL_BIAS = 0.025F;
     
    private static final float SURFACE_OFFSET = 0.0025F;
    private static final float WIDTH_MARGIN = 0.01F;

    private JarLabelPlacement() {
    }

     
    public record Face(float minX, float maxX, float minY, float maxY, float minZ, float maxZ) {
    }

     
    public record Placement(float x, float y, float z, float half) {
    }

     
    public static Placement fallback(boolean north) {
        return new Placement(0.0F, BLOCK_Y,
                north ? -BLOCK_FORWARD : BLOCK_FORWARD, BLOCK_HALF_SIZE);
    }

     



    public static Placement fromFace(Face face, boolean north) {
        float plane = north ? face.minZ() : face.maxZ();
        float cx = (face.minX() + face.maxX()) * 0.5F - 0.5F;
        float cy = (face.minY() + face.maxY()) * 0.5F - 0.5F + VERTICAL_BIAS;
        float cz = plane - 0.5F + (north ? -SURFACE_OFFSET : SURFACE_OFFSET);
        float half = Math.min(BLOCK_HALF_SIZE, (face.maxX() - face.minX()) * 0.5F - WIDTH_MARGIN);
        return half > 0.0F ? new Placement(cx, cy, cz, half) : null;
    }
}
