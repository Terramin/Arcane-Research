package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import arcaneresearch.common.menu.slot.PotionSlot;

/**
 * Compatibility facade for {@link PotionSlot}.
 *
 * @deprecated use {@link PotionSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotPotion extends PotionSlot {
    protected int limit;

    public SlotPotion(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.limit = 64;
    }

    public SlotPotion(int limit, Container container, int slot, int x, int y) {
        super(container, slot, x, y, limit);
        this.limit = limit;
    }
}
