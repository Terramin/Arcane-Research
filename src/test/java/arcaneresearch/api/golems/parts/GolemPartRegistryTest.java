package arcaneresearch.api.golems.parts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Големы: реестр частей")
class GolemPartRegistryTest {

    private static final class Part {
        private int id = -1;
    }

    private static GolemPartRegistry<Part> registry() {
        return new GolemPartRegistry<>((part, id) -> part.id = id);
    }

    @Test
    void assignsSequentialIds() {
        GolemPartRegistry<Part> registry = registry();
        Part first = registry.register(new Part());
        Part second = registry.register(new Part());

        assertEquals(0, first.id);
        assertEquals(1, second.id);
    }

    @Test
    void unknownIdsFallBackToTheFirstPart() {
        GolemPartRegistry<Part> registry = registry();
        Part first = registry.register(new Part());
        registry.register(new Part());

        assertSame(first, registry.get(-1));
        assertSame(first, registry.get(99));
    }

    @Test
    void emptyRegistryReturnsNull() {
        assertNull(registry().get(0));
    }

    @Test
    void toArrayContainsOnlyRegisteredParts() {
        GolemPartRegistry<Part> registry = registry();
        Part first = registry.register(new Part());
        Part second = registry.register(new Part());

        assertArrayEquals(new Part[]{first, second}, registry.toArray(new Part[0]));
    }

    @Test
    void rejectsIdsBeyondTheSaveFormat() {
        GolemPartRegistry<Part> registry = registry();
        for (int i = 0; i <= GolemPartRegistry.MAX_SERIALIZABLE_ID; i++) {
            registry.register(new Part());
        }
        assertThrows(IllegalStateException.class, () -> registry.register(new Part()));
    }
}
