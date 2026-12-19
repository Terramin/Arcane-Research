package arcaneresearch.common.entities.monster.mods;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

@DisplayName("Champions: таблица модификаторов")
class ChampionModifierTest {

    @Test
    @DisplayName("id модификатора совпадает с его индексом")
    void idsMatchIndexes() {
        for (int i = 0; i < ChampionModifier.MODS.length; i++) {
            ChampionModifier mod = ChampionModifier.MODS[i];
            assertNotNull(mod);
            assertEquals(i, mod.id);
            assertNotNull(mod.effect);
            assertNotNull(mod.attributeMod);
            assertEquals(AttributeModifier.Operation.ADD_VALUE, mod.attributeMod.operation());
        }
    }

    @Test
    @DisplayName("TAINTED_ID указывает на tainted")
    void taintedIdPointsAtTainted() {
        assertTrue(ChampionModifier.TAINTED_ID >= 0 && ChampionModifier.TAINTED_ID < ChampionModifier.MODS.length);
        assertEquals("tainted", ChampionModifier.MODS[ChampionModifier.TAINTED_ID].getName());
    }

    @Test
    @DisplayName("getById отсекает выход за границы")
    void getByIdIsBoundsChecked() {
        assertSame(ChampionModifier.MODS[0], ChampionModifier.getById(0));
        assertNull(ChampionModifier.getById(-1));
        assertNull(ChampionModifier.getById(ChampionModifier.MODS.length));
    }

    @Test
    @DisplayName("getRandomModifier всегда возвращает элемент таблицы")
    void randomModifierStaysInTable() {
        Random random = new Random(1234L);
        for (int i = 0; i < 100; i++) {
            ChampionModifier mod = ChampionModifier.getRandomModifier(random);
            assertNotNull(mod);
            assertSame(ChampionModifier.MODS[mod.id], mod);
        }
    }

    @Test
    @DisplayName("модификаторы имеют уникальные имена и id модификаторов атрибутов")
    void namesAndAttributeIdsAreUnique() {
        java.util.Set<String> names = new java.util.HashSet<>();
        java.util.Set<net.minecraft.resources.Identifier> attributeIds = new java.util.HashSet<>();
        for (ChampionModifier mod : ChampionModifier.MODS) {
            assertTrue(names.add(mod.getName()), "duplicate champion name " + mod.getName());
            assertTrue(attributeIds.add(mod.attributeMod.id()), "duplicate attribute id " + mod.attributeMod.id());
        }
    }
}
