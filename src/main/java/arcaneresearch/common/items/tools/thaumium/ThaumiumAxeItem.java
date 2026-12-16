package arcaneresearch.common.items.tools.thaumium;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ThaumiumAxeItem extends Item implements ThaumiumTool {
    public ThaumiumAxeItem() {
        super(ThaumiumTool.createProperties()
                .axe(ThaumiumTool.MATERIAL, 5.5F, -3.0F)
                .repairable(ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ThaumiumTool.canRepair(repair);
    }
}
