package arcaneresearch.common.items;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;


public final class EquipmentHelper {


    public static Iterable<ItemStack> getArmorSlots(LivingEntity entity) {
        List<ItemStack> slots = new ArrayList<>(4);
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (slot.isArmor()) {
                slots.add(entity.getItemBySlot(slot));
            }
        }
        return slots;
    }

    private EquipmentHelper() {
    }
}
