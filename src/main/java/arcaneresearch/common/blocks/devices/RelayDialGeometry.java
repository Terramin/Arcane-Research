package arcaneresearch.common.blocks.devices;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Geometry of the two adjustment dials on the {@link BlockRedstoneRelay}.
 *
 * <p>The relay's {@code FACING} property points towards its redstone input, so the
 * input dial sits on the {@code FACING} side of the block and the output dial on the
 * opposite side. Both dials occupy the same vertical band - one to four pixels above
 * the bottom of the block - and rest on the two pixel high relay plate.</p>
 *
 * <p>All coordinates in this class are local to the relay block, i.e. {@code 0..1}
 * on every axis. The geometry is authored for {@code FACING = SOUTH} and rotated
 * around the block's vertical centre line for the other horizontal directions,
 * mirroring the rotation used by the original Thaumcraft model.</p>
 */
public final class RelayDialGeometry {

    /** Lowest {@code y} of a dial, in block coordinates (one pixel). */
    public static final double DIAL_MIN_Y = 1.0D / 16.0D;

    /** Highest {@code y} of a dial, in block coordinates (four pixels). */
    public static final double DIAL_MAX_Y = 4.0D / 16.0D;

    /**
     * The two adjustable dials of a redstone relay.
     *
     * <p>{@link #INPUT} configures the minimum input signal required to power the
     * relay, while {@link #OUTPUT} configures the signal strength emitted while it
     * is powered. The names describe what the dial controls, not where it is
     * located - use {@link RelayDialGeometry#bounds(Direction, Dial)} for that.</p>
     */
    public enum Dial {
        INPUT,
        OUTPUT
    }

    /**
     * Bounds of the output dial for {@code FACING = SOUTH}, in block coordinates.
     * This is the north-west knob of the unrotated model.
     */
    private static final AABB SOUTH_OUTPUT = new AABB(
            2.0D / 16.0D, DIAL_MIN_Y, 2.0D / 16.0D,
            6.0D / 16.0D, DIAL_MAX_Y, 6.0D / 16.0D);

    /**
     * Bounds of the input dial for {@code FACING = SOUTH}, in block coordinates.
     * This is the south-east knob of the unrotated model.
     */
    private static final AABB SOUTH_INPUT = new AABB(
            6.0D / 16.0D, DIAL_MIN_Y, 10.0D / 16.0D,
            10.0D / 16.0D, DIAL_MAX_Y, 14.0D / 16.0D);

    /** The flat two pixel plate that forms the base of the relay. */
    private static final VoxelShape PLATE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    private static final Map<Direction, VoxelShape> SELECTION_SHAPES = createSelectionShapes();

    private RelayDialGeometry() {
    }

    /**
     * Returns the bounds of one dial for the given horizontal facing.
     *
     * @param facing the relay's {@code FACING} value; must be horizontal
     * @param dial   the dial to query
     * @return the dial bounds in block-local coordinates
     * @throws IllegalArgumentException if {@code facing} is vertical
     */
    public static AABB bounds(Direction facing, Dial dial) {
        return rotateFromSouth(dial == Dial.OUTPUT ? SOUTH_OUTPUT : SOUTH_INPUT, facing);
    }

    /**
     * Returns the shape used for the block outline and for interaction ray tracing.
     *
     * <p>It is the relay plate plus both dials, so the dials can be clicked
     * directly instead of relying on the thin plate underneath them.</p>
     *
     * @param facing the relay's {@code FACING} value; must be horizontal
     * @return the selection shape in block-local coordinates
     */
    public static VoxelShape selectionShape(Direction facing) {
        return SELECTION_SHAPES.get(facing);
    }

    /**
     * Tests a block-local hit position against both dials.
     *
     * @param localHit hit position relative to the relay block origin
     * @param facing   the relay's {@code FACING} value; must be horizontal
     * @return the dial that was hit, or {@code null} if neither dial was hit
     */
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

    /**
     * Rotates a dial box authored for {@code FACING = SOUTH} around the block's
     * vertical centre line.
     *
     * @param box    the unrotated box
     * @param facing the target horizontal facing
     * @return the rotated box
     * @throws IllegalArgumentException if {@code facing} is vertical
     */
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
