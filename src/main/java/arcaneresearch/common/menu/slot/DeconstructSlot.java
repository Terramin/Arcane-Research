package arcaneresearch.common.menu.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.tiles.crafting.DeconstructionRules;
import org.jetbrains.annotations.NotNull;

public class DeconstructSlot extends Slot {
    public DeconstructSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return DeconstructionRules.hasAspects(stack);
    }
}
