package arcaneresearch.common.items.tools.thaumium;

import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ThaumiumPickaxeItem extends Item implements ThaumiumTool {
    public ThaumiumPickaxeItem() {
        super(ThaumiumTool.createProperties()
                .pickaxe(ThaumiumTool.MATERIAL, 1.0F, -2.8F)
                .repairable(ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ThaumiumTool.canRepair(repair);
    }
}
