package arcaneresearch.common.golems;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Големы: упаковка данных в long")
class GolemDataCodecTest {

    @Test
    void fieldsAreIndependent() {
        long data = 0L;
        data = GolemDataCodec.setByte(data, 3, GolemDataCodec.FIELD_MATERIAL);
        data = GolemDataCodec.setByte(data, 7, GolemDataCodec.FIELD_RANK);

        assertEquals(3, GolemDataCodec.getByte(data, GolemDataCodec.FIELD_MATERIAL));
        assertEquals(7, GolemDataCodec.getByte(data, GolemDataCodec.FIELD_RANK));
        assertEquals(0, GolemDataCodec.getByte(data, GolemDataCodec.FIELD_HEAD));
    }

    @Test
    void roundTripsEveryField() {
        int[] values = {255, 1, 2, 3, 4, 10};
        long data = 0L;
        for (int i = 0; i < values.length; i++) {
            data = GolemDataCodec.setByte(data, values[i], i);
        }
        for (int i = 0; i < values.length; i++) {
            assertEquals(values[i], GolemDataCodec.getByte(data, i));
        }
    }

    @Test
    void ignoresBitsAboveTheByte() {
        long data = GolemDataCodec.setByte(0L, 0x1FF, GolemDataCodec.FIELD_ADDON);
        assertEquals(0xFF, GolemDataCodec.getByte(data, GolemDataCodec.FIELD_ADDON));
        assertEquals(0, GolemDataCodec.getByte(data, GolemDataCodec.FIELD_RANK));
    }

    @Test
    void legacyPackedValueKeepsItsMeaning() {
        // Saved by the previous implementation: material 0, head 1, arms 2, legs 3, addon 4, rank 10.
        long legacy = 0x0000_0A04_0302_0100L;
        int[] expected = {0, 1, 2, 3, 4, 10};
        for (int field = 0; field < expected.length; field++) {
            assertEquals(expected[field], GolemDataCodec.getByte(legacy, field), "field " + field);
        }

        long rebuilt = 0L;
        for (int field = 0; field < expected.length; field++) {
            rebuilt = GolemDataCodec.setByte(rebuilt, expected[field], field);
        }
        assertEquals(legacy, rebuilt);
    }

    @Test
    void rejectsUnknownFields() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> GolemDataCodec.getByte(0L, GolemDataCodec.FIELD_RANK + 1));
    }
}
