package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalPickaxeItem extends PickaxeItem implements ShadowmetalTool {
    public ShadowmetalPickaxeItem() {
        super(TaintedMaterials.TOOL_SHADOW, 1, -2.8F, ShadowmetalTool.createProperties());
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair) || super.isValidRepairItem(toRepair, repair);
    }
}
