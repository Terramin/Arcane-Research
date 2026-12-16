package arcaneresearch.common.menu.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.jetbrains.annotations.NotNull;

public class PotionSlot extends Slot {

    private final int limit;

    public PotionSlot(Container container, int slot, int x, int y) {
        this(container, slot, x, y, 64);
    }

    public PotionSlot(Container container, int slot, int x, int y, int limit) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
        this.limit = Math.max(1, limit);
    }

    public static boolean isValidPotion(@NotNull ItemStack stack) {
        if (stack.isEmpty()) return false;

        if (stack.getItem() != Items.POTION
                && stack.getItem() != Items.SPLASH_POTION
                && stack.getItem() != Items.LINGERING_POTION) {
            return false;
        }

        Holder<Potion> potion;
        try {
            potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .potion().orElse(null);
        } catch (RuntimeException e) {
            return false;
        }

        return potion != null
                && !potion.is(Potions.WATER)
                && !potion.is(Potions.MUNDANE)
                && !potion.is(Potions.THICK)
                && !potion.is(Potions.AWKWARD);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return isValidPotion(stack);
    }

    @Override
    public int getMaxStackSize() {
        return limit;
    }
}