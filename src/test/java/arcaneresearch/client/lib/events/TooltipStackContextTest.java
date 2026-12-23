package arcaneresearch.client.lib.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import arcaneresearch.testutil.TestGame;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tooltip stack context: an item tooltip never leaks into the next Component tooltip")
class TooltipStackContextTest {

    @BeforeAll
    static void bootstrapGame() {
        TestGame.ensureBootstrapped();
        bindItemComponents(Items.STONE);
    }

    private static void bindItemComponents(Item item) {
        item.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    @Test
    @DisplayName("a direct Component tooltip sees no item context after an item tooltip")
    void itemContextDoesNotLeak() {
        ItemStack stone = new ItemStack(Items.STONE);
        TooltipStackContext.push(stone);
        assertSame(stone, TooltipStackContext.current());

        // The item overload clears in its finally, then a Component tooltip follows.
        TooltipStackContext.clear();
        assertEquals(ItemStack.EMPTY, TooltipStackContext.current());
    }
}
