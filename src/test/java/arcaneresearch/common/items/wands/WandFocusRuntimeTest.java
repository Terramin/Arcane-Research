package arcaneresearch.common.items.wands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import arcaneresearch.api.wands.WandCap;
import arcaneresearch.api.wands.WandRod;
import arcaneresearch.common.items.casters.ItemFocusPouch;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Runtime checks for the 1.20.1 wand/pouch save-load path.
 *
 * <p>This project's unit tests never bootstrap the game (see build.gradle), so the
 * registries are still writable here. The test registers one test wand and
 * exercises the real code paths; if the environment cannot provide the Minecraft
 * classes, the affected checks are skipped instead of failing the suite.</p>
 */
@DisplayName("Wands/focus pouch: name and stack round trip")
class WandFocusRuntimeTest {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("arcaneresearch", "item/wand/test");
    private static final ResourceLocation WAND_ID =
            new ResourceLocation("arcaneresearch", "unit_test_wand");

    private static boolean itemsAvailable;
    private static boolean registered;
    private static Throwable itemsFailure;
    private static Throwable registrationFailure;

    private static ItemWand wand;
    private static ItemFocusPouch pouch;
    private static WandCap cap;
    private static WandRod rod;

    private static WandCap previousCap;
    private static WandRod previousRod;
    private static String previousName;
    private static String previousCapText;
    private static String previousRodText;
    private static String previousObjText;

    @BeforeAll
    static void setUp() {
        try {
            // Item constructors need the game registries, which the plain unit test
            // JVM cannot initialize. Allocate the items without their constructors:
            // the name path only reads the stack tag and the rod/cap maps.
            wand = allocate(ItemWand.class);
            pouch = allocate(ItemFocusPouch.class);
            cap = new WandCap("iron", 1.0F, 0, ItemStack.EMPTY, 1, TEXTURE);
            rod = new WandRod("wood", 100, ItemStack.EMPTY, 1, TEXTURE);
            itemsAvailable = true;
        } catch (Throwable t) {
            itemsFailure = t;
            return;
        }

        try {
            Registry.register(BuiltInRegistries.ITEM, WAND_ID, wand);
            registered = true;
        } catch (Throwable t) {
            registrationFailure = t;
        }

        Language language = Language.getInstance();
        previousName = language.getLanguageData().put("item.Wand.name", "%CAP %ROD %OBJ");
        previousCapText = language.getLanguageData().put("item.Wand.iron.cap", "Iron Capped");
        previousRodText = language.getLanguageData().put("item.Wand.wood.rod", "Wooden");
        previousObjText = language.getLanguageData().put("item.Wand.wand.obj", "Wand");
    }

    @AfterAll
    static void restore() {
        try {
            Language language = Language.getInstance();
            restore(language.getLanguageData(), "item.Wand.name", previousName);
            restore(language.getLanguageData(), "item.Wand.iron.cap", previousCapText);
            restore(language.getLanguageData(), "item.Wand.wood.rod", previousRodText);
            restore(language.getLanguageData(), "item.Wand.wand.obj", previousObjText);
            if (cap != null) {
                restore(WandCap.caps, "iron", previousCap);
            }
            if (rod != null) {
                restore(WandRod.rods, "wood", previousRod);
            }
        } catch (Throwable ignored) {
            // The runtime was not usable, nothing to restore.
        }
    }

    private static <T> void restore(Map<String, T> map, String key, T previous) {
        if (previous == null) {
            map.remove(key);
        } else {
            map.put(key, previous);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            java.lang.reflect.Field field = unsafeClass.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            Object unsafe = field.get(null);
            java.lang.reflect.Method allocateInstance =
                    unsafeClass.getMethod("allocateInstance", Class.class);
            return (T) allocateInstance.invoke(unsafe, type);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot allocate " + type.getName(), e);
        }
    }

    @Test
    @DisplayName("cap, rod and form make up the wand name")
    void nameUsesCapRodAndForm() {
        Assumptions.assumeTrue(itemsAvailable,
                () -> "Minecraft item classes are not usable in this test runtime: " + itemsFailure);
        ItemStack stack = new ItemStack(wand);
        wand.setCap(stack, cap);
        wand.setRod(stack, rod);

        assertEquals("Iron Capped Wooden Wand", wand.getDescriptionId(stack));
    }

    @Test
    @DisplayName("wand focus keeps its stack data through setFocus/getFocusStack")
    void wandFocusRoundTrip() {
        Assumptions.assumeTrue(registered,
                () -> "The item registry is not writable in this test runtime: " + registrationFailure);
        ItemStack wandStack = new ItemStack(wand);
        ItemStack focus = new ItemStack(wand);
        focus.getOrCreateTag().putString("unit_test", "focus");

        wand.setFocus(wandStack, focus);
        ItemStack loaded = wand.getFocusStack(wandStack);

        assertEquals(focus.getItem(), loaded.getItem());
        assertEquals("focus", loaded.getTag().getString("unit_test"));
    }

    @Test
    @DisplayName("pouch contents keep their stack data through setInventory/getInventory")
    void pouchRoundTrip() {
        Assumptions.assumeTrue(registered,
                () -> "The item registry is not writable in this test runtime: " + registrationFailure);
        ItemStack pouchStack = new ItemStack(pouch);
        NonNullList<ItemStack> contents =
                NonNullList.withSize(ItemFocusPouch.INVENTORY_SIZE, ItemStack.EMPTY);
        ItemStack focus = new ItemStack(wand);
        focus.getOrCreateTag().putString("unit_test", "pouch");
        contents.set(0, focus);

        pouch.setInventory(pouchStack, contents);
        NonNullList<ItemStack> loaded = pouch.getInventory(pouchStack);

        assertEquals(ItemFocusPouch.INVENTORY_SIZE, loaded.size());
        assertEquals(focus.getItem(), loaded.get(0).getItem());
        assertEquals("pouch", loaded.get(0).getTag().getString("unit_test"));
    }
}
