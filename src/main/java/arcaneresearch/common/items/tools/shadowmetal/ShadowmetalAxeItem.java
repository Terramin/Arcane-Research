package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalAxeItem extends AxeItem implements ShadowmetalTool {
    public ShadowmetalAxeItem() {
        super(TaintedMaterials.TOOL_SHADOW, 6.0F, -3.1F, ShadowmetalTool.createProperties());
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair) || super.isValidRepairItem(toRepair, repair);
    }
}
