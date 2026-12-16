package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedItems;
import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalShovelItem extends Item implements ShadowmetalTool {
    public ShadowmetalShovelItem() {
        super(ShadowmetalTool.createProperties()
                .shovel(TaintedMaterials.TOOL_SHADOW, 1.5F, -3.0F)
                .repairable(TaintedItems.SHADOWMETAL_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair);
    }
}
