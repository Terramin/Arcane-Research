package arcaneresearch.common.menu.slot;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.common.entities.construct.EntityTurretFocus;
import org.jetbrains.annotations.NotNull;

public class TurretFocusSlot extends MobEquipmentSlot {
    public TurretFocusSlot(Mob entity, int slotIndex, int x, int y) {
        super(entity, slotIndex, x, y);
    }

    public static boolean isValidFocus(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof FocusItem focus
                && focus.canBePlacedInTurret();
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return isValidFocus(stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setChanged() {
        if (entity instanceof EntityTurretFocus turret) {
            turret.updateFocus();
        }
    }
}
