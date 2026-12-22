package arcaneresearch.common.tiles.devices;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the element-wise decode through the pure rules helper. The block
 * entity itself cannot be touched here: {@code BlockEntity} initializes the
 * game registries, which requires a bootstrap this test suite never performs.
 */
@DisplayName("Mirror: buffered output list is decoded element-wise")
class TileMirrorNbtTest {

    private static final Function<CompoundTag, String> DECODER = tag -> tag.getString("value");
    private static final Predicate<String> KEEP = value -> !value.isEmpty();

    private static ListTag entries(String... values) {
        ListTag entries = new ListTag();
        for (String value : values) {
            CompoundTag entry = new CompoundTag();
            if (value != null) {
                entry.putString("value", value);
            }
            entries.add(entry);
        }
        return entries;
    }

    @Test
    @DisplayName("one corrupted entry only loses that entry")
    void corruptedEntryKeepsTheOthers() {
        List<String> decoded = MirrorBufferRules.decodeEach(entries("first", null, "third"), DECODER, KEEP);
        assertEquals(List.of("first", "third"), decoded);
    }

    @Test
    @DisplayName("a throwing decoder only loses that entry")
    void throwingDecoderKeepsTheOthers() {
        List<String> decoded = MirrorBufferRules.decodeEach(entries("first", "boom", "third"), tag -> {
            String value = tag.getString("value");
            if ("boom".equals(value)) {
                throw new IllegalArgumentException("corrupted entry");
            }
            return value;
        }, KEEP);
        assertEquals(List.of("first", "third"), decoded);
    }

    @Test
    @DisplayName("a fully corrupted list loads as empty instead of throwing")
    void fullyCorruptedListIsEmpty() {
        assertTrue(MirrorBufferRules.decodeEach(entries(null, null), DECODER, KEEP).isEmpty());
    }
}
