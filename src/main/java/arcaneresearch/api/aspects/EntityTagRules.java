package arcaneresearch.api.aspects;

import java.util.List;
import java.util.Objects;

import javax.annotation.Nullable;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;









public final class EntityTagRules {








    public record Condition(String name, Object value) {
        public Condition {
            Objects.requireNonNull(name, "condition name");
            Objects.requireNonNull(value, "condition value");
        }
    }

    private EntityTagRules() {
    }








    public static boolean matches(@Nullable CompoundTag tag, @Nullable List<Condition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }
        if (tag == null) {
            return false;
        }
        for (Condition condition : conditions) {
            if (!tag.contains(condition.name())) {
                return false;
            }
            if (!equals(tag.get(condition.name()), condition.value())) {
                return false;
            }
        }
        return true;
    }

     
    private static boolean equals(Tag actual, Object expected) {
        if (expected instanceof Boolean bool) {
            return actual instanceof ByteTag byteTag
                    && byteTag.byteValue() == (bool ? 1 : 0);
        }
        if (expected instanceof Byte value) {
            return actual instanceof ByteTag byteTag && byteTag.byteValue() == value;
        }
        if (expected instanceof Short value) {
            return actual instanceof ShortTag shortTag && shortTag.shortValue() == value;
        }
        if (expected instanceof Integer value) {
            return actual instanceof IntTag intTag && intTag.intValue() == value;
        }
        if (expected instanceof Long value) {
            return actual instanceof LongTag longTag && longTag.longValue() == value;
        }
        if (expected instanceof Float value) {
            return actual instanceof FloatTag floatTag && floatTag.floatValue() == value;
        }
        if (expected instanceof Double value) {
            return actual instanceof DoubleTag doubleTag && doubleTag.doubleValue() == value;
        }
        if (expected instanceof String value) {
            return actual instanceof StringTag stringTag && stringTag.value().equals(value);
        }


        return String.valueOf(expected).equals(actual.toString());
    }
}
