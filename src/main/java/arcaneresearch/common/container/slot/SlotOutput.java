package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import arcaneresearch.common.menu.slot.OutputSlot;

/**
 * Compatibility facade for {@link OutputSlot}.
 *
 * @deprecated use {@link OutputSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotOutput extends OutputSlot {
    public SlotOutput(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }
}
