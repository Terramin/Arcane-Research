package arcaneresearch.common.items.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.testutil.TestGame;
import net.minecraft.world.item.Rarity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Primordial pearl rarity")
class PrimordialPearlRarityTest {

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
    }

    @Test
    @DisplayName("the pearl is epic, like in 1.20.1")
    void rarityIsEpic() {
        assertEquals(Rarity.EPIC, PrimordialPearlItem.RARITY,
                "1.20.1 registered the primordial pearl with Rarity.EPIC");
    }
}
