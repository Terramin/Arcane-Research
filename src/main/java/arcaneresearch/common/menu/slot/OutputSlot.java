package arcaneresearch.common.menu.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class OutputSlot extends Slot {
    public OutputSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return false;
    }
}
