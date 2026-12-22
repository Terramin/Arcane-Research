package arcaneresearch.common.items.wands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.api.wands.WandCap;
import arcaneresearch.api.wands.WandRod;
import arcaneresearch.testutil.TestGame;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

@DisplayName("Wands: the display name is built from the rod and cap")
class WandNameTest {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("arcaneresearch", "item/wand/test");

    private static WandCap cap;
    private static WandRod rod;
    private static WandRod staffRod;

    private static WandCap previousCap;
    private static WandRod previousRod;
    private static WandRod previousStaffRod;
    private static String previousName;
    private static String previousCapText;
    private static String previousRodText;
    private static String previousStaffText;
    private static String previousObjText;

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
        // The item constructors register into the global maps; keep the previous
        // entries so other tests are unaffected by this one.
        previousCap = WandCap.caps.get("iron");
        previousRod = WandRod.rods.get("wood");
        previousStaffRod = WandRod.rods.get("greatwood_staff");
        cap = new WandCap("iron", 1.0F, 0, ItemStack.EMPTY, 1, TEXTURE);
        rod = new WandRod("wood", 100, ItemStack.EMPTY, 1, TEXTURE);
        staffRod = new WandRod("greatwood_staff", 375, ItemStack.EMPTY, 1, TEXTURE);

        // Unit tests do not load the mod language files, so provide the entries
        // the name builder reads and put the originals back afterwards.
        Map<String, String> language = Language.getInstance().getLanguageData();
        previousName = language.put("item.Wand.name", "%CAP %ROD %OBJ");
        previousCapText = language.put("item.Wand.iron.cap", "Iron Capped");
        previousRodText = language.put("item.Wand.wood.rod", "Wooden");
        previousStaffText = language.put("item.Wand.greatwood.rod", "Greatwood");
        previousObjText = language.put("item.Wand.wand.obj", "Wand");
        language.put("item.Wand.staff.obj", "Staff");
        language.put("item.Wand.sceptre.obj", "Sceptre");
    }

    @AfterAll
    static void restore() {
        restore(WandCap.caps, "iron", previousCap);
        restore(WandRod.rods, "wood", previousRod);
        restore(WandRod.rods, "greatwood_staff", previousStaffRod);

        Map<String, String> language = Language.getInstance().getLanguageData();
        restore(language, "item.Wand.name", previousName);
        restore(language, "item.Wand.iron.cap", previousCapText);
        restore(language, "item.Wand.wood.rod", previousRodText);
        restore(language, "item.Wand.greatwood.rod", previousStaffText);
        restore(language, "item.Wand.wand.obj", previousObjText);
        language.remove("item.Wand.staff.obj");
        language.remove("item.Wand.sceptre.obj");
    }

    private static <T> void restore(Map<String, T> map, String key, T previous) {
        if (previous == null) {
            map.remove(key);
        } else {
            map.put(key, previous);
        }
    }

    @Test
    @DisplayName("cap, rod and form make up the name")
    void nameUsesCapRodAndForm() {
        assertEquals("Iron Capped Wooden Wand", ItemWand.buildName(cap, rod, false, false).getString());
        assertEquals("Iron Capped Wooden Staff", ItemWand.buildName(cap, rod, true, false).getString());
        assertEquals("Iron Capped Wooden Sceptre", ItemWand.buildName(cap, rod, false, true).getString());
    }

    @Test
    @DisplayName("the _staff suffix is stripped from the rod tag before translation")
    void staffRodTagIsStripped() {
        assertEquals("Iron Capped Greatwood Staff",
                ItemWand.buildName(cap, staffRod, true, false).getString());
    }

    @Test
    @DisplayName("ItemWand overrides getName(ItemStack), the 26.4 name hook")
    void getNameIsOverridden() throws NoSuchMethodException {
        assertEquals(ItemWand.class,
                ItemWand.class.getMethod("getName", ItemStack.class).getDeclaringClass());
    }
}
