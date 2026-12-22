package arcaneresearch.common.container.slot;

import net.minecraft.world.entity.Mob;
import arcaneresearch.common.menu.slot.MobEquipmentSlot;

/**
 * Compatibility facade for {@link MobEquipmentSlot}.
 *
 * @deprecated use {@link MobEquipmentSlot} directly; this class only delegates to it.
 */
@Deprecated
public class SlotMobEquipment extends MobEquipmentSlot {
    public SlotMobEquipment(Mob entity, int slot, int x, int y) {
        super(entity, slot, x, y);
    }
}
