package arcaneresearch.common.blocks.essentia;
import net.minecraft.core.Direction;









public final class JarFacing {
    public static final int NORTH = 2;
    public static final int SOUTH = 3;
    public static final int WEST = 4;
    public static final int EAST = 5;

    private JarFacing() {
    }

     
    public static int fromYaw(float yaw) {
        int l = (int) Math.floor(yaw * 4.0f / 360.0f + 0.5f) & 3;
        return switch (l) {
            case 0 -> NORTH;
            case 1 -> EAST;
            case 2 -> SOUTH;
            default -> WEST;
        };
    }





    public static int labelYawDegrees(int facing) {
        return switch (facing) {
            case NORTH -> 180;
            case WEST -> 270;
            case EAST -> 90;
            default -> 0;
        };
    }
}
