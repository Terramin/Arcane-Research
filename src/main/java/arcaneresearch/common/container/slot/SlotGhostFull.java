package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * Compatibility facade for the legacy read-only ghost slot.
 * <p>
 * Extends {@link SlotGhost}, which delegates to
 * {@link arcaneresearch.common.menu.slot.GhostSlot}; only the legacy "never place" rule is kept.
 *
 * @deprecated use {@link arcaneresearch.common.menu.slot.GhostSlot} directly.
 */
@Deprecated
public class SlotGhostFull extends SlotGhost {
    public SlotGhostFull(Container container, int slot, int x, int y, int limit) {
        super(container, slot, x, y, limit);
    }

    public SlotGhostFull(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }
}
