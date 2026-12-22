package arcaneresearch.common.container.slot;

import arcaneresearch.common.entities.construct.EntityTurretCrossbow;
import arcaneresearch.common.menu.slot.ArrowSlot;

/**
 * Compatibility facade for {@link ArrowSlot}.
 *
 * @deprecated use {@link ArrowSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotTurretBasic extends ArrowSlot {
    public SlotTurretBasic(EntityTurretCrossbow turret, int slot, int x, int y) {
        super(turret, slot, x, y);
    }
}
