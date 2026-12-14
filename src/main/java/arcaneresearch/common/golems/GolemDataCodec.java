package arcaneresearch.common.golems;

/**
 * Packs golem part ids and rank into a long, one byte per field.
 *
 * <p>Field order is part of the save format: material, head, arms, legs, addon, rank.</p>
 */
public final class GolemDataCodec {

    public static final int FIELD_MATERIAL = 0;
    public static final int FIELD_HEAD = 1;
    public static final int FIELD_ARMS = 2;
    public static final int FIELD_LEGS = 3;
    public static final int FIELD_ADDON = 4;
    public static final int FIELD_RANK = 5;

    private GolemDataCodec() {
    }

    public static int getByte(long value, int field) {
        checkField(field);
        return (int) ((value >>> (field * 8)) & 0xFFL);
    }

    public static long setByte(long value, int newByte, int field) {
        checkField(field);
        long mask = ~(0xFFL << (field * 8));
        return (value & mask) | ((long) (newByte & 0xFF) << (field * 8));
    }

    private static void checkField(int field) {
        if (field < 0 || field > FIELD_RANK) {
            throw new IllegalArgumentException("Unknown golem data field: " + field);
        }
    }
}
