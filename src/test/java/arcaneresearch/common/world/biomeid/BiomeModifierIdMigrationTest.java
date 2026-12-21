package arcaneresearch.common.world.biomeid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Биом-модификатор: согласование старого и нового id")
class BiomeModifierIdMigrationTest {

    @Test
    @DisplayName("решение зависит от наличия id и приоритета паков")
    void decisionTable() {
        // neither / only new
        assertEquals(BiomeModifierIdMigration.Action.UNCHANGED,
                BiomeModifierIdMigration.decide(false, false, false));
        assertEquals(BiomeModifierIdMigration.Action.UNCHANGED,
                BiomeModifierIdMigration.decide(false, true, false));

        // only old -> migrate under the new id
        assertEquals(BiomeModifierIdMigration.Action.MIGRATE_OLD,
                BiomeModifierIdMigration.decide(true, false, false));

        // both, old from the same or a lower-priority pack -> new wins
        assertEquals(BiomeModifierIdMigration.Action.DROP_OLD,
                BiomeModifierIdMigration.decide(true, true, false));

        // both, old from a higher-priority pack (datapack override) -> old content wins
        assertEquals(BiomeModifierIdMigration.Action.ADOPT_OVERRIDE,
                BiomeModifierIdMigration.decide(true, true, true));
    }

    @Test
    @DisplayName("оверрайдом считается только строго более высокий приоритет")
    void overrideNeedsStrictlyHigherPriority() {
        var low = new BiomeModifierIdMigration.PackSource("file/low", 1);
        var high = new BiomeModifierIdMigration.PackSource("file/high", 5);
        var unknown = new BiomeModifierIdMigration.PackSource("file/unknown", -1);

        assertTrue(BiomeModifierIdMigration.PackSource.overrides(high, low));
        assertFalse(BiomeModifierIdMigration.PackSource.overrides(low, high));
        assertFalse(BiomeModifierIdMigration.PackSource.overrides(low, low));
        assertFalse(BiomeModifierIdMigration.PackSource.overrides(null, low));
        assertFalse(BiomeModifierIdMigration.PackSource.overrides(high, null));
        assertFalse(BiomeModifierIdMigration.PackSource.overrides(unknown, low));
        assertFalse(BiomeModifierIdMigration.PackSource.overrides(high, unknown));
    }

    @Test
    @DisplayName("предупреждение называет оба id, победителя и источник")
    void messagesNameBothIdsAndWinner() {
        String adopted = BiomeModifierIdMigration.message(
                BiomeModifierIdMigration.Action.ADOPT_OVERRIDE, "file/world");
        assertTrue(adopted.contains(BiomeModifierIdMigration.OLD_ID), adopted);
        assertTrue(adopted.contains(BiomeModifierIdMigration.NEW_ID), adopted);
        assertTrue(adopted.contains("overrides"), adopted);
        assertTrue(adopted.contains("under the new id"), adopted);
        assertTrue(adopted.contains("file/world"), adopted);

        for (BiomeModifierIdMigration.Action action : new BiomeModifierIdMigration.Action[]{
                BiomeModifierIdMigration.Action.MIGRATE_OLD,
                BiomeModifierIdMigration.Action.DROP_OLD}) {
            String message = BiomeModifierIdMigration.message(action, "mod:arcaneresearch");
            assertTrue(message.contains(BiomeModifierIdMigration.OLD_ID), message);
            assertTrue(message.contains(BiomeModifierIdMigration.NEW_ID), message);
            assertTrue(message.contains("mod:arcaneresearch"), message);
        }
        assertEquals("", BiomeModifierIdMigration.message(
                BiomeModifierIdMigration.Action.UNCHANGED, null));
    }

    @Test
    @DisplayName("неизвестный источник не превращается в null в тексте")
    void unknownSourceIsRenderedAsWord() {
        String message = BiomeModifierIdMigration.message(
                BiomeModifierIdMigration.Action.DROP_OLD, null);
        assertTrue(message.contains("source pack: unknown"), message);
    }
}
