package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import arcaneresearch.common.menu.slot.GhostSlot;

/**
 * Compatibility facade for {@link GhostSlot}.
 *
 * @deprecated use {@link GhostSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotGhost extends GhostSlot {
    protected int limit;

    public SlotGhost(Container container, int slot, int x, int y, int limit) {
        super(container, slot, x, y, limit);
        this.limit = limit;
    }

    public SlotGhost(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.limit = Integer.MAX_VALUE;
    }
}
