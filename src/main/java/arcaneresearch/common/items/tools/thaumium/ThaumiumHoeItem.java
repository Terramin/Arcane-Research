package arcaneresearch.common.items.tools.thaumium;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ThaumiumHoeItem extends Item implements ThaumiumTool {
    public ThaumiumHoeItem() {
        super(ThaumiumTool.createProperties()
                .hoe(ThaumiumTool.MATERIAL, -2.0F, -1.0F)
                .repairable(ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ThaumiumTool.canRepair(repair);
    }
}
