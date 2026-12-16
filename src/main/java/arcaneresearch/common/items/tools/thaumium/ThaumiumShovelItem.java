package arcaneresearch.common.items.tools.thaumium;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ThaumiumShovelItem extends Item implements ThaumiumTool {
    public ThaumiumShovelItem() {
        super(ThaumiumTool.createProperties()
                .shovel(ThaumiumTool.MATERIAL, 1.5F, -3.0F)
                .repairable(ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ThaumiumTool.canRepair(repair);
    }
}
