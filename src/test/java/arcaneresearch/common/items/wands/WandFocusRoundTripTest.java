package arcaneresearch.common.items.wands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import arcaneresearch.common.items.casters.ItemFocusPouch;
import arcaneresearch.testutil.TestGame;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Wands/focus pouch: stacks with registry-backed components survive a round trip")
class WandFocusRoundTripTest {

    private static final Identifier ENCHANTMENT_ID =
            Identifier.fromNamespaceAndPath("arcaneresearch", "test_enchantment");

    private static RegistryAccess registryAccess;
    private static Holder<Enchantment> enchantment;

    @BeforeAll
    static void bootstrap() {
        TestGame.ensureBootstrapped();
        // Item components are normally bound while a server datapack loads.
        bindComponents(Items.DIAMOND_SWORD);
        bindComponents(Items.STONE);

        MappedRegistry<Enchantment> enchantments =
                new MappedRegistry<>(Registries.ENCHANTMENT, Lifecycle.stable());
        Enchantment testEnchantment = new Enchantment(
                Component.literal("Test Enchantment"),
                new Enchantment.EnchantmentDefinition(
                        HolderSet.empty(), Optional.empty(), 1, 1,
                        new Enchantment.Cost(1, 0), new Enchantment.Cost(1, 0), 1, List.of()),
                HolderSet.empty(),
                DataComponentMap.EMPTY);
        enchantment = enchantments.register(
                ResourceKey.create(Registries.ENCHANTMENT, ENCHANTMENT_ID),
                testEnchantment, RegistrationInfo.BUILT_IN);
        enchantments.freeze();
        registryAccess = new RegistryAccess.ImmutableRegistryAccess(
                Map.of(Registries.ENCHANTMENT, enchantments));
    }

    private static void bindComponents(Item item) {
        item.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    private static ItemStack enchantedSword() {
        ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        mutable.set(enchantment, 3);
        stack.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        return stack;
    }

    private static ItemEnchantments enchantmentsOf(ItemStack stack) {
        return stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field field = unsafeClass.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            Object unsafe = field.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (T) allocateInstance.invoke(unsafe, type);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot allocate " + type.getName(), e);
        }
    }

    @Test
    @DisplayName("wand focus keeps enchantments through setFocus/getFocusStack")
    void wandFocusRoundTripKeepsEnchantments() {
        ItemWand wand = allocate(ItemWand.class);
        ItemStack wandStack = new ItemStack(Items.STONE);
        ItemStack focus = enchantedSword();

        wand.setFocus(wandStack, focus, registryAccess);
        ItemStack loaded = wand.getFocusStack(wandStack, registryAccess);

        assertFalse(loaded.isEmpty(), "focus stack must survive the round trip");
        assertEquals(Items.DIAMOND_SWORD, loaded.getItem());
        assertEquals(3, enchantmentsOf(loaded).getLevel(enchantment));
    }

    @Test
    @DisplayName("pouch contents keep enchantments through setInventory/getInventory")
    void pouchRoundTripKeepsEnchantments() {
        ItemFocusPouch pouch = allocate(ItemFocusPouch.class);
        ItemStack pouchStack = new ItemStack(Items.STONE);
        NonNullList<ItemStack> contents =
                NonNullList.withSize(ItemFocusPouch.INVENTORY_SIZE, ItemStack.EMPTY);
        contents.set(0, enchantedSword());

        pouch.setInventory(pouchStack, contents, registryAccess);
        NonNullList<ItemStack> loaded = pouch.getInventory(pouchStack, registryAccess);

        assertEquals(ItemFocusPouch.INVENTORY_SIZE, loaded.size());
        assertFalse(loaded.get(0).isEmpty(), "pouch entry must survive the round trip");
        assertEquals(Items.DIAMOND_SWORD, loaded.get(0).getItem());
        assertEquals(3, enchantmentsOf(loaded.get(0)).getLevel(enchantment));
    }
}
