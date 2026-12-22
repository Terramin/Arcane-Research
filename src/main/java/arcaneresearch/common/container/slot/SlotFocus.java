package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import arcaneresearch.common.menu.slot.FocusSlot;

/**
 * Compatibility facade for {@link FocusSlot}.
 *
 * @deprecated use {@link FocusSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotFocus extends FocusSlot {
    protected int limit;

    public SlotFocus(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.limit = 64;
    }

    public SlotFocus(int limit, Container container, int slot, int x, int y) {
        super(container, slot, x, y, limit);
        this.limit = limit;
    }
}
