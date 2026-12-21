package arcaneresearch.api.research.notes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.api.aspects.Aspect;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Notes: NBT codec round trip")
class NoteDataCodecTest {

    @Test
    @DisplayName("missing compound reads the empty note")
    void missingCompoundReadsEmpty() {
        assertEquals(NoteData.EMPTY, NoteDataCodec.read(null));
        assertEquals(NoteData.EMPTY, NoteDataCodec.read(new CompoundTag()));
    }

    @Test
    @DisplayName("every field survives a round trip")
    void roundTripPreservesFields() {
        NoteData original = new NoteData("KEY",
                List.of(new NoteData.AspectRequirement(Aspect.AIR, 3, 1),
                        new NoteData.AspectRequirement(Aspect.FIRE, 2, 2)),
                Map.of("ignis", (byte) 4), true, false, true);

        CompoundTag tag = new CompoundTag();
        NoteDataCodec.write(tag, original);

        assertEquals(original, NoteDataCodec.read(tag));
    }

    @Test
    @DisplayName("unknown aspects are dropped but indices stay aligned")
    void unknownAspectsKeepAlignment() {
        CompoundTag tag = new CompoundTag();
        tag.putString("key", "KEY");
        tag.put("tags", strings("bogus", "aer"));
        tag.put("need", ints(5, 2));
        tag.put("have", ints(5, 1));

        NoteData data = NoteDataCodec.read(tag);

        assertEquals(1, data.requirements().size());
        assertEquals(Aspect.getAspect("aer"), data.requirements().get(0).aspect());
        assertEquals(2, data.requirements().get(0).need());
        assertEquals(1, data.requirements().get(0).have());
    }

    @Test
    @DisplayName("the legacy hex flag reads as stage2 and is dropped on write")
    void legacyHexFlagMigrates() {
        CompoundTag tag = new CompoundTag();
        tag.putString("key", "KEY");
        tag.putBoolean("hex", true);

        NoteData data = NoteDataCodec.read(tag);
        assertTrue(data.stage2());

        NoteDataCodec.write(tag, data);
        assertFalse(tag.contains("hex"));
        assertTrue(tag.getBooleanOr("stage2", false));
    }

    @Test
    @DisplayName("an empty key is normalized to null")
    void emptyKeyIsNull() {
        CompoundTag tag = new CompoundTag();
        tag.putString("key", "");

        assertNull(NoteDataCodec.read(tag).key());
    }

    private static ListTag strings(String... values) {
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static ListTag ints(int... values) {
        ListTag list = new ListTag();
        for (int value : values) {
            list.add(IntTag.valueOf(value));
        }
        return list;
    }
}
