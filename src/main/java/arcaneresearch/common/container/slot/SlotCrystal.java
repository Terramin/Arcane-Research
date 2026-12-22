package arcaneresearch.common.container.slot;

import net.minecraft.world.Container;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.menu.slot.CrystalSlot;

/**
 * Compatibility facade for {@link CrystalSlot}.
 *
 * @deprecated use {@link CrystalSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotCrystal extends CrystalSlot {
    protected Aspect aspect;

    public SlotCrystal(Aspect aspect, Container container, int slot, int x, int y) {
        super(aspect, container, slot, x, y);
        this.aspect = aspect;
    }
}
