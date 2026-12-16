package arcaneresearch.common.container.slot;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
@Deprecated
public class SlotPotion extends Slot {
    protected int limit;
    public SlotPotion(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
        this.limit = 64;
    }
    public SlotPotion(int limit, Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
        this.limit = 64;
        this.limit = limit;
    }
    public static boolean isValidPotion(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() != Items.POTION && stack.getItem() != Items.SPLASH_POTION
                && stack.getItem() != Items.LINGERING_POTION) {
            return false;
        }
        try {
            var potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .potion().orElse(null);
            return potion != null && !potion.is(Potions.WATER) && !potion.is(Potions.AWKWARD)
                    && !potion.is(Potions.MUNDANE) && !potion.is(Potions.THICK);
        } catch (Exception e) {
            return false;
        }
    }
    @Override
    public boolean mayPlace(ItemStack stack) {
        return isValidPotion(stack);
    }
    @Override
    public int getMaxStackSize() {
        return limit;
    }
}
