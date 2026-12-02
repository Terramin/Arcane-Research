package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalSwordItem extends SwordItem implements ShadowmetalTool {
    public ShadowmetalSwordItem() {
        super(TaintedMaterials.TOOL_SHADOW, 6, -2.4F, ShadowmetalTool.createProperties());
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair) || super.isValidRepairItem(toRepair, repair);
    }
}
