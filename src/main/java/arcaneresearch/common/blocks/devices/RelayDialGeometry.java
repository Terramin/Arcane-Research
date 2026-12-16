package arcaneresearch.common.blocks.devices;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;














public final class RelayDialGeometry {

     
    public static final double DIAL_MIN_Y = 1.0D / 16.0D;

     
    public static final double DIAL_MAX_Y = 4.0D / 16.0D;









    public enum Dial {
        INPUT,
        OUTPUT
    }





    private static final AABB SOUTH_OUTPUT = new AABB(
            2.0D / 16.0D, DIAL_MIN_Y, 2.0D / 16.0D,
            6.0D / 16.0D, DIAL_MAX_Y, 6.0D / 16.0D);





    private static final AABB SOUTH_INPUT = new AABB(
            6.0D / 16.0D, DIAL_MIN_Y, 10.0D / 16.0D,
            10.0D / 16.0D, DIAL_MAX_Y, 14.0D / 16.0D);

     
    private static final VoxelShape PLATE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    private static final Map<Direction, VoxelShape> SELECTION_SHAPES = createSelectionShapes();

    private RelayDialGeometry() {
    }









    public static AABB bounds(Direction facing, Dial dial) {
        return rotateFromSouth(dial == Dial.OUTPUT ? SOUTH_OUTPUT : SOUTH_INPUT, facing);
    }










    public static VoxelShape selectionShape(Direction facing) {
        return SELECTION_SHAPES.get(facing);
    }








    public static Dial hit(Vec3 localHit, Direction facing) {
        for (Dial dial : Dial.values()) {
            if (bounds(facing, dial).inflate(1.0E-7D).contains(localHit)) {
                return dial;
            }
        }
        return null;
    }

    private static Map<Direction, VoxelShape> createSelectionShapes() {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            shapes.put(facing, Shapes.or(
                    PLATE,
                    Shapes.create(bounds(facing, Dial.INPUT)),
                    Shapes.create(bounds(facing, Dial.OUTPUT))));
        }
        return shapes;
    }










    private static AABB rotateFromSouth(AABB box, Direction facing) {
        double minX = box.minX - 0.5D;
        double maxX = box.maxX - 0.5D;
        double minZ = box.minZ - 0.5D;
        double maxZ = box.maxZ - 0.5D;

        double x1;
        double x2;
        double z1;
        double z2;
        switch (facing) {
            case SOUTH -> {
                x1 = minX;
                x2 = maxX;
                z1 = minZ;
                z2 = maxZ;
            }
            case WEST -> {
                x1 = -maxZ;
                x2 = -minZ;
                z1 = minX;
                z2 = maxX;
            }
            case NORTH -> {
                x1 = -maxX;
                x2 = -minX;
                z1 = -maxZ;
                z2 = -minZ;
            }
            case EAST -> {
                x1 = minZ;
                x2 = maxZ;
                z1 = -maxX;
                z2 = -minX;
            }
            default -> throw new IllegalArgumentException(
                    "Redstone relay facing must be horizontal, got " + facing);
        }

        return new AABB(
                x1 + 0.5D, box.minY, z1 + 0.5D,
                x2 + 0.5D, box.maxY, z2 + 0.5D);
    }
}
