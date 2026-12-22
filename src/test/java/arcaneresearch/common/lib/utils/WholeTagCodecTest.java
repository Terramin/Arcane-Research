package arcaneresearch.common.lib.utils;

import arcaneresearch.testutil.TestGame;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("WholeTagCodec: namespaced and filtered layouts")
class WholeTagCodecTest {

    private static final String CHILD = "Sync";

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    private static ValueInput input(CompoundTag tag) {
        return TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag);
    }

    private static CompoundTag payload() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("stability", -12);
        tag.putLong("lastStabUpdate", 7L);
        tag.putString("name", "rift");
        return tag;
    }

    @Test
    @DisplayName("filtered only copies the owned keys")
    void filteredCopiesOwnedKeys() {
        CompoundTag source = payload();
        source.putString("foreign", "keep out");
        source.putInt("id", 42);

        CompoundTag decoded = input(source)
                .read(WholeTagCodec.filtered("stability", "lastStabUpdate"))
                .orElseThrow();

        assertEquals(-12, decoded.getIntOr("stability", 0));
        assertEquals(7L, decoded.getLongOr("lastStabUpdate", 0L));
        assertFalse(decoded.contains("name"));
        assertFalse(decoded.contains("foreign"));
        assertFalse(decoded.contains("id"));
    }

    @Test
    @DisplayName("child writes a nested compound and reads it back")
    void childWritesNestedAndReadsBack() {
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        output.store(WholeTagCodec.child(CHILD), payload());
        CompoundTag written = output.buildResult();

        assertTrue(written.contains(CHILD));
        assertEquals(payload(), written.getCompoundOrEmpty(CHILD));

        // Surround it with the block-entity metadata a real save carries.
        written.putString("id", "arcaneresearch:test");
        written.putInt("x", 1);
        written.putInt("y", 2);
        written.putInt("z", 3);

        assertEquals(payload(), input(written).read(WholeTagCodec.child(CHILD)).orElseThrow());
    }

    @Test
    @DisplayName("child falls back to the legacy flat layout")
    void childReadsLegacyFlatLayout() {
        CompoundTag legacy = payload();
        legacy.putString("id", "arcaneresearch:test");

        CompoundTag decoded = input(legacy).read(WholeTagCodec.child(CHILD)).orElseThrow();

        assertEquals(-12, decoded.getIntOr("stability", 0));
        assertEquals(7L, decoded.getLongOr("lastStabUpdate", 0L));
        assertEquals("rift", decoded.getStringOr("name", ""));
    }

    @Test
    @DisplayName("the nested child wins over the legacy flat keys")
    void childWinsOverFlat() {
        CompoundTag both = new CompoundTag();
        CompoundTag nested = new CompoundTag();
        nested.putInt("stability", 5);
        nested.putString("foreign", "inside");
        both.put(CHILD, nested);
        both.putInt("stability", 99);

        CompoundTag decoded = input(both).read(WholeTagCodec.child(CHILD, "stability")).orElseThrow();

        assertEquals(5, decoded.getIntOr("stability", 0));
        assertFalse(decoded.contains("foreign"));
    }
}
