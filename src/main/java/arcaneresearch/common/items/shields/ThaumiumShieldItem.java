package arcaneresearch.common.items.shields;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.jetbrains.annotations.NotNull;

public class ThaumiumShieldItem extends ShieldItem {

    public ThaumiumShieldItem() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).durability(512).stacksTo(1).enchantable(22).repairable(ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.THAUMIUM_INGOT.get());
    }

    public int getEnchantmentValue() {
        return 22;
    }
}
