package arcaneresearch.common.items.shields;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.jetbrains.annotations.NotNull;

public class ThaumiumShieldItem extends ShieldItem {

    public ThaumiumShieldItem() {
        super(new Properties().durability(512));
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.THAUMIUM_INGOT.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public int getEnchantmentValue() {
        return 22;
    }
}
