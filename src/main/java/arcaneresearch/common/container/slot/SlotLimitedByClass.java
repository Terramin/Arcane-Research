package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import arcaneresearch.common.menu.slot.LimitedByClassSlot;

/**
 * Compatibility facade for {@link LimitedByClassSlot}.
 *
 * @deprecated use {@link LimitedByClassSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotLimitedByClass extends LimitedByClassSlot {
    protected Class<?> clazz;
    protected int limit;

    public SlotLimitedByClass(Class<?> clazz, Container container, int slot, int x, int y) {
        super(clazz, container, slot, x, y);
        this.clazz = clazz;
        this.limit = 64;
    }

    public SlotLimitedByClass(Class<?> clazz, int limit, Container container, int slot, int x, int y) {
        super(clazz, container, slot, x, y, limit);
        this.clazz = clazz;
        this.limit = limit;
    }
}
