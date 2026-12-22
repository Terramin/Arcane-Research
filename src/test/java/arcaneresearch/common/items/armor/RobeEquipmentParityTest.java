package arcaneresearch.common.items.armor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Source-level guards for the 1.20.1 equipment behaviour that the 26.4 port must keep.
 * No Minecraft bootstrap: the classes are inspected as text.
 */
@DisplayName("Equipment parity data")
class RobeEquipmentParityTest {

    private static final Path JAVA = Path.of(System.getProperty(
                    "arcaneresearch.resources.dir", Path.of("src", "main", "resources").toString()))
            .getParent().resolve("java");

    private static String source(String relativePath) {
        try {
            return Files.readString(JAVA.resolve(relativePath), StandardCharsets.UTF_8)
                    .replaceAll("\\s+", "");
        } catch (IOException e) {
            return fail("Cannot read source " + relativePath, e);
        }
    }

    @Test
    @DisplayName("cloth robe is dyeable and keeps 0x6A4C00 as its undyed color")
    void clothRobeIsDyeableWithDefaultColor() {
        String source = source("arcaneresearch/common/items/armor/ItemRobeArmor.java");
        assertTrue(source.contains("DyeableLeatherItem"),
                "the vanilla armor dye recipe only matches DyeableLeatherItem");
        assertTrue(source.contains("privatestaticfinalintDEFAULT_COLOR=0x6A4C00;"));
        assertTrue(source.contains("tag!=null&&tag.contains(\"color\")?tag.getInt(\"color\"):DEFAULT_COLOR"));
    }

    @Test
    @DisplayName("void robe is dyeable and keeps 0x6A3880 as its undyed color")
    void voidRobeIsDyeableWithDefaultColor() {
        String source = source("arcaneresearch/common/items/armor/ItemVoidRobeArmor.java");
        assertTrue(source.contains("DyeableLeatherItem"),
                "the vanilla armor dye recipe only matches DyeableLeatherItem");
        assertTrue(source.contains("privatestaticfinalintDEFAULT_COLOR=6961280;"));
        assertEquals(0x6A3880, 6961280);
        assertTrue(source.contains("tag!=null&&tag.contains(\"color\")?tag.getInt(\"color\"):DEFAULT_COLOR"));
    }

    @Test
    @DisplayName("robe dye recipes target the robe classes")
    void robeDyeRecipesTargetTheRobes() {
        String cloth = source("arcaneresearch/common/lib/crafting/RecipesRobeArmorDyes.java");
        assertTrue(cloth.contains("instanceofItemRobeArmor"), "cloth dye recipe no longer targets ItemRobeArmor");
        assertTrue(cloth.contains("robe.setColor(armorStack,color)"));

        String voidRobe = source("arcaneresearch/common/lib/crafting/RecipesVoidRobeArmorDyes.java");
        assertTrue(voidRobe.contains("instanceofItemVoidRobeArmor"),
                "void robe dye recipe no longer targets ItemVoidRobeArmor");
        assertTrue(voidRobe.contains("robe.setColor(armorStack,color)"));
    }

    @Test
    @DisplayName("primordial pearl is registered as epic")
    void primordialPearlIsEpic() {
        String source = source("arcaneresearch/common/items/resources/PrimordialPearlItem.java");
        assertTrue(source.contains(".rarity(Rarity.EPIC)"),
                "the pearl lost its epic rarity");
    }

    @Test
    @DisplayName("zombie brain and triple meat treat are meat, so wolves can eat them")
    void meatSnacksAreWolfFood() {
        assertTrue(source("arcaneresearch/common/items/consumables/ItemZombieBrain.java").contains(".meat()"),
                "zombie brain is no longer meat food");
        assertTrue(source("arcaneresearch/common/items/consumables/ItemTripleMeatTreat.java").contains(".meat()"),
                "triple meat treat is no longer meat food");
    }
}
