package arcaneresearch.common.items.tools.thaumium;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ThaumiumSwordItem extends Item implements ThaumiumTool {
    public ThaumiumSwordItem() {
        super(ThaumiumTool.createProperties()
                .sword(ThaumiumTool.MATERIAL, 3.0F, -2.4F)
                .repairable(ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ThaumiumTool.canRepair(repair);
    }
}
