package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalShovelItem extends ShovelItem implements ShadowmetalTool {
    public ShadowmetalShovelItem() {
        super(TaintedMaterials.TOOL_SHADOW, 1.5F, -3.0F, ShadowmetalTool.createProperties());
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair) || super.isValidRepairItem(toRepair, repair);
    }
}
