package arcaneresearch.common.blocks.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.testutil.TestGame;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Исписанный камень: шелковое касание не даёт опыт")
class BlockGlyphedStoneTest {

    @BeforeAll
    static void bootstrapGame() {
        TestGame.ensureBootstrapped();
    }

    private static Holder<Enchantment> silkTouch() {
        return Holder.Reference.createStandAlone(new HolderOwner<Enchantment>() {
        }, Enchantments.SILK_TOUCH);
    }

    private static ItemStack pickaxe(boolean silkTouch) {
        Items.DIAMOND_PICKAXE.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        ItemStack stack = new ItemStack(Items.DIAMOND_PICKAXE);
        if (silkTouch) {
            ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            enchantments.upgrade(silkTouch(), 1);
            stack.applyComponents(DataComponentMap.builder()
                    .set(DataComponents.ENCHANTMENTS, enchantments.toImmutable())
                    .build());
        }
        return stack;
    }

    @Test
    @DisplayName("зачарованный на шелк инструмент определяется по ключу зачарования")
    void silkTouchIsDetectedOnAnEnchantedStack() {
        assertTrue(BlockGlyphedStone.hasSilkTouch(pickaxe(true)));
        assertFalse(BlockGlyphedStone.hasSilkTouch(pickaxe(false)));
        assertFalse(BlockGlyphedStone.hasSilkTouch(ItemStack.EMPTY));
    }

    @Test
    @DisplayName("getExpDrop возвращает 0 с шелком и 1..4 без него")
    void silkTouchDropsNoExperience() {
        assertEquals(0, BlockGlyphedStone.expDrop(pickaxe(true), RandomSource.create(42L)));
        int xp = BlockGlyphedStone.expDrop(pickaxe(false), RandomSource.create(42L));
        assertTrue(xp >= 1 && xp <= 4, "unexpected xp: " + xp);
    }

    @Test
    @DisplayName("null-инструмент и null-level не роняют getExpDrop")
    void missingToolOrLevelIsNullSafe() {
        int withoutTool = BlockGlyphedStone.expDrop(null, RandomSource.create(42L));
        assertTrue(withoutTool >= 1 && withoutTool <= 4, "unexpected xp: " + withoutTool);
        assertEquals(0, BlockGlyphedStone.expDrop(pickaxe(false), null));
        assertEquals(0, BlockGlyphedStone.expDrop(pickaxe(true), null));
    }
}
