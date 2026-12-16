package arcaneresearch.discovered.table;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DiscoveredPaperSlot extends Slot {
    public DiscoveredPaperSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.INPUT);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(Items.PAPER);
    }
}
