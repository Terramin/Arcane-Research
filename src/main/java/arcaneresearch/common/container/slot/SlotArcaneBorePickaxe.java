package arcaneresearch.common.container.slot;

import arcaneresearch.common.entities.construct.EntityArcaneBore;
import arcaneresearch.common.menu.slot.PickaxeSlot;

/**
 * Compatibility facade for {@link PickaxeSlot}.
 *
 * @deprecated use {@link PickaxeSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotArcaneBorePickaxe extends PickaxeSlot {
    public SlotArcaneBorePickaxe(EntityArcaneBore bore, int slot, int x, int y) {
        super(bore, slot, x, y);
    }
}
