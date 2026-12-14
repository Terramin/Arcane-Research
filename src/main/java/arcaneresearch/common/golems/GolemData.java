package arcaneresearch.common.golems;

import arcaneresearch.api.golems.IGolemProperties;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

/**
 * Synced data of a golem: part properties, color, flags and climbing state.
 *
 * <p>The properties are stored as two ints (high and low half of the packed long) because
 * {@code EntityDataSerializers} has no long serializer.</p>
 */
public final class GolemData {

    public static final byte FLAG_FOLLOWING = 0x02;
    public static final byte FLAG_COMBAT = 0x08;

    private static final EntityDataAccessor<Integer> PROPS_HIGH =
            SynchedEntityData.defineId(EntityArcaneresearchGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PROPS_LOW =
            SynchedEntityData.defineId(EntityArcaneresearchGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EXTRA =
            SynchedEntityData.defineId(EntityArcaneresearchGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> CLIMBING =
            SynchedEntityData.defineId(EntityArcaneresearchGolem.class, EntityDataSerializers.BYTE);

    private GolemData() {
    }

    public static void define(SynchedEntityData data) {
        data.define(PROPS_HIGH, 0);
        data.define(PROPS_LOW, 0);
        data.define(EXTRA, 0);
        data.define(CLIMBING, (byte) 0);
    }

    public static IGolemProperties properties(SynchedEntityData data) {
        long bits = ((long) data.get(PROPS_HIGH) << 32) | (data.get(PROPS_LOW) & 0xFFFFFFFFL);
        if (bits == 0L) {
            return new GolemProperties();
        }
        IGolemProperties properties = GolemProperties.fromLong(bits);
        return properties != null ? properties : new GolemProperties();
    }

    public static void properties(SynchedEntityData data, IGolemProperties properties) {
        if (properties == null) {
            return;
        }
        long bits = properties.toLong();
        data.set(PROPS_HIGH, (int) (bits >>> 32));
        data.set(PROPS_LOW, (int) bits);
    }

    public static byte color(SynchedEntityData data) {
        return (byte) (data.get(EXTRA) & 0xFF);
    }

    public static void color(SynchedEntityData data, byte color) {
        int extra = data.get(EXTRA);
        data.set(EXTRA, (extra & 0xFFFFFF00) | (color & 0xFF));
    }

    public static byte flags(SynchedEntityData data) {
        return (byte) ((data.get(EXTRA) >> 8) & 0xFF);
    }

    public static void flags(SynchedEntityData data, byte flags) {
        int extra = data.get(EXTRA);
        data.set(EXTRA, (extra & 0xFFFF00FF) | ((flags & 0xFF) << 8));
    }

    public static boolean hasFlag(SynchedEntityData data, byte flag) {
        return (flags(data) & flag) != 0;
    }

    public static void setFlag(SynchedEntityData data, byte flag, boolean value) {
        byte flags = flags(data);
        flags = (byte) (value ? (flags | flag) : (flags & ~flag));
        flags(data, flags);
    }

    public static boolean climbing(SynchedEntityData data) {
        return (data.get(CLIMBING) & 0x01) != 0;
    }

    public static void climbing(SynchedEntityData data, boolean climbing) {
        byte value = data.get(CLIMBING);
        value = (byte) (climbing ? (value | 0x01) : (value & 0xFE));
        data.set(CLIMBING, value);
    }
}
